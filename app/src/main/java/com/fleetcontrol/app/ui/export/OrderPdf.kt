package com.fleetcontrol.app.ui.export

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import com.fleetcontrol.app.R
import com.fleetcontrol.app.domain.model.PlacementMode
import com.fleetcontrol.app.domain.model.SavedOrder
import com.fleetcontrol.app.domain.placement.CargoPlanner
import com.fleetcontrol.app.ui.common.appLocale
import com.fleetcontrol.app.ui.common.axleSpecLines
import com.fleetcontrol.app.ui.common.cargoDetails
import com.fleetcontrol.app.ui.common.cargoTitle
import com.fleetcontrol.app.ui.common.formatDecimal1
import com.fleetcontrol.app.ui.common.formatKg
import com.fleetcontrol.app.ui.common.textRes
import com.fleetcontrol.app.ui.common.truckDisplayName
import com.fleetcontrol.app.ui.common.truckSpecLines
import com.fleetcontrol.app.ui.render.SceneStyle
import com.fleetcontrol.app.ui.render.cargoColor
import com.fleetcontrol.app.ui.render.defaultAxleDraws
import com.fleetcontrol.app.ui.render.renderSceneBitmap
import java.io.OutputStream
import java.text.DateFormat
import java.util.Date

object OrderPdf {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 40f
    private const val IMG_W = 960
    private const val IMG_H = 460

    fun write(ctx: Context, order: SavedOrder, colorBlind: Boolean, out: OutputStream) {
        val locale = ctx.appLocale()
        val truck = order.truck

        val autoPlaced = !order.hasPlacement
        val mode = if (autoPlaced) PlacementMode.COMPACT else order.mode ?: PlacementMode.COMPACT
        val placed = if (autoPlaced) CargoPlanner.plan(truck, order.cargo, PlacementMode.COMPACT).placed else order.placed
        val result = CargoPlanner.describe(truck, order.cargo, placed, mode)

        val index = order.cargo.withIndex().associate { it.value.id to it.index }
        val colorFor: (String) -> Color = { cargoColor(index[it] ?: 0, colorBlind) }
        val overloaded = result.axleLoads.filter { it.isOverloaded }.map { it.axle.positionMm }.toSet()
        val axleDraws = defaultAxleDraws(truck, overloaded)
        val style = SceneStyle.Light.forColorBlind(colorBlind)

        val half = (Math.PI / 2).toFloat()
        val views = listOf(
            Triple(R.string.fc_pdf_view_left, 0f, 0f),
            Triple(R.string.fc_pdf_view_right, Math.PI.toFloat(), 0f),
            Triple(R.string.fc_pdf_view_top, 0f, half),
            Triple(R.string.fc_pdf_view_bottom, 0f, -half),
        ).map { (label, yaw, pitch) ->
            ctx.getString(label) to renderSceneBitmap(IMG_W, IMG_H, truck, placed, colorFor, axleDraws, yaw, pitch, style).asAndroidBitmap()
        }

        val doc = PdfDocument()
        val w = PageWriter(ctx, doc)
        val errorColor = if (colorBlind) 0xFFD55E00.toInt() else 0xFFC62828.toInt()

        w.text(order.name, w.title)
        w.text(
            ctx.getString(
                R.string.fc_order_created,
                DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale).format(Date(order.createdAt)),
            ),
            w.small,
        )

        w.heading(ctx.getString(R.string.fc_pdf_section_truck))
        w.text(ctx.getString(R.string.fc_order_truck, truckDisplayName(ctx, truck.name)), w.bold)
        truckSpecLines(ctx, truck).forEach { w.text(it, w.body, indent = 10f) }

        w.heading(ctx.getString(R.string.fc_pdf_section_axles))
        val axles = truck.axles
        if (axles.isEmpty()) w.text(ctx.getString(R.string.fc_pdf_axles_none), w.body)
        axles.forEachIndexed { i, axle ->
            w.text(ctx.getString(R.string.fc_axle_title, i + 1), w.bold)
            axleSpecLines(ctx, truck, i).forEach { w.text(it, w.body, indent = 10f) }
            val load = result.axleLoads.firstOrNull { it.axle == axle }
            if (load != null) {
                val line = ctx.getString(R.string.fc_pdf_axle_load, formatKg(load.loadKg), formatKg(axle.maxLoadKg))
                w.text(line, w.bold, indent = 10f, color = if (load.isOverloaded) errorColor else null)
                if (load.isOverloaded) {
                    w.text(ctx.getString(R.string.fc_pdf_axle_overloaded, formatKg(load.overloadKg)), w.bold, indent = 10f, color = errorColor)
                }
            }
        }

        w.heading(ctx.getString(R.string.fc_pdf_section_cargo))
        w.text(ctx.getString(R.string.fc_pdf_cargo_total, order.totalPallets, formatKg(order.totalWeightKg)), w.body)
        w.text(
            ctx.getString(
                R.string.fc_pdf_payload, formatKg(order.totalWeightKg), formatKg(truck.maxLoadKg),
                formatDecimal1(order.totalWeightKg / truck.maxLoadKg * 100, locale),
            ),
            w.body,
        )
        w.text(
            ctx.getString(
                R.string.fc_pdf_volume, formatDecimal1(order.totalVolumeM3, locale), formatDecimal1(truck.volumeM3, locale),
                formatDecimal1(order.totalVolumeM3 / truck.volumeM3 * 100, locale),
            ),
            w.body,
        )
        val modeText = ctx.getString(if (mode == PlacementMode.AXLE_SAFE) R.string.fc_mode_axle else R.string.fc_mode_compact)
        w.text(ctx.getString(R.string.fc_pdf_placed, result.placedCount, order.totalPallets, modeText), w.body)
        if (autoPlaced) w.text(ctx.getString(R.string.fc_pdf_auto_note), w.small)
        result.warnings.forEach { w.text("⚠ " + ctx.getString(it.textRes()), w.bold, color = errorColor) }

