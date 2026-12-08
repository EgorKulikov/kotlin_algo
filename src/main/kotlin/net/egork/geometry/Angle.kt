package net.egork.geometry

import kotlin.math.abs
import kotlin.math.atan2

class Angle(val o: Point, val a: Point, val b: Point) {
    val value: Double
        get() {
            val x1 = a.x - o.x
            val y1 = a.y - o.y
            val x2 = b.x - o.x
            val y2 = b.y - o.y
            val scal = x1 * x2 + y1 * y2
            val vect = x1 * y2 - x2 * y1
            return abs(atan2(vect, scal))
        }
}
