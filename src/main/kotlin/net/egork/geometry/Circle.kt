package net.egork.geometry

import kotlin.math.sqrt

class Circle(val center: Point, val radius: Double) {
    fun contains(point: Point): Boolean = center.distance(point) < radius + epsilon

    fun strictContains(point: Point): Boolean = center.distance(point) < radius - epsilon

    fun findTouchingPoints(point: Point): Array<Point>? {
        val distance = center.distance(point)
        if (distance < radius - epsilon) {
            return arrayOf()
        }
        if (distance < radius + epsilon) {
            return arrayOf(point)
        }
        val power = Circle(point, sqrt((distance - radius) * (distance + radius)))
        return intersect(power)
    }

    // null when the centers coincide
    fun intersect(other: Circle): Array<Point>? {
        val distance = center.distance(other.center)
        if (distance < epsilon) {
            return null
        }
        val line = Line(
            2 * (other.center.x - center.x), 2 * (other.center.y - center.y),
            other.radius * other.radius - radius * radius + center.x * center.x - other.center.x * other.center.x +
                center.y * center.y - other.center.y * other.center.y
        )
        return line.intersect(this)
    }
}
