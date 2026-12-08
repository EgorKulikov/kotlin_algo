package net.egork.geometry

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class Quaternion(val s: Double, val x: Double, val y: Double, val z: Double) {
    constructor(x: Double, y: Double, z: Double) : this(0.0, x, y, z)

    fun normalize(): Quaternion = divide(this, abs)

    fun rotation(phi: Double): Quaternion {
        val sn = sin(phi / 2)
        return Quaternion(cos(phi / 2), x * sn, y * sn, z * sn)
    }

    fun conj(g: Quaternion): Quaternion = divide(multiply(g, this), g)

    fun rotate(i: Quaternion, phi: Double): Quaternion = conj(i.rotation(phi))

    fun conj(): Quaternion = Quaternion(s, -x, -y, -z)

    val norm: Double get() = s * s + x * x + y * y + z * z

    fun orthogonal(): Quaternion {
        return if (abs(y) > epsilon) {
            Quaternion(y, -x, 0.0)
        } else {
            Quaternion(z, 0.0, -x)
        }
    }

    val abs: Double get() = sqrt(norm)

    fun vector(): Quaternion = Quaternion(x, y, z)

    override fun toString(): String = "($s, $x, $y, $z)"

    companion object {
        val EX = Quaternion(1.0, 0.0, 0.0)
        val EY = Quaternion(0.0, 1.0, 0.0)
        val EZ = Quaternion(0.0, 0.0, 1.0)

        fun add(a: Quaternion, b: Quaternion): Quaternion = Quaternion(a.s + b.s, a.x + b.x, a.y + b.y, a.z + b.z)

        fun subtract(a: Quaternion, b: Quaternion): Quaternion =
            Quaternion(a.s - b.s, a.x - b.x, a.y - b.y, a.z - b.z)

        fun multiply(a: Quaternion, b: Quaternion): Quaternion {
            return Quaternion(
                a.s * b.s - a.x * b.x - a.y * b.y - a.z * b.z,
                a.s * b.x + a.x * b.s + a.y * b.z - a.z * b.y,
                a.s * b.y + a.y * b.s + a.z * b.x - a.x * b.z,
                a.s * b.z + a.z * b.s + a.x * b.y - a.y * b.x
            )
        }

        fun multiply(a: Quaternion, b: Double): Quaternion = Quaternion(a.s * b, a.x * b, a.y * b, a.z * b)

        fun divide(a: Quaternion, b: Quaternion): Quaternion = divide(multiply(a, b.conj()), b.norm)

        fun divide(a: Quaternion, b: Double): Quaternion = Quaternion(a.s / b, a.x / b, a.y / b, a.z / b)

        fun scalarProduct(a: Quaternion, b: Quaternion): Double = -multiply(a, b).s

        fun vectorProduct(a: Quaternion, b: Quaternion): Quaternion = multiply(a, b).vector()

        fun mixProduct(a: Quaternion, b: Quaternion, c: Quaternion): Double = scalarProduct(a, vectorProduct(b, c))

        fun minRotation(a: Quaternion, b: Quaternion): Quaternion {
            val na = a.normalize()
            val nb = b.normalize()
            return if (isOpposite(na, nb)) {
                nb.orthogonal().rotation(PI)
            } else {
                multiply(na, add(na, nb)).conj()
            }
        }

        fun basisRotation(nx: Quaternion, ny: Quaternion): Quaternion {
            val x = nx.normalize()
            var y = ny.normalize()
            val a = minRotation(x, EX)
            y = y.conj(a)
            var b = minRotation(y, EY)
            if (isOpposite(y, EY)) {
                b = EX.rotation(PI)
            }
            return multiply(b, a)
        }

        fun isOpposite(a: Quaternion, b: Quaternion): Boolean {
            return abs(a.s + b.s) < epsilon && abs(a.x + b.x) < epsilon &&
                abs(a.y + b.y) < epsilon && abs(a.z + b.z) < epsilon
        }
    }
}
