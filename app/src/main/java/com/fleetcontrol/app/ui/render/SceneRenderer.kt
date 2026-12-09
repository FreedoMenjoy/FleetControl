package com.fleetcontrol.app.ui.render

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.fleetcontrol.app.domain.model.PlacedCargo
import com.fleetcontrol.app.domain.model.Truck
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

class AxleDraw(
    val xMm: Int,
    val wheelsPerSide: Int,
    val overloaded: Boolean,
)

fun defaultAxleDraws(truck: Truck, overloadedAxles: Set<Int>): List<AxleDraw> =
    if (truck.axles.isEmpty()) {
        listOf(
            AxleDraw(xMm = -truck.cabinLengthMm - truck.cabinGapMm + 800, wheelsPerSide = 1, overloaded = false),
            AxleDraw(xMm = truck.lengthMm - 700, wheelsPerSide = 2, overloaded = false),
        )
    } else {
        truck.axles.map { AxleDraw(it.positionMm, it.wheelsPerSide, it.positionMm in overloadedAxles) }
    }

class HitRegions {
    private val polygons = ArrayList<Pair<Int, List<Offset>>>()

    fun clear() = polygons.clear()

    fun add(index: Int, polygon: List<Offset>) {
        polygons += index to polygon
    }

    fun find(point: Offset): Int? {
        for (i in polygons.indices.reversed()) {
            if (contains(polygons[i].second, point)) return polygons[i].first
        }
        return null
    }

    private fun contains(polygon: List<Offset>, p: Offset): Boolean {
        var inside = false
        var j = polygon.size - 1
        for (i in polygon.indices) {
            val a = polygon[i]
            val b = polygon[j]
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) inside = !inside
            j = i
        }
        return inside
    }
}

private val CargoPalette = listOf(
    Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFB8C00),
    Color(0xFF8E24AA), Color(0xFF00ACC1), Color(0xFFFDD835), Color(0xFF6D4C41),
)

private val ColorBlindPalette = listOf(
    Color(0xFF0072B2), Color(0xFFE69F00), Color(0xFF009E73), Color(0xFFCC79A7),
    Color(0xFF56B4E9), Color(0xFFF0E442), Color(0xFFD55E00), Color(0xFF999999),
)

fun cargoColor(index: Int, colorBlind: Boolean = false): Color {
    val palette = if (colorBlind) ColorBlindPalette else CargoPalette
    return palette[((index % palette.size) + palette.size) % palette.size]
}

data class SceneStyle(
    val ground: Color,
    val edge: Color,
    val wall: Color,
    val slab: Color,
    val frame: Color,
    val cab: Color,
    val glass: Color,
    val headlight: Color,
    val bumper: Color,
    val tire: Color,
    val hub: Color,
    val overload: Color,
) {
    fun forColorBlind(enabled: Boolean) = if (enabled) copy(overload = Color(0xFFD55E00)) else this

    fun forUnderside() = copy(slab = Color(0xFFB0BEC5), frame = Color(0xFF78909C), tire = Color(0xFF455A64))

    companion object {
        val Light = SceneStyle(
            ground = Color(0x1F000000), edge = Color(0xFF0B3D91), wall = Color(0xFF2F80ED),
            slab = Color(0xFF546E7A), frame = Color(0xFF37474F), cab = Color(0xFF2F80ED),
            glass = Color(0xFF16263D), headlight = Color(0xFFFFF3B0), bumper = Color(0xFF263238),
            tire = Color(0xFF1C2833), hub = Color(0xFFB0BEC5), overload = Color(0xFFD32F2F),
        )
        val Dark = SceneStyle(
            ground = Color(0x33FFFFFF), edge = Color(0xFF90CAF9), wall = Color(0xFF64B5F6),
            slab = Color(0xFF78909C), frame = Color(0xFF546E7A), cab = Color(0xFF42A5F5),
            glass = Color(0xFF0B1A2E), headlight = Color(0xFFFFF3B0), bumper = Color(0xFF37474F),
            tire = Color(0xFF26323B), hub = Color(0xFF90A4AE), overload = Color(0xFFFF6E40),
        )
    }
}

