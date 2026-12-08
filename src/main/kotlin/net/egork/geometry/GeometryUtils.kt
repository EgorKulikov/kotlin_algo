package net.egork.geometry

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.math.sqrt

var epsilon: Double = 1e-8

fun fastHypot(vararg x: Double): Double {
    return if (x.size == 0) {
        0.0
    } else if (x.size == 1) {
        abs(x[0])
    } else {
        var sumSquares = 0.0
        for (value in x) {
            sumSquares += value * value
        }
        sqrt(sumSquares)
    }
}

fun fastHypot(x: Double, y: Double): Double = sqrt(x * x + y * y)

fun fastHypot(x: DoubleArray, y: DoubleArray): Double {
    return if (x.size == 0) {
        0.0
    } else if (x.size == 1) {
        abs(x[0] - y[0])
    } else {
        var sumSquares = 0.0
        for (i in x.indices) {
            val diff = x[i] - y[i]
            sumSquares += diff * diff
        }
        sqrt(sumSquares)
    }
}

fun fastHypot(x: IntArray, y: IntArray): Double {
    return if (x.size == 0) {
        0.0
    } else if (x.size == 1) {
        abs(x[0] - y[0]).toDouble()
    } else {
        var sumSquares = 0.0
        for (i in x.indices) {
            val diff = (x[i] - y[i]).toDouble()
            sumSquares += diff * diff
        }
        sqrt(sumSquares)
    }
}

fun missileTrajectoryLength(v: Double, angle: Double, g: Double): Double = (v * v * sin(2 * angle)) / g

fun sphereVolume(radius: Double): Double = 4 * PI * radius * radius * radius / 3

fun triangleArea(first: Double, second: Double, third: Double): Double {
    val p = (first + second + third) / 2
    return sqrt(p * (p - first) * (p - second) * (p - third))
}

fun canonicalAngle(angle: Double): Double {
    var result = angle
    while (result > PI) {
        result -= 2 * PI
    }
    while (result < -PI) {
        result += 2 * PI
    }
    return result
}

fun positiveAngle(angle: Double): Double {
    var result = angle
    while (result > 2 * PI - epsilon) {
        result -= 2 * PI
    }
    while (result < -epsilon) {
        result += 2 * PI
    }
    return result
}
