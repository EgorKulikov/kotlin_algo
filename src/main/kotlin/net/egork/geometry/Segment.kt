package net.egork.geometry

import kotlin.math.min

class Segment(val a: Point, val b: Point) {
    private var distance = Double.NaN
    private var cachedLine: Line? = null

    val length: Double
        get() {
            if (distance.isNaN()) {
                distance = a.distance(b)
            }
            return distance
        }

    fun distance(point: Point): Double {
        val length = this.length
        val left = point.distance(a)
        if (length < epsilon) {
            return left
        }
        val right = point.distance(b)
        if (left * left > right * right + length * length) {
            return right
        }
        if (right * right > left * left + length * length) {
            return left
        }
        return point.distance(line!!)
    }

    // null when there is no single intersection point
    fun intersect(other: Segment, includeEnds: Boolean): Point? {
        val line = this.line!!
        val otherLine = other.a.line(other.b)!!
        if (line.parallel(otherLine)) {
            return null
        }
        val intersection = line.intersect(otherLine)!!
        return if (contains(intersection, includeEnds) && other.contains(intersection, includeEnds)) {
            intersection
        } else {
            null
        }
    }

    fun contains(point: Point, includeEnds: Boolean): Boolean {
        if (a == point || b == point) {
            return includeEnds
        }
        if (a == b) {
            return false
        }
        val line = this.line!!
        if (!line.contains(point)) {
            return false
        }
        val perpendicular = line.perpendicular(a)
        val aValue = perpendicular.value(a)
        val bValue = perpendicular.value(b)
        val pointValue = perpendicular.value(point)
        return aValue < pointValue && pointValue < bValue || bValue < pointValue && pointValue < aValue
    }

    // null when the ends coincide
    val line: Line?
        get() {
            if (cachedLine == null) {
                cachedLine = a.line(b)
            }
            return cachedLine
        }

    fun middle(): Point = Point((a.x + b.x) / 2, (a.y + b.y) / 2)

    fun intersect(circle: Circle): Array<Point> {
        val result = line!!.intersect(circle)
        if (result.size == 0) {
            return result
        }
        if (result.size == 1) {
            if (contains(result[0], true)) {
                return result
            }
            return arrayOf()
        }
        if (contains(result[0], true)) {
            if (contains(result[1], true)) {
                return result
            }
            return arrayOf(result[0])
        }
        if (contains(result[1], true)) {
            return arrayOf(result[1])
        }
        return arrayOf()
    }

    fun intersect(line: Line): Point? {
        val selfLine = this.line!!
        val intersect = selfLine.intersect(line) ?: return null
        if (contains(intersect, true)) {
            return intersect
        }
        return null
    }

    fun distance(other: Segment): Double {
        val line = this.line
        val otherLine = other.line
        val p = if (line == null || otherLine == null) null else line.intersect(otherLine)
        if (p != null && contains(p, true) && other.contains(p, true)) {
            return 0.0
        }
        return min(min(other.distance(a), other.distance(b)), min(distance(other.a), distance(other.b)))
    }
}