private const val FLOOR_HEIGHT = 1100f
private const val SLAB = 120f
private const val WHEEL_RADIUS = 500f
private const val WHEEL_WIDTH = 300f
private const val DUAL_GAP = 40f
private const val CAB_BOTTOM = -600f
private const val CAB_SPLIT = 500f
private const val CAB_TOP = 1500f
private const val SETBACK = 450f
private const val BUMPER = 130f

private data class V3(val x: Float, val y: Float, val z: Float) {
    operator fun minus(o: V3) = V3(x - o.x, y - o.y, z - o.z)
    fun cross(o: V3) = V3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x)
    fun dot(o: V3) = x * o.x + y * o.y + z * o.z
    fun normalized(): V3 { val n = sqrt(dot(this)); return if (n == 0f) this else V3(x / n, y / n, z / n) }
    operator fun unaryMinus() = V3(-x, -y, -z)
}

private class Cam(
    yaw: Float, pitch: Float,
    val scale: Float, val cx: Float, val cy: Float,
    private val ox: Float, private val oy: Float, private val oz: Float,
) {
    private val cosY = cos(yaw)
    private val sinY = sin(yaw)
    private val cosP = cos(pitch)
    private val sinP = sin(pitch)

    fun rotate(x: Float, y: Float, z: Float): V3 = rotateDir(x + ox, y + oy, z + oz)

    fun rotateDir(x: Float, y: Float, z: Float): V3 {
        val x1 = x * cosY - y * sinY
        val y1 = x * sinY + y * cosY
        val y2 = y1 * cosP - z * sinP
        val z2 = y1 * sinP + z * cosP
        return V3(x1, y2, z2)
    }

    fun screen(x: Float, y: Float, z: Float): Offset {
        val v = rotate(x, y, z)
        return Offset(cx + v.x * scale, cy - v.z * scale)
    }

    fun depth(x: Float, y: Float, z: Float): Float = rotate(x, y, z).y
}

private class Solid(val verts: Array<V3>, val faces: Array<IntArray>) {
    val centroid: V3 = V3(
        verts.map { it.x }.average().toFloat(), verts.map { it.y }.average().toFloat(), verts.map { it.z }.average().toFloat(),
    )
    val normals: Array<V3> = Array(faces.size) { i ->
        val f = faces[i]
        var n = (verts[f[1]] - verts[f[0]]).cross(verts[f[2]] - verts[f[0]]).normalized()
        val fc = V3(f.map { verts[it].x }.average().toFloat(), f.map { verts[it].y }.average().toFloat(), f.map { verts[it].z }.average().toFloat())
        if (n.dot(fc - centroid) < 0f) n = -n
        n
    }
}

private fun boxSolid(x0: Float, y0: Float, z0: Float, dx: Float, dy: Float, dz: Float): Solid {
    val v = Array(8) { i ->
        V3(x0 + if ((i and 1) != 0) dx else 0f, y0 + if ((i and 2) != 0) dy else 0f, z0 + if ((i and 4) != 0) dz else 0f)
    }
    return Solid(
        v,
        arrayOf(
            intArrayOf(0, 2, 6, 4), intArrayOf(1, 3, 7, 5),
            intArrayOf(0, 1, 5, 4), intArrayOf(2, 3, 7, 6),
            intArrayOf(0, 1, 3, 2), intArrayOf(4, 5, 7, 6),
        ),
    )
}

private val LIGHT = V3(0.35f, -0.45f, 0.82f).normalized()

private fun shade(base: Color, f: Float, alpha: Float = 1f): Color =
    Color(min(1f, base.red * f), min(1f, base.green * f), min(1f, base.blue * f), alpha)

private fun DrawScope.polygon(points: List<Offset>, fill: Color, stroke: Color?, strokeWidth: Float = 1.5f) {
    val path = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
        close()
    }
    drawPath(path, fill)
    if (stroke != null) drawPath(path, stroke, style = Stroke(width = strokeWidth))
}

