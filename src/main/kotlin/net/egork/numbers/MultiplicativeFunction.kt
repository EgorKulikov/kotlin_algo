package net.egork.numbers

abstract class MultiplicativeFunction {
    protected abstract fun value(p: Long, exponent: Int, power: Long): Long

    fun calculate(argument: Long): Long {
        var rem = argument
        var value = 1L
        var i = 2L
        while (i * i <= rem) {
            if (rem % i == 0L) {
                var exponent = 0
                var power = 1L
                do {
                    exponent++
                    power *= i
                    rem /= i
                } while (rem % i == 0L)
                value *= value(i, exponent, power)
            }
            i++
        }
        if (rem != 1L) {
            value *= value(rem, 1, rem)
        }
        return value
    }

    fun calculateUpTo(upTo: Int): LongArray {
        val divisor = generateDivisorTable(upTo)
        val result = LongArray(upTo)
        if (upTo <= 1) {
            return result
        }
        result[1] = 1
        for (i in 2 until upTo) {
            var iDivided = i
            var exponent = 0
            do {
                iDivided /= divisor[i]
                exponent++
            } while (iDivided % divisor[i] == 0)
            result[i] = result[iDivided] * value(divisor[i].toLong(), exponent, (i / iDivided).toLong())
        }
        return result
    }

    companion object {
        val DIVISOR_COUNT: MultiplicativeFunction = object : MultiplicativeFunction() {
            override fun value(p: Long, exponent: Int, power: Long): Long = (exponent + 1).toLong()
        }

        val DIVISOR_SUM: MultiplicativeFunction = object : MultiplicativeFunction() {
            override fun value(p: Long, exponent: Int, power: Long): Long = (power * p - 1) / (p - 1)
        }

        val PHI: MultiplicativeFunction = object : MultiplicativeFunction() {
            override fun value(p: Long, exponent: Int, power: Long): Long = power / p * (p - 1)
        }

        val MOBIUS: MultiplicativeFunction = object : MultiplicativeFunction() {
            override fun value(p: Long, exponent: Int, power: Long): Long = if (exponent == 1) -1 else 0
        }
    }
}
