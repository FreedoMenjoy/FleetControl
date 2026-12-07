package com.fleetcontrol.app.ui.common

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.fleetcontrol.app.R
import com.fleetcontrol.app.data.export.OrderJson
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.ui.export.OrderPdf
import com.fleetcontrol.app.ui.theme.LocalColorBlindMode
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class OrderExporter internal constructor(
    val save: (SavedOrder, ExportFormat) -> Unit,
    val share: (SavedOrder, ExportFormat) -> Unit,
)

enum class ExportFormat(val extension: String, val mimeType: String) {
    PDF("pdf", "application/pdf"),
    JSON("json", "application/json"),
}

private fun fileName(order: SavedOrder, extension: String): String {
    val base = order.name.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").trim('_').ifEmpty { "order" }
    return "$base.$extension"
}

@Composable
fun rememberOrderExporter(onResult: (Notice) -> Unit): OrderExporter {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colorBlind = LocalColorBlindMode.current
    var pending by remember { mutableStateOf<Pair<SavedOrder, ExportFormat>?>(null) }

    fun writeDocument(uri: Uri?, format: ExportFormat) {
        val request = pending
        pending = null
        if (uri == null || request == null) return
        val (order, requestedFormat) = request
        if (requestedFormat != format) return
        scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        when (format) {
                            ExportFormat.JSON -> out.write(OrderJson.encode(order).toByteArray(Charsets.UTF_8))
                            ExportFormat.PDF -> OrderPdf.write(context, order, colorBlind, out)
                        }
                    } ?: error("no stream")
                }.isSuccess
            }
            onResult(if (ok) Notice(uiText(R.string.fc_export_ok)) else Notice(uiText(R.string.fc_export_fail), isError = true))
        }
    }

    val jsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(ExportFormat.JSON.mimeType)) { uri ->
        writeDocument(uri, ExportFormat.JSON)
    }
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(ExportFormat.PDF.mimeType)) { uri ->
        writeDocument(uri, ExportFormat.PDF)
    }

    return remember(context, colorBlind, jsonLauncher, pdfLauncher) {
        OrderExporter(
            save = { order, format ->
                pending = order to format
                val name = fileName(order, format.extension)
                when (format) {
                    ExportFormat.JSON -> jsonLauncher.launch(name)
                    ExportFormat.PDF -> pdfLauncher.launch(name)
                }
            },
            share = { order, format ->
                scope.launch {
                    val sharedUri = withContext(Dispatchers.IO) {
                        runCatching {
                            val directory = File(context.cacheDir, "exports").apply { mkdirs() }
                            val file = File(directory, fileName(order, format.extension))
                            file.outputStream().use { out ->
                                when (format) {
                                    ExportFormat.JSON -> out.write(OrderJson.encode(order).toByteArray(Charsets.UTF_8))
                                    ExportFormat.PDF -> OrderPdf.write(context, order, colorBlind, out)
                                }
                            }
                            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        }.getOrNull()
                    }
                    if (sharedUri == null) {
                        onResult(Notice(uiText(R.string.fc_export_fail), isError = true))
                    } else {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = format.mimeType
                            putExtra(Intent.EXTRA_STREAM, sharedUri)
                            clipData = ClipData.newUri(context.contentResolver, fileName(order, format.extension), sharedUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(intent, context.getString(R.string.fc_export_share_title)))
                        }.onFailure {
                            onResult(Notice(uiText(R.string.fc_export_fail), isError = true))
                        }
                    }
                }
            },
        )
    }
}

@Composable
fun rememberOrderFilePicker(onText: (String?) -> Unit): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            onText(text)
        }
    }
    return { launcher.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }
}
