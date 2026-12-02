package com.fleetcontrol.app.ui.common

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.fleetcontrol.app.R
import com.fleetcontrol.app.data.export.OrderJson
import com.fleetcontrol.app.ui.export.OrderPdf
import com.fleetcontrol.app.ui.theme.LocalColorBlindMode
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.fleetcontrol.app.domain.model.SavedOrder

class OrderExporter internal constructor(
    val exportJson: (SavedOrder) -> Unit,
    val exportPdf: (SavedOrder) -> Unit,
)

private fun fileName(order: SavedOrder, extension: String): String {
    val base = order.name.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").trim('_').ifEmpty { "order" }
    return "$base.$extension"
}

@Composable
fun rememberOrderExporter(onResult: (Notice) -> Unit): OrderExporter {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colorBlind = LocalColorBlindMode.current
    var pending by remember { mutableStateOf<SavedOrder?>(null) }

    fun write(uri: Uri?, block: (java.io.OutputStream, SavedOrder) -> Unit) {
        val order = pending
        pending = null
        if (uri == null || order == null) return
        val ok = runCatching {
            context.contentResolver.openOutputStream(uri)?.use { block(it, order) } ?: error("no stream")
        }.isSuccess
        onResult(if (ok) Notice(uiText(R.string.fc_export_ok)) else Notice(uiText(R.string.fc_export_fail), isError = true))
    }

    val jsonLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        write(uri) { out, order -> out.write(OrderJson.encode(order).toByteArray(Charsets.UTF_8)) }
    }
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        val order = pending
        pending = null
        if (uri != null && order != null) {
            scope.launch {
                val ok = withContext(Dispatchers.Default) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { OrderPdf.write(context, order, colorBlind, it) }
                            ?: error("no stream")
                    }.isSuccess
                }
                onResult(if (ok) Notice(uiText(R.string.fc_export_ok)) else Notice(uiText(R.string.fc_export_fail), isError = true))
            }
        }
    }

    return remember {
        OrderExporter(
            exportJson = { order -> pending = order; jsonLauncher.launch(fileName(order, "json")) },
            exportPdf = { order -> pending = order; pdfLauncher.launch(fileName(order, "pdf")) },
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
