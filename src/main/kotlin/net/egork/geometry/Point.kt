package net.egork.geometry

import net.egork.io.InputReader
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class Point(val x: Double, val y: Double) {
    override fun toString(): String = "($x, $y)"

    // null when the points coincide
    fun line(other: Point): Line? {
        if (equals(other)) {
            return null
        }
        val a = other.y - y
        val b = x - other.x
        val c = -a * x - b * y
        return Line(a, b, c)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Point) {
            return false
        }
        return abs(x - other.x) <= epsilon && abs(y - other.y) <= epsilon
    }

    override fun hashCode(): Int {
        var temp = if (x != +0.0) x.toBits() else 0L
        var result = (temp xor (temp ushr 32)).toInt()
        temp = if (y != +0.0) y.toBits() else 0L
        result = 31 * result + (temp xor (temp ushr 32)).toInt()
        return result
    }

    fun distance(other: Point): Double = fastHypot(x - other.x, y - other.y)

    fun distance(line: Line): Double = abs(line.a * x + line.b * y + line.c)

    val value: Double get() = fastHypot(x, y)

    val angle: Double get() = atan2(y, x)

    fun rotate(angle: Double, center: Point): Point {
        val dx = x - center.x
        val dy = y - center.y
        val nx = dx * cos(angle) - dy * sin(angle)
        val ny = dy * cos(angle) + dx * sin(angle)
        return Point(center.x + nx, center.y + ny)
    }

    fun rotate(angle: Double): Point {
        val nx = x * cos(angle) - y * sin(angle)
        val ny = y * cos(angle) + x * sin(angle)
        return Point(nx, ny)
    }

    fun apply(vector: Vector): Point = apply(vector, 1.0)

    fun apply(vector: Vector, ratio: Double): Point = Point(x + vector.x * ratio, y + vector.y * ratio)

    companion object {
        val ORIGIN = Point(0.0, 0.0)

        fun readPoint(inp: InputReader): Point {
            val x = inp.readDouble()
            val y = inp.readDouble()
            return Point(x, y)
        }
    }
}
