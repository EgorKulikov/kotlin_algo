package net.egork.numbers

class Interpolation(values: LongArray, private val mod: Long, revFact: LongArray) {
    private val values: LongArray = values.clone()
    private val coef: LongArray = LongArray(values.size)

    constructor(values: LongArray, mod: Long) : this(values, mod, generateReverseFactorials(values.size, mod))

    init {
        for (i in values.indices) {
            coef[i] = values[i] * revFact[i] % mod * revFact[values.size - i - 1] % mod
            if (((values.size - i - 1) and 1) == 1) {
                coef[i] = mod - coef[i]
            }
        }
    }

    fun calculate(x: Long): Long {
        var arg = x % mod
        if (arg < 0) {
            arg += mod
        }
        if (arg < values.size) {
            return values[arg.toInt()]
        }
        var product = 1L
        for (j in values.indices) {
            product *= arg - j
            product %= mod
        }
        var answer = 0L
        for (i in values.indices) {
            answer += coef[i] * product % mod * reverse(arg - i, mod) % mod
        }
        return answer % mod
    }
}
