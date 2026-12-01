package com.fleetcontrol.app.domain.placement

internal enum class FitHeuristic {
    SHORT_SIDE,

    LONG_SIDE,

    AREA,

    FRONT,
}

internal class MaxRectsPacker(private val binLength: Int, private val binWidth: Int) {

    class Placed(val x: Int, val y: Int, val dx: Int, val dy: Int)

    private class R(val x: Int, val y: Int, val w: Int, val h: Int)

    private var free: List<R> = listOf(R(0, 0, binLength, binWidth))

    fun insert(dx: Int, dy: Int, heuristic: FitHeuristic): Placed? {
        var best: Placed? = null
        var bestS1 = Long.MAX_VALUE
        var bestS2 = Long.MAX_VALUE
        val orientations = if (dx == dy) listOf(dx to dy) else listOf(dx to dy, dy to dx)

        for (f in free) {
            for ((iw, ih) in orientations) {
                if (iw > f.w || ih > f.h) continue
                val lw = (f.w - iw).toLong()
                val lh = (f.h - ih).toLong()
                val s1: Long
                val s2: Long
                when (heuristic) {
                    FitHeuristic.SHORT_SIDE -> { s1 = minOf(lw, lh); s2 = maxOf(lw, lh) }
                    FitHeuristic.LONG_SIDE -> { s1 = maxOf(lw, lh); s2 = minOf(lw, lh) }
                    FitHeuristic.AREA -> { s1 = f.w.toLong() * f.h - iw.toLong() * ih; s2 = minOf(lw, lh) }
                    FitHeuristic.FRONT -> { s1 = (f.x + iw).toLong(); s2 = f.y.toLong() }
                }
                if (s1 < bestS1 || (s1 == bestS1 && s2 < bestS2)) {
                    best = Placed(f.x, f.y, iw, ih)
                    bestS1 = s1
                    bestS2 = s2
                }
            }
        }
        val placed = best ?: return null
        splitAndPrune(placed)
        return placed
    }

    private fun splitAndPrune(p: Placed) {
        val next = ArrayList<R>(free.size + 4)
        for (f in free) {
            val intersects = !(p.x >= f.x + f.w || p.x + p.dx <= f.x || p.y >= f.y + f.h || p.y + p.dy <= f.y)
            if (!intersects) {
                next += f
                continue
            }
            if (p.x > f.x) next += R(f.x, f.y, p.x - f.x, f.h)
            if (p.x + p.dx < f.x + f.w) next += R(p.x + p.dx, f.y, f.x + f.w - (p.x + p.dx), f.h)
            if (p.y > f.y) next += R(f.x, f.y, f.w, p.y - f.y)
            if (p.y + p.dy < f.y + f.h) next += R(f.x, p.y + p.dy, f.w, f.y + f.h - (p.y + p.dy))
        }
        free = prune(next)
    }

    private fun prune(rects: List<R>): List<R> {
        val result = ArrayList<R>(rects.size)
        for (i in rects.indices) {
            val a = rects[i]
            var contained = false
            for (j in rects.indices) {
                if (i == j) continue
                val b = rects[j]
                if (a.x >= b.x && a.y >= b.y && a.x + a.w <= b.x + b.w && a.y + a.h <= b.y + b.h) {
                    val same = a.x == b.x && a.y == b.y && a.w == b.w && a.h == b.h
                    if (!same || j < i) {
                        contained = true
                        break
                    }
                }
            }
            if (!contained) result += a
        }
        return result
    }
}
