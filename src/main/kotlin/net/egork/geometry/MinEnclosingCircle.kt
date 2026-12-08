package net.egork.geometry

import kotlin.math.sqrt

/**
 * Smallest circle containing all the points (at least one point), by Welzl's randomized incremental algorithm
 * in expected O(n). The input array is not modified.
 */
fun minEnclosingCircle(points: Array<Point>): Circle {
    val n = points.size
    val x = DoubleArray(n) { points[it].x }
    val y = DoubleArray(n) { points[it].y }
    var seed = System.nanoTime() or 1L
    for (i in n - 1 downTo 1) {
        seed = seed xor (seed shl 13)
        seed = seed xor (seed ushr 7)
        seed = seed xor (seed shl 17)
        val j = ((seed ushr 1) % (i + 1)).toInt()
        val tx = x[i]
        x[i] = x[j]
        x[j] = tx
        val ty = y[i]
        y[i] = y[j]
        y[j] = ty
    }
    // current circle: center (cx, cy), squared radius r2; a tiny slack keeps boundary points from triggering rebuilds
    var cx = x[0]
    var cy = y[0]
    var r2 = 0.0
    for (i in 1 until n) {
        if ((x[i] - cx) * (x[i] - cx) + (y[i] - cy) * (y[i] - cy) <= r2 * (1 + 1e-12) + 1e-18) {
            continue
        }
        cx = x[i]
        cy = y[i]
        r2 = 0.0
        for (j in 0 until i) {
            if ((x[j] - cx) * (x[j] - cx) + (y[j] - cy) * (y[j] - cy) <= r2 * (1 + 1e-12) + 1e-18) {
                continue
            }
            cx = (x[i] + x[j]) / 2
            cy = (y[i] + y[j]) / 2
            r2 = (x[i] - cx) * (x[i] - cx) + (y[i] - cy) * (y[i] - cy)
            for (k in 0 until j) {
                if ((x[k] - cx) * (x[k] - cx) + (y[k] - cy) * (y[k] - cy) <= r2 * (1 + 1e-12) + 1e-18) {
                    continue
                }
                val bx = x[j] - x[i]
                val by = y[j] - y[i]
                val ax = x[k] - x[i]
                val ay = y[k] - y[i]
                val d = 2 * (bx * ay - by * ax)
                if (d == 0.0) {
                    continue
                }
                val b2 = bx * bx + by * by
                val a2 = ax * ax + ay * ay
                val ox = (ay * b2 - by * a2) / d
                val oy = (bx * a2 - ax * b2) / d
                cx = x[i] + ox
                cy = y[i] + oy
                r2 = ox * ox + oy * oy
            }
        }
    }
    return Circle(Point(cx, cy), sqrt(r2))
}
