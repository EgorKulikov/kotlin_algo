package net.egork.geometry

class Ray {
    val base: Point
    val line: Line
    private val perpendicular: Line

    constructor(base: Point, direction: Double) {
        this.base = base
        line = Line(base, direction)
        this.perpendicular = line.perpendicular(base)
    }

    constructor(base: Point, other: Point) {
        this.base = base
        line = base.line(other)!!
        this.perpendicular = line.perpendicular(base)
    }

    fun contains(point: Point): Boolean = line.contains(point) && perpendicular.value(point) > -epsilon

    fun distance(point: Point): Double {
        if (perpendicular.value(point) > -epsilon) {
            return line.distance(point)
        }
        return base.distance(point)
    }
}
