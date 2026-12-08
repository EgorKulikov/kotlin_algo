package net.egork.numbers

import java.math.BigInteger
import kotlin.math.abs

class Rational(numerator: Long, denominator: Long) : Comparable<Rational> {
    val numerator: Long
    val denominator: Long

    init {
        if (denominator == 0L) {
            throw IllegalArgumentException()
        }
        val g = gcd(abs(numerator), abs(denominator))
        if (denominator > 0) {
            this.numerator = numerator / g
            this.denominator = denominator / g
        } else {
            this.numerator = -numerator / g
            this.denominator = -denominator / g
        }
    }

    override fun toString(): String = "$numerator/$denominator"

    override fun compareTo(other: Rational): Int {
        return BigInteger.valueOf(numerator).multiply(BigInteger.valueOf(other.denominator)).compareTo(
            BigInteger.valueOf(other.numerator).multiply(BigInteger.valueOf(denominator))
        )
    }

    fun add(other: Rational): Rational {
        return Rational(
            numerator * other.denominator + denominator * other.numerator,
            denominator * other.denominator
        )
    }

    fun reverse(): Rational {
        if (numerator == 0L) {
            throw ArithmeticException()
        }
        return Rational(denominator, numerator)
    }

    fun multiply(number: Long): Rational = Rational(numerator * number, denominator)

    fun subtract(other: Rational): Rational {
        return Rational(
            numerator * other.denominator - denominator * other.numerator,
            denominator * other.denominator
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Rational) {
            return false
        }
        return denominator == other.denominator && numerator == other.numerator
    }

    override fun hashCode(): Int {
        var result = (numerator xor (numerator ushr 32)).toInt()
        result = 31 * result + (denominator xor (denominator ushr 32)).toInt()
        return result
    }

    fun divide(number: Long): Rational = Rational(numerator, denominator * number)

    fun floor(): Long {
        return if (numerator >= 0) {
            numerator / denominator
        } else {
            (numerator - denominator + 1) / denominator
        }
    }

    fun ceil(): Long {
        return if (numerator >= 0) {
            (numerator + denominator - 1) / denominator
        } else {
            numerator / denominator
        }
    }

    fun divide(other: Rational): Rational = Rational(numerator * other.denominator, other.numerator * denominator)

    fun multiply(other: Rational): Rational = Rational(numerator * other.numerator, other.denominator * denominator)

    val value: Double get() = numerator.toDouble() / denominator

    fun abs(): Rational {
        if (numerator >= 0) {
            return this
        }
        return Rational(-numerator, denominator)
    }

    companion object {
        val MAX_VALUE = Rational(Int.MAX_VALUE.toLong(), 1)
        val MIN_VALUE = Rational(Int.MIN_VALUE.toLong(), 1)
        val ONE = Rational(1, 1)
        val ZERO = Rational(0, 1)
    }
}
