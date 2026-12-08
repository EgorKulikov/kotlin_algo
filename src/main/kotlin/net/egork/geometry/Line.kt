package net.egork.geometry

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Line {
    val a: Double
    val b: Double
    val c: Double

    constructor(p: Point, angle: Double) {
        a = sin(angle)
        b = -cos(angle)
        c = -p.x * a - p.y * b
    }

    constructor(a: Double, b: Double, c: Double) {
        val h = fastHypot(a, b)
        this.a = a / h
        this.b = b / h
        this.c = c / h
    }

    // null when the lines are parallel
    fun intersect(other: Line): Point? {
        if (parallel(other)) {
            return null
        }
        val determinant = b * other.a - a * other.b
        val x = (c * other.b - b * other.c) / determinant
        val y = (a * other.c - c * other.a) / determinant
        return Point(x, y)
    }

    fun parallel(other: Line): Boolean = abs(a * other.b - b * other.a) < epsilon

    fun contains(point: Point): Boolean = abs(value(point)) < epsilon

    fun perpendicular(point: Point): Line = Line(-b, a, b * point.x - a * point.y)

    fun value(point: Point): Double = a * point.x + b * point.y + c

    fun intersect(circle: Circle): Array<Point> {
        val distance = distance(circle.center)
        if (distance > circle.radius + epsilon) {
            return arrayOf()
        }
        val intersection = intersect(perpendicular(circle.center))!!
        if (abs(distance - circle.radius) < epsilon) {
            return arrayOf(intersection)
        }
        val shift = sqrt(circle.radius * circle.radius - distance * distance)
        return arrayOf(
            Point(intersection.x + shift * b, intersection.y - shift * a),
            Point(intersection.x - shift * b, intersection.y + shift * a)
        )
    }

    fun distance(center: Point): Double = abs(value(center))

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Line) {
            return false
        }
        if (!parallel(other)) {
            return false
        }
        if (abs(a * other.c - c * other.a) > epsilon || abs(b * other.c - c * other.b) > epsilon) {
            return false
        }
        return true
    }

    val angle: Double get() = atan2(-a, b)
}
