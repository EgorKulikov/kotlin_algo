package net.egork.geometry

class Vector {
    val x: Double
    val y: Double
    val point: Point

    constructor(x: Double, y: Double) {
        this.x = x
        this.y = y
        point = Point(x, y)
    }

    constructor(point: Point) {
        this.x = point.x
        this.y = point.y
        this.point = point
    }

    constructor(from: Point, to: Point) : this(to.x - from.x, to.y - from.y)

    fun angleTo(other: Vector): Double = canonicalAngle(other.point.angle - point.angle)

    val length: Double get() = point.value

    val angle: Double get() = point.angle
}
