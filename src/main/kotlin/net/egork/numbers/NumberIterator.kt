package net.egork.numbers

abstract class NumberIterator protected constructor(base: Int) {
    protected val base: Long = base.toLong()
    protected val power: LongArray = generatePowers(base.toLong(), Long.MAX_VALUE)

    protected constructor() : this(10)

    protected abstract fun process(prefix: Long, remainingDigits: Int)

    fun run(from: Long, to: Long) {
        if (from < 0 || from > to) {
            throw IllegalArgumentException()
        }
        var lo = from
        val hi = to + 1
        var i = 0
        while (true) {
            if (i != power.size - 1 && lo / power[i + 1] != hi / power[i + 1]) {
                val prefix = lo / power[i + 1] * base
                var j = (lo / power[i] % base).toInt()
                while (j < base) {
                    process(prefix + j, i)
                    j++
                }
                lo /= power[i + 1]
                lo++
                lo *= power[i + 1]
            } else {
                var upTo = hi / power[i] % base
                var prefix = lo / power[i] / base * base
                var j = (lo / power[i] % base).toInt()
                while (j < upTo) {
                    process(prefix + j, i)
                    j++
                }
                for (k in i - 1 downTo 0) {
                    upTo = hi / power[k] % base
                    prefix = hi / power[k + 1] * base
                    j = 0
                    while (j < upTo) {
                        process(prefix + j, k)
                        j++
                    }
                }
                break
            }
            i++
        }
    }
}