private fun DrawScope.drawSolid(
    cam: Cam,
    solid: Solid,
    base: Color,
    alpha: Float = 1f,
    stroke: Color? = Color.Black.copy(alpha = 0.45f),
    strokeWidth: Float = 1.5f,
    onFace: ((List<Offset>) -> Unit)? = null,
) {
    val pts = solid.verts.map { cam.screen(it.x, it.y, it.z) }
    solid.faces.forEachIndexed { i, face ->
        val n = solid.normals[i]
        if (cam.rotateDir(n.x, n.y, n.z).y >= 0f) return@forEachIndexed
        val light = 0.55f + 0.45f * kotlin.math.abs(n.dot(LIGHT))
        val facePoints = face.map { pts[it] }
        polygon(facePoints, shade(base, light, alpha), stroke, strokeWidth)
        onFace?.invoke(facePoints)
    }
}

private fun DrawScope.drawWheel(cam: Cam, cx: Float, cz: Float, y0: Float, y1: Float, r: Float, tire: Color, hub: Color) {
    val n = 12
    val rx = FloatArray(n) { cx + r * cos(2.0 * PI * it / n).toFloat() }
    val rz = FloatArray(n) { cz + r * sin(2.0 * PI * it / n).toFloat() }

    for ((y, ny) in listOf(y0 to -1f, y1 to 1f)) {
        if (cam.rotateDir(0f, ny, 0f).y >= 0f) continue
        polygon((0 until n).map { cam.screen(rx[it], y, rz[it]) }, shade(tire, 0.95f), Color.Black.copy(alpha = 0.4f))
        val hy = y + ny * 2f
        polygon(
            (0 until n).map { cam.screen(cx + 0.45f * (rx[it] - cx), hy, cz + 0.45f * (rz[it] - cz)) },
            shade(hub, 0.9f), Color.Black.copy(alpha = 0.3f),
        )
    }
    for (i in 0 until n) {
        val j = (i + 1) % n
        val mid = 2.0 * PI * (i + 0.5) / n
        val nx = cos(mid).toFloat()
        val nz = sin(mid).toFloat()
        if (cam.rotateDir(nx, 0f, nz).y >= 0f) continue
        polygon(
            listOf(
                cam.screen(rx[i], y0, rz[i]), cam.screen(rx[j], y0, rz[j]),
                cam.screen(rx[j], y1, rz[j]), cam.screen(rx[i], y1, rz[i]),
            ),
            shade(tire, 0.5f + 0.5f * (nz + 1f) / 2f), null,
        )
    }
}

private class Part(val depth: Float, val draw: DrawScope.() -> Unit)

private fun convexHull(points: List<Offset>): List<Offset> {
    val sorted = points.sortedWith(compareBy({ it.x }, { it.y })).distinctBy { it.x to it.y }
    if (sorted.size <= 2) return sorted
    fun cross(o: Offset, a: Offset, b: Offset) = (a.x - o.x) * (b.y - o.y) - (a.y - o.y) * (b.x - o.x)
    val lower = ArrayList<Offset>()
    for (p in sorted) {
        while (lower.size >= 2 && cross(lower[lower.size - 2], lower[lower.size - 1], p) <= 0f) lower.removeAt(lower.size - 1)
        lower.add(p)
    }
    val upper = ArrayList<Offset>()
    for (p in sorted.asReversed()) {
        while (upper.size >= 2 && cross(upper[upper.size - 2], upper[upper.size - 1], p) <= 0f) upper.removeAt(upper.size - 1)
        upper.add(p)
    }
    lower.removeAt(lower.size - 1)
    upper.removeAt(upper.size - 1)
    return lower + upper
}

