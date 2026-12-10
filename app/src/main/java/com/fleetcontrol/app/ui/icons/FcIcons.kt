package com.fleetcontrol.app.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object FcIcons {

    private fun icon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.75f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }.build()

    private fun PathBuilder.roundRect(x: Float, y: Float, w: Float, h: Float, r: Float) {
        moveTo(x + r, y)
        lineTo(x + w - r, y)
        arcTo(r, r, 0f, false, true, x + w, y + r)
        lineTo(x + w, y + h - r)
        arcTo(r, r, 0f, false, true, x + w - r, y + h)
        lineTo(x + r, y + h)
        arcTo(r, r, 0f, false, true, x, y + h - r)
        lineTo(x, y + r)
        arcTo(r, r, 0f, false, true, x + r, y)
        close()
    }

    val Info: ImageVector by lazy {
        icon("FcInfo") {
            moveTo(21f, 12f)
            arcTo(9f, 9f, 0f, true, true, 3f, 12f)
            arcTo(9f, 9f, 0f, true, true, 21f, 12f)
            close()
            moveTo(12f, 11f)
            lineTo(12f, 16.5f)
            moveTo(12f, 7.75f)
            lineTo(12.01f, 7.75f)
        }
    }

    val ChevronRight: ImageVector by lazy {
        icon("FcChevronRight") {
            moveTo(9f, 6f)
            lineTo(15f, 12f)
            lineTo(9f, 18f)
        }
    }

    val Mail: ImageVector by lazy {
        icon("FcMail") {
            roundRect(3f, 5f, 18f, 14f, 3f)
            moveTo(3.5f, 7.5f)
            lineTo(12f, 13.5f)
            lineTo(20.5f, 7.5f)
        }
    }

    val Home: ImageVector by lazy {
        icon("FcHome") {
            moveTo(3f, 11.5f)
            lineTo(12f, 4f)
            lineTo(21f, 11.5f)
            moveTo(5.5f, 10f)
            lineTo(5.5f, 20f)
            lineTo(18.5f, 20f)
            lineTo(18.5f, 10f)
            moveTo(10f, 20f)
            lineTo(10f, 14.5f)
            lineTo(14f, 14.5f)
            lineTo(14f, 20f)
        }
    }

    val Templates: ImageVector by lazy {
        icon("FcTemplates") {
            roundRect(5f, 4.5f, 14f, 16f, 2.5f)
            roundRect(9f, 2.75f, 6f, 3.5f, 1.25f)
            moveTo(9f, 11f)
            lineTo(15f, 11f)
            moveTo(9f, 15f)
            lineTo(13f, 15f)
        }
    }

    val Orders: ImageVector by lazy {
        icon("FcOrders") {
            moveTo(12f, 3f)
            lineTo(20f, 7.5f)
            lineTo(20f, 16.5f)
            lineTo(12f, 21f)
            lineTo(4f, 16.5f)
            lineTo(4f, 7.5f)
            close()
            moveTo(4f, 7.5f)
            lineTo(12f, 12f)
            lineTo(20f, 7.5f)
            moveTo(12f, 12f)
            lineTo(12f, 21f)
        }
    }

    val Settings: ImageVector by lazy {
        icon("FcSettings") {
            fun pt(radius: Float, deg: Float): Pair<Float, Float> {
                val a = deg * PI.toFloat() / 180f
                return 12f + radius * cos(a) to 12f + radius * sin(a)
            }
            for (i in 0 until 8) {
                val a = i * 45f
                val p1 = pt(6.9f, a - 15f)
                val p2 = pt(9.1f, a - 9f)
                val p3 = pt(9.1f, a + 9f)
                val p4 = pt(6.9f, a + 15f)
                if (i == 0) moveTo(p1.first, p1.second) else lineTo(p1.first, p1.second)
                lineTo(p2.first, p2.second)
                lineTo(p3.first, p3.second)
                lineTo(p4.first, p4.second)
            }
            close()
            moveTo(15f, 12f)
            arcTo(3f, 3f, 0f, true, true, 9f, 12f)
            arcTo(3f, 3f, 0f, true, true, 15f, 12f)
            close()
        }
    }

    val Plus: ImageVector by lazy {
        icon("FcPlus") {
            moveTo(12f, 5f)
            lineTo(12f, 19f)
            moveTo(5f, 12f)
            lineTo(19f, 12f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        icon("FcChevronDown") {
            moveTo(6f, 9f)
            lineTo(12f, 15f)
            lineTo(18f, 9f)
        }
    }

    val ChevronUp: ImageVector by lazy {
        icon("FcChevronUp") {
            moveTo(6f, 15f)
            lineTo(12f, 9f)
            lineTo(18f, 15f)
        }
    }

    val Trash: ImageVector by lazy {
        icon("FcTrash") {
            moveTo(4f, 7f)
            lineTo(20f, 7f)
            moveTo(10f, 11f)
            lineTo(10f, 17f)
            moveTo(14f, 11f)
            lineTo(14f, 17f)
            moveTo(6f, 7f)
            lineTo(7f, 19.2f)
            arcTo(1.5f, 1.5f, 0f, false, false, 8.5f, 20.5f)
            lineTo(15.5f, 20.5f)
            arcTo(1.5f, 1.5f, 0f, false, false, 17f, 19.2f)
            lineTo(18f, 7f)
            moveTo(9f, 7f)
            lineTo(9f, 4.5f)
            lineTo(15f, 4.5f)
            lineTo(15f, 7f)
        }
    }

    val Edit: ImageVector by lazy {
        icon("FcEdit") {
            moveTo(4f, 20f)
            lineTo(5.2f, 15.2f)
            lineTo(15.7f, 4.7f)
            arcTo(1.6f, 1.6f, 0f, false, true, 18f, 4.7f)
            lineTo(19.3f, 6f)
            arcTo(1.6f, 1.6f, 0f, false, true, 19.3f, 8.3f)
            lineTo(8.8f, 18.8f)
            close()
            moveTo(14f, 6.5f)
            lineTo(17.5f, 10f)
        }
    }

    val Pallet: ImageVector by lazy {
        icon("FcPallet") {
            roundRect(9.25f, 3.5f, 5.5f, 4.5f, 0.8f)
            roundRect(5.5f, 8.5f, 5.5f, 5f, 0.8f)
            roundRect(13f, 8.5f, 5.5f, 5f, 0.8f)
            moveTo(3.5f, 16.5f)
            lineTo(20.5f, 16.5f)
            moveTo(6f, 16.5f)
            lineTo(6f, 19.5f)
            moveTo(12f, 16.5f)
            lineTo(12f, 19.5f)
            moveTo(18f, 16.5f)
            lineTo(18f, 19.5f)
        }
    }

    val Truck: ImageVector by lazy {
        icon("FcTruck") {
            moveTo(2.5f, 7f)
            lineTo(14f, 7f)
            lineTo(14f, 16.5f)
            lineTo(2.5f, 16.5f)
            close()
            moveTo(14f, 10f)
            lineTo(17.5f, 10f)
            lineTo(21f, 13.2f)
            lineTo(21f, 16.5f)
            lineTo(14f, 16.5f)
            moveTo(9f, 17.5f)
            arcTo(1.9f, 1.9f, 0f, true, true, 5.2f, 17.5f)
            arcTo(1.9f, 1.9f, 0f, true, true, 9f, 17.5f)
            moveTo(19f, 17.5f)
            arcTo(1.9f, 1.9f, 0f, true, true, 15.2f, 17.5f)
            arcTo(1.9f, 1.9f, 0f, true, true, 19f, 17.5f)
        }
    }

    val Close: ImageVector by lazy {
        icon("FcClose") {
            moveTo(6f, 6f)
            lineTo(18f, 18f)
            moveTo(18f, 6f)
            lineTo(6f, 18f)
        }
    }

    val Check: ImageVector by lazy {
        icon("FcCheck") {
            moveTo(5f, 12.5f)
            lineTo(9.5f, 17f)
            lineTo(19f, 7.5f)
        }
    }

    val Eye: ImageVector by lazy {
        icon("FcEye") {
            moveTo(2.5f, 12f)
            curveTo(5f, 7.5f, 8.5f, 5.5f, 12f, 5.5f)
            curveTo(15.5f, 5.5f, 19f, 7.5f, 21.5f, 12f)
            curveTo(19f, 16.5f, 15.5f, 18.5f, 12f, 18.5f)
            curveTo(8.5f, 18.5f, 5f, 16.5f, 2.5f, 12f)
            close()
            moveTo(15f, 12f)
            arcTo(3f, 3f, 0f, true, true, 9f, 12f)
            arcTo(3f, 3f, 0f, true, true, 15f, 12f)
            close()
        }
    }

    val Expand: ImageVector by lazy {
        icon("FcExpand") {
            moveTo(4f, 9f); lineTo(4f, 4f); lineTo(9f, 4f)
            moveTo(20f, 9f); lineTo(20f, 4f); lineTo(15f, 4f)
            moveTo(4f, 15f); lineTo(4f, 20f); lineTo(9f, 20f)
            moveTo(20f, 15f); lineTo(20f, 20f); lineTo(15f, 20f)
        }
    }

    val Rotate: ImageVector by lazy {
        icon("FcRotate") {
            moveTo(19f, 12f)
            arcTo(7f, 7f, 0f, true, true, 16.95f, 7.05f)
            moveTo(19.5f, 3.8f)
            lineTo(19.5f, 8f)
            lineTo(15.3f, 8f)
        }
    }

    val Ruler: ImageVector by lazy {
        icon("FcRuler") {
            moveTo(4f, 16f)
            lineTo(16f, 4f)
            lineTo(20f, 8f)
            lineTo(8f, 20f)
            close()
            moveTo(9.5f, 10.5f); lineTo(11.5f, 12.5f)
            moveTo(12.5f, 7.5f); lineTo(14.5f, 9.5f)
            moveTo(6.5f, 13.5f); lineTo(8.5f, 15.5f)
        }
    }

    val Save: ImageVector by lazy {
        icon("FcSave") {
            roundRect(4f, 4f, 16f, 16f, 2.5f)
            moveTo(8f, 4f); lineTo(8f, 8.5f); lineTo(15f, 8.5f); lineTo(15f, 4f)
            roundRect(7.5f, 13f, 9f, 7f, 1f)
        }
    }

    val Minus: ImageVector by lazy {
        icon("FcMinus") {
            moveTo(5f, 12f)
            lineTo(19f, 12f)
        }
    }

    val Alert: ImageVector by lazy {
        icon("FcAlert") {
            moveTo(12f, 4f)
            lineTo(21f, 19.5f)
            lineTo(3f, 19.5f)
            close()
            moveTo(12f, 10f)
            lineTo(12f, 14f)
            moveTo(12f, 16.6f)
            lineTo(12.01f, 16.6f)
        }
    }

    val Layers: ImageVector by lazy {
        icon("FcLayers") {
            moveTo(12f, 3.5f)
            lineTo(21f, 8.5f)
            lineTo(12f, 13.5f)
            lineTo(3f, 8.5f)
            close()
            moveTo(3f, 12.5f)
            lineTo(12f, 17.5f)
            lineTo(21f, 12.5f)
            moveTo(3f, 16.5f)
            lineTo(12f, 21.5f)
            lineTo(21f, 16.5f)
        }
    }

    val Wand: ImageVector by lazy {
        icon("FcWand") {
            moveTo(4.5f, 19.5f)
            lineTo(14f, 10f)
            moveTo(12.5f, 7.5f)
            lineTo(16.5f, 11.5f)
            moveTo(18f, 3f)
            lineTo(18f, 6f)
            moveTo(16.5f, 4.5f)
            lineTo(19.5f, 4.5f)
            moveTo(20.5f, 9f)
            lineTo(20.5f, 11f)
            moveTo(19.5f, 10f)
            lineTo(21.5f, 10f)
        }
    }

    val Export: ImageVector by lazy {
        icon("FcExport") {
            moveTo(12f, 15f)
            lineTo(12f, 4f)
            moveTo(8f, 8f)
            lineTo(12f, 4f)
            lineTo(16f, 8f)
            moveTo(5f, 13f)
            lineTo(5f, 19f)
            lineTo(19f, 19f)
            lineTo(19f, 13f)
        }
    }

    val Share: ImageVector by lazy {
        icon("FcShare") {
            moveTo(9.5f, 12f)
            arcTo(2.5f, 2.5f, 0f, true, true, 4.5f, 12f)
            arcTo(2.5f, 2.5f, 0f, true, true, 9.5f, 12f)
            close()
            moveTo(19.5f, 6f)
            arcTo(2.5f, 2.5f, 0f, true, true, 14.5f, 6f)
            arcTo(2.5f, 2.5f, 0f, true, true, 19.5f, 6f)
            close()
            moveTo(19.5f, 18f)
            arcTo(2.5f, 2.5f, 0f, true, true, 14.5f, 18f)
            arcTo(2.5f, 2.5f, 0f, true, true, 19.5f, 18f)
            close()
            moveTo(9.2f, 10.8f)
            lineTo(14.8f, 7.2f)
            moveTo(9.2f, 13.2f)
            lineTo(14.8f, 16.8f)
        }
    }

    val Import: ImageVector by lazy {
        icon("FcImport") {
            moveTo(12f, 4f)
            lineTo(12f, 15f)
            moveTo(8f, 11f)
            lineTo(12f, 15f)
            lineTo(16f, 11f)
            moveTo(5f, 13f)
            lineTo(5f, 19f)
            lineTo(19f, 19f)
            lineTo(19f, 13f)
        }
    }

    val RotateGesture: ImageVector by lazy {
        icon("FcRotateGesture") {
            moveTo(18.5f, 9f)
            arcTo(7f, 7f, 0f, false, true, 8f, 5f)
            moveTo(18.5f, 9f)
            lineTo(18.5f, 5f)
            lineTo(15f, 5f)
            moveTo(5.5f, 15f)
            arcTo(7f, 7f, 0f, false, true, 16f, 19f)
            moveTo(5.5f, 15f)
            lineTo(5.5f, 19f)
            lineTo(9f, 19f)
        }
    }

    val ZoomGesture: ImageVector by lazy {
        icon("FcZoomGesture") {
            moveTo(10f, 12f)
            lineTo(4f, 12f)
            moveTo(4f, 12f)
            lineTo(7f, 9f)
            moveTo(4f, 12f)
            lineTo(7f, 15f)
            moveTo(14f, 12f)
            lineTo(20f, 12f)
            moveTo(20f, 12f)
            lineTo(17f, 9f)
            moveTo(20f, 12f)
            lineTo(17f, 15f)
        }
    }

}