package net.egork.geometry

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2

class Polygon(vararg vertices: Point) {
    val vertices: Array<Point> = Array(vertices.size) { vertices[it] }
    private var cachedSides: Array<Segment>? = null

    fun area(): Double {
        var sum = 0.0
        for (i in 1 until vertices.size) {
            sum += (vertices[i].x - vertices[i - 1].x) * (vertices[i].y + vertices[i - 1].y)
        }
        sum += (vertices[0].x - vertices[vertices.size - 1].x) * (vertices[0].y + vertices[vertices.size - 1].y)
        return abs(sum) / 2
    }

    fun center(): Point {
        var sx = 0.0
        var sy = 0.0
        for (point in vertices) {
            sx += point.x
            sy += point.y
        }
        return Point(sx / vertices.size, sy / vertices.size)
    }

    fun contains(point: Point): Boolean = contains(point, false)

    fun contains(point: Point, strict: Boolean): Boolean {
        for (segment in sides) {
            if (segment.contains(point, true)) {
                return !strict
            }
        }
        var totalAngle = canonicalAngle(
            atan2(vertices[0].y - point.y, vertices[0].x - point.x) -
                atan2(vertices[vertices.size - 1].y - point.y, vertices[vertices.size - 1].x - point.x)
        )
        for (i in 1 until vertices.size) {
            totalAngle += canonicalAngle(
                atan2(vertices[i].y - point.y, vertices[i].x - point.x) -
                    atan2(vertices[i - 1].y - point.y, vertices[i - 1].x - point.x)
            )
        }
        return abs(totalAngle) > PI
    }

    val sides: Array<Segment>
        get() {
            var result = cachedSides
            if (result == null) {
                val n = vertices.size
                result = Array(n) { Segment(vertices[it], vertices[if (it == n - 1) 0 else it + 1]) }
                cachedSides = result
            }
            return result
        }

    fun perimeter(): Double {
        var result = vertices[0].distance(vertices[vertices.size - 1])
        for (i in 1 until vertices.size) {
            result += vertices[i].distance(vertices[i - 1])
        }
        return result
    }

    companion object {
        fun over(a: Point, b: Point, c: Point): Boolean =
            a.x * (b.y - c.y) + b.x * (c.y - a.y) + c.x * (a.y - b.y) < -epsilon

        private fun under(a: Point, b: Point, c: Point): Boolean =
            a.x * (b.y - c.y) + b.x * (c.y - a.y) + c.x * (a.y - b.y) > epsilon

        fun convexHull(points: Array<Point>): Polygon {
            if (points.size == 1) {
                return Polygon(*points)
            }
            points.sortWith(Comparator { o1, o2 ->
                val value = o1.x.compareTo(o2.x)
                if (value != 0) value else o1.y.compareTo(o2.y)
            })
            val left = points[0]
            val right = points[points.size - 1]
            val up = ArrayList<Point>()
            val down = ArrayList<Point>()
            for (point in points) {
                if (point === left || point === right || !under(left, point, right)) {
                    while (up.size >= 2 && under(up[up.size - 2], up[up.size - 1], point)) {
                        up.removeAt(up.size - 1)
                    }
                    up.add(point)
                }
                if (point === left || point === right || !over(left, point, right)) {
                    while (down.size >= 2 && over(down[down.size - 2], down[down.size - 1], point)) {
                        down.removeAt(down.size - 1)
                    }
                    down.add(point)
                }
            }
            val result = arrayOfNulls<Point>(up.size + down.size - 2)
            var index = 0
            for (point in up) {
                result[index++] = point
            }
            for (i in down.size - 2 downTo 1) {
                result[index++] = down[i]
            }
            @Suppress("UNCHECKED_CAST")
            return Polygon(*(result as Array<Point>))
        }

        fun triangleArea(a: Point, b: Point, c: Point): Double =
            abs((a.x - b.x) * (a.y + b.y) + (b.x - c.x) * (b.y + c.y) + (c.x - a.x) * (c.y + a.y)) / 2
    }
}