private fun hullsOverlap(a: List<Offset>, b: List<Offset>, epsilon: Float = 0.3f): Boolean {
    for (poly in listOf(a, b)) {
        for (i in poly.indices) {
            val p = poly[i]
            val q = poly[(i + 1) % poly.size]
            var nx = -(q.y - p.y)
            var ny = q.x - p.x
            val length = hypot(nx, ny)
            if (length == 0f) continue
            nx /= length
            ny /= length
            var minA = Float.MAX_VALUE
            var maxA = -Float.MAX_VALUE
            var minB = Float.MAX_VALUE
            var maxB = -Float.MAX_VALUE
            for (pt in a) {
                val d = nx * pt.x + ny * pt.y
                minA = min(minA, d)
                maxA = max(maxA, d)
            }
            for (pt in b) {
                val d = nx * pt.x + ny * pt.y
                minB = min(minB, d)
                maxB = max(maxB, d)
            }
            if (maxA <= minB + epsilon || maxB <= minA + epsilon) return false
        }
    }
    return true
}

private fun orderPallets(cam: Cam, placed: List<PlacedCargo>): List<IndexedValue<PlacedCargo>> {
    val indexed = placed.withIndex().toList()
    val n = indexed.size
    if (n < 2) return indexed

    val viewerOnPositive = booleanArrayOf(
        cam.rotateDir(1f, 0f, 0f).y < 0f,
        cam.rotateDir(0f, 1f, 0f).y < 0f,
        cam.rotateDir(0f, 0f, 1f).y < 0f,
    )
    val axisWeight = floatArrayOf(
        kotlin.math.abs(cam.rotateDir(1f, 0f, 0f).y),
        kotlin.math.abs(cam.rotateDir(0f, 1f, 0f).y),
        kotlin.math.abs(cam.rotateDir(0f, 0f, 1f).y),
    )
    val low = Array(n) { intArrayOf(indexed[it].value.xMm, indexed[it].value.yMm, indexed[it].value.zMm) }
    val high = Array(n) {
        val p = indexed[it].value
        intArrayOf(p.xMm + p.lengthMm, p.yMm + p.widthMm, p.zMm + p.heightMm)
    }
    val depth = FloatArray(n) {
        val p = indexed[it].value
        cam.depth(p.xMm + p.lengthMm / 2f, p.yMm + p.widthMm / 2f, p.zMm + p.heightMm / 2f)
    }
    val hulls = Array(n) { i ->
        convexHull(
            List(8) { k ->
                cam.screen(
                    (if ((k and 1) != 0) high[i][0] else low[i][0]).toFloat(),
                    (if ((k and 2) != 0) high[i][1] else low[i][1]).toFloat(),
                    (if ((k and 4) != 0) high[i][2] else low[i][2]).toFloat(),
                )
            }
        )
    }
    val boundsMinX = FloatArray(n) { i -> hulls[i].minOf { it.x } }
    val boundsMaxX = FloatArray(n) { i -> hulls[i].maxOf { it.x } }
    val boundsMinY = FloatArray(n) { i -> hulls[i].minOf { it.y } }
    val boundsMaxY = FloatArray(n) { i -> hulls[i].maxOf { it.y } }

    val after = Array(n) { ArrayList<Int>() }
    val indegree = IntArray(n)
    for (i in 0 until n) {
        for (j in i + 1 until n) {
            if (boundsMaxX[i] <= boundsMinX[j] || boundsMaxX[j] <= boundsMinX[i]) continue
            if (boundsMaxY[i] <= boundsMinY[j] || boundsMaxY[j] <= boundsMinY[i]) continue
            if (!hullsOverlap(hulls[i], hulls[j])) continue

            var bestWeight = 1e-6f
            var iFirst: Boolean? = null
            for (axis in 0..2) {
                val relation = when {
                    high[i][axis] <= low[j][axis] -> viewerOnPositive[axis]
                    high[j][axis] <= low[i][axis] -> !viewerOnPositive[axis]
                    else -> null
                }
                if (relation != null && axisWeight[axis] > bestWeight) {
                    bestWeight = axisWeight[axis]
                    iFirst = relation
                }
            }
            when (iFirst) {
                true -> { after[i].add(j); indegree[j]++ }
                false -> { after[j].add(i); indegree[i]++ }
                null -> {}
            }
        }
    }

    val queue = java.util.PriorityQueue<Int>(compareByDescending<Int> { depth[it] })
    for (i in 0 until n) if (indegree[i] == 0) queue.add(i)
    val result = ArrayList<IndexedValue<PlacedCargo>>(n)
    val done = BooleanArray(n)
    while (queue.isNotEmpty()) {
        val i = queue.poll()!!
        result.add(indexed[i])
        done[i] = true
        for (j in after[i]) {
            indegree[j]--
            if (indegree[j] == 0) queue.add(j)
        }
    }
    if (result.size < n) {
        (0 until n).filter { !done[it] }.sortedByDescending { depth[it] }.forEach { result.add(indexed[it]) }
    }
    return result
}