        w.heading(ctx.getString(R.string.fc_pdf_section_views))
        val gap = 10f
        val cellW = (PAGE_W - 2 * MARGIN - gap) / 2
        val cellH = cellW * IMG_H / IMG_W
        for (row in 0..1) {
            w.need(cellH + 22f)
            for (col in 0..1) {
                val (caption, bitmap) = views[row * 2 + col]
                w.imageCell(bitmap, caption, MARGIN + col * (cellW + gap), cellW, cellH)
            }
            w.advance(cellH + 22f)
        }

        w.heading(ctx.getString(R.string.fc_pdf_section_legend))
        order.cargo.forEachIndexed { i, item ->
            w.need(44f)
            w.swatch(colorFor(item.id).toArgb())
            w.text(cargoTitle(ctx, item), w.bold, indent = 20f)
            w.text(cargoDetails(ctx, item), w.body, indent = 20f)
            w.text(ctx.getString(R.string.fc_pdf_legend_weight, formatKg(item.totalWeightKg)), w.body, indent = 20f)
            w.advance(4f)
        }

        w.finish()
        doc.writeTo(out)
        doc.close()
        views.forEach { it.second.recycle() }
    }

    private class PageWriter(private val ctx: Context, private val doc: PdfDocument) {
        val title = paint(18f, bold = true)
        val sectionPaint = paint(13f, bold = true, color = 0xFF0B3D91.toInt())
        val bold = paint(11f, bold = true)
        val body = paint(11f)
        val small = paint(9f, color = 0xFF555555.toInt())

        private var page: PdfDocument.Page? = null
        private var canvas: Canvas? = null
        private var pageNumber = 0
        private var y = 0f
        private val lineHeight = 14f
        private val bottom = PAGE_H - MARGIN - 8f

        init { newPage() }

        private fun paint(size: Float, bold: Boolean = false, color: Int = AndroidColor.BLACK) = Paint().apply {
            textSize = size; isAntiAlias = true; this.color = color
            typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

        private fun newPage() {
            finishPage()
            pageNumber++
            page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create())
            canvas = page!!.canvas
            y = MARGIN + 14f
        }

        private fun finishPage() {
            val p = page ?: return
            val footer = ctx.getString(R.string.fc_pdf_page, pageNumber)
            canvas!!.drawText(footer, PAGE_W / 2f - small.measureText(footer) / 2f, PAGE_H - MARGIN / 2f, small)
            doc.finishPage(p)
            page = null
        }

        fun finish() = finishPage()

        fun need(height: Float) { if (y + height > bottom) newPage() }

        fun advance(height: Float) { y += height }

        fun heading(text: String) {
            need(40f)
            y += 10f
            canvas!!.drawText(text, MARGIN, y, sectionPaint)
            y += 5f
            canvas!!.drawLine(MARGIN, y, PAGE_W - MARGIN, y, Paint().apply { color = 0xFFB0BEC5.toInt(); strokeWidth = 1f })
            y += lineHeight
        }

        fun text(text: String, paint: Paint, indent: Float = 0f, color: Int? = null) {
            if (text.isBlank()) { y += lineHeight / 2; return }
            val p = if (color == null) paint else Paint(paint).apply { this.color = color }
            for (part in wrap(text, paint, PAGE_W - 2 * MARGIN - indent)) {
                need(lineHeight)
                canvas!!.drawText(part, MARGIN + indent, y, p)
                y += if (paint === title) 24f else lineHeight
            }
        }

        fun swatch(argb: Int) {
            val p = Paint().apply { color = argb }
            val border = Paint().apply { color = AndroidColor.BLACK; style = Paint.Style.STROKE; strokeWidth = 0.8f }
            val r = RectF(MARGIN, y - 10f, MARGIN + 12f, y + 2f)
            canvas!!.drawRect(r, p)
            canvas!!.drawRect(r, border)
        }

        fun imageCell(bitmap: Bitmap, caption: String, x: Float, width: Float, height: Float) {
            canvas!!.drawText(caption, x, y + 2f, bold)
            val rect = RectF(x, y + 8f, x + width, y + 8f + height)
            canvas!!.drawBitmap(bitmap, null, rect, Paint().apply { isFilterBitmap = true })
            canvas!!.drawRect(rect, Paint().apply { color = 0xFFCFD8DC.toInt(); style = Paint.Style.STROKE; strokeWidth = 0.8f })
        }

        private fun wrap(text: String, paint: Paint, width: Float): List<String> {
            val result = mutableListOf<String>()
            var current = StringBuilder()
            for (word in text.split(' ')) {
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= width || current.isEmpty()) {
                    current = StringBuilder(candidate)
                } else {
                    result += current.toString()
                    current = StringBuilder(word)
                }
            }
            if (current.isNotEmpty()) result += current.toString()
            return result
        }
    }
}