fun DrawScope.drawTruckScene(
    truck: Truck,
    placed: List<PlacedCargo>,
    colorFor: (cargoId: String) -> Color,
    axles: List<AxleDraw>,
    yaw: Float,
    pitch: Float,
    zoom: Float,
    style: SceneStyle,
    autoFit: Boolean,
    showBody: Boolean = true,
    selectedIndex: Int? = null,
    hits: HitRegions? = null,
) {
    hits?.clear()
    val l = truck.lengthMm.toFloat()
    val w = truck.widthMm.toFloat()
    val h = truck.heightMm.toFloat()

    val cabLength = truck.cabinLengthMm.toFloat()
    val cabGap = truck.cabinGapMm.toFloat()
    val xMin = -(cabLength + cabGap + BUMPER)
    val xMax = l
    val zMin = -FLOOR_HEIGHT
    val zMax = max(h, CAB_TOP)
    val ox = -(xMin + xMax) / 2f
    val oy = -w / 2f
    val oz = -(zMin + zMax) / 2f

    var scale: Float
    var cx = size.width / 2f
    var cy = size.height / 2f
    if (autoFit) {
        val probe = Cam(yaw, pitch, 1f, 0f, 0f, ox, oy, oz)
        var minX = Float.MAX_VALUE; var maxX = -Float.MAX_VALUE
        var minU = Float.MAX_VALUE; var maxU = -Float.MAX_VALUE
        for (i in 0 until 8) {
            val v = probe.rotate(if ((i and 1) != 0) xMax else xMin, if ((i and 2) != 0) w else 0f, if ((i and 4) != 0) zMax else zMin)
            minX = min(minX, v.x); maxX = max(maxX, v.x); minU = min(minU, v.z); maxU = max(maxU, v.z)
        }
        scale = min(size.width * 0.94f / (maxX - minX), size.height * 0.9f / (maxU - minU)) * zoom
        cx = size.width / 2f - scale * (minX + maxX) / 2f
        cy = size.height / 2f + scale * (minU + maxU) / 2f
    } else {
        val ex = xMax - xMin
        val ez = zMax - zMin
        scale = size.width / sqrt(ex * ex + w * w + ez * ez) * 0.95f * zoom
    }
    val cam = Cam(yaw, pitch, scale, cx, cy, ox, oy, oz)
    val fromBelow = pitch < 0f

    polygon(
        listOf(
            cam.screen(xMin - 300f, -400f, zMin), cam.screen(xMax + 300f, -400f, zMin),
            cam.screen(xMax + 300f, w + 400f, zMin), cam.screen(xMin - 300f, w + 400f, zMin),
        ),
        fill = style.ground, stroke = null,
    )

    val parts = mutableListOf<Part>()
    val cabX0 = -(cabLength + cabGap)
    val cabX1 = -cabGap
    val cabY0 = w * 0.05f
    val cabY1 = w * 0.95f

    val frame = boxSolid(cabX1, w * 0.3f, -350f, xMax - cabX1, w * 0.4f, 230f)
    parts += Part(cam.depth(frame.centroid.x, frame.centroid.y, frame.centroid.z)) { drawSolid(cam, frame, style.frame) }

    val slab = boxSolid(0f, 0f, -SLAB, l, w, SLAB)
    val slabAlpha = if (fromBelow) 0.6f else 1f
    parts += Part(cam.depth(slab.centroid.x, slab.centroid.y, slab.centroid.z)) { drawSolid(cam, slab, style.slab, slabAlpha) }

    val lower = boxSolid(cabX0, cabY0, CAB_BOTTOM, cabLength, cabY1 - cabY0, CAB_SPLIT - CAB_BOTTOM)
    val upper = Solid(
        arrayOf(
            V3(cabX0, cabY0, CAB_SPLIT), V3(cabX1, cabY0, CAB_SPLIT), V3(cabX1, cabY1, CAB_SPLIT), V3(cabX0, cabY1, CAB_SPLIT),
            V3(cabX0 + SETBACK, cabY0, CAB_TOP), V3(cabX1, cabY0, CAB_TOP), V3(cabX1, cabY1, CAB_TOP), V3(cabX0 + SETBACK, cabY1, CAB_TOP),
        ),
        arrayOf(
            intArrayOf(0, 1, 2, 3), intArrayOf(4, 5, 6, 7),
            intArrayOf(0, 3, 7, 4),
            intArrayOf(1, 2, 6, 5),
            intArrayOf(0, 1, 5, 4), intArrayOf(3, 2, 6, 7),
        ),
    )
    val bumper = boxSolid(cabX0 - BUMPER, cabY0 - 40f, CAB_BOTTOM, BUMPER, cabY1 - cabY0 + 80f, 300f)
    val mirrorL = boxSolid(cabX0 + 250f, cabY0 - 130f, 250f, 70f, 130f, 380f)
    val mirrorR = boxSolid(cabX0 + 250f, cabY1, 250f, 70f, 130f, 380f)
    val cabSolids = listOf(lower to style.cab, upper to style.cab, bumper to style.bumper, mirrorL to style.bumper, mirrorR to style.bumper)

    parts += Part(cam.depth(cabX0 + cabLength / 2f, w / 2f, 450f)) {
        cabSolids.sortedByDescending { (s, _) -> cam.depth(s.centroid.x, s.centroid.y, s.centroid.z) }
            .forEach { (s, c) -> drawSolid(cam, s, c) }

        if (cam.rotateDir(upper.normals[2].x, upper.normals[2].y, upper.normals[2].z).y < 0f) {
            fun p(u: Float, v: Float): Offset {
                val bx = cabX0; val tx = cabX0 + SETBACK
                val y = cabY0 + (cabY1 - cabY0) * u
                return cam.screen(bx + (tx - bx) * v, y, CAB_SPLIT + (CAB_TOP - CAB_SPLIT) * v)
            }
            polygon(listOf(p(0.07f, 0.12f), p(0.93f, 0.12f), p(0.93f, 0.88f), p(0.07f, 0.88f)), style.glass, Color.Black.copy(alpha = 0.5f))
        }
        for ((fi, y) in listOf(4 to cabY0, 5 to cabY1)) {
            val n = upper.normals[fi]
            if (cam.rotateDir(n.x, n.y, n.z).y < 0f) {
                val xa = cabX0 + 550f; val xb = xa + 900f
                val za = CAB_SPLIT + 150f; val zb = CAB_TOP - 170f
                polygon(
                    listOf(cam.screen(xa, y, za), cam.screen(xb, y, za), cam.screen(xb, y, zb), cam.screen(xa, y, zb)),
                    style.glass, Color.Black.copy(alpha = 0.5f),
                )
            }
        }
        if (cam.rotateDir(-1f, 0f, 0f).y < 0f) {
            val x = cabX0 - 2f
            val dy = cabY1 - cabY0
            fun front(u0: Float, u1: Float, z0: Float, z1: Float, color: Color) = polygon(
                listOf(
                    cam.screen(x, cabY0 + dy * u0, z0), cam.screen(x, cabY0 + dy * u1, z0),
                    cam.screen(x, cabY0 + dy * u1, z1), cam.screen(x, cabY0 + dy * u0, z1),
                ),
                color, Color.Black.copy(alpha = 0.4f),
            )
            front(0.22f, 0.78f, -250f, 330f, style.bumper)
            front(0.04f, 0.17f, -200f, 80f, style.headlight)
            front(0.83f, 0.96f, -200f, 80f, style.headlight)
        }
    }

    val wheelCenterZ = zMin + WHEEL_RADIUS
    axles.forEach { axle ->
        val tire = if (axle.overloaded) style.overload else style.tire
        val wx = axle.xMm.toFloat()
        for (side in 0..1) {
            for (i in 0 until axle.wheelsPerSide) {
                val y0 = if (side == 0) i * (WHEEL_WIDTH + DUAL_GAP) else w - WHEEL_WIDTH - i * (WHEEL_WIDTH + DUAL_GAP)
                val depth = cam.depth(wx, y0 + WHEEL_WIDTH / 2f, wheelCenterZ)
                parts += Part(depth) { drawWheel(cam, wx, wheelCenterZ, y0, y0 + WHEEL_WIDTH, WHEEL_RADIUS, tire, style.hub) }
            }
        }
    }

    val body = boxSolid(0f, 0f, 0f, l, w, h)
    val wallIdx = body.faces.indices.filter { it != 4 }
    fun drawWalls(visible: Boolean) {
        val pts = body.verts.map { cam.screen(it.x, it.y, it.z) }
        for (i in wallIdx) {
            val n = body.normals[i]
            val faces = cam.rotateDir(n.x, n.y, n.z).y < 0f
            if (faces == visible) polygon(body.faces[i].map { pts[it] }, style.wall.copy(alpha = if (visible) 0.07f else 0.12f), null)
        }
    }
    val pallets = orderPallets(cam, placed)
    val sortedParts = parts.sortedByDescending { it.depth }

    fun drawPallets() {
        pallets.forEach { (index, p) ->
            val selected = index == selectedIndex
            drawSolid(
                cam,
                boxSolid(p.xMm.toFloat(), p.yMm.toFloat(), p.zMm.toFloat(), p.lengthMm.toFloat(), p.widthMm.toFloat(), p.heightMm.toFloat()),
                colorFor(p.cargoId),
                stroke = if (selected) Color(0xFFFFC107) else Color.Black.copy(alpha = 0.45f),
                strokeWidth = if (selected) 4.5f else 1.5f,
                onFace = hits?.let { h -> { facePoints -> h.add(index, facePoints) } },
            )
        }
    }

    if (!fromBelow) {
        sortedParts.forEach { it.draw(this) }
        if (showBody) drawWalls(visible = false)
        drawPallets()
        if (showBody) drawWalls(visible = true)
    } else {
        drawPallets()
        if (showBody) drawWalls(visible = false)
        sortedParts.forEach { it.draw(this) }
    }

    if (showBody) {
        val c = Array(8) { i -> cam.screen(if ((i and 1) != 0) l else 0f, if ((i and 2) != 0) w else 0f, if ((i and 4) != 0) h else 0f) }
        val edgeWidth = 4f
        listOf(
            0 to 1, 2 to 3, 4 to 5, 6 to 7, 0 to 2, 1 to 3, 4 to 6, 5 to 7, 0 to 4, 1 to 5, 2 to 6, 3 to 7,
        ).forEach { (a, b) -> drawLine(style.edge, c[a], c[b], strokeWidth = edgeWidth) }
        c.forEach { drawCircle(style.edge, radius = edgeWidth * 0.9f, center = it) }
    }
}

fun renderSceneBitmap(
    width: Int,
    height: Int,
    truck: Truck,
    placed: List<PlacedCargo>,
    colorFor: (String) -> Color,
    axles: List<AxleDraw>,
    yaw: Float,
    pitch: Float,
    style: SceneStyle,
): ImageBitmap {
    val bitmap = ImageBitmap(width, height)
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, Canvas(bitmap), Size(width.toFloat(), height.toFloat())) {
        drawRect(Color.White)
        drawTruckScene(truck, placed, colorFor, axles, yaw, pitch, zoom = 1f, style = if (pitch < 0f) style.forUnderside() else style, autoFit = true)
    }
    return bitmap
}
