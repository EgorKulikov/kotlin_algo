package net.egork.string

class CompositeStringHash(private val first: StringHash, private val second: StringHash) : AbstractStringHash() {
    init {
        ensureCapacity(first.length + 1)
    }

    private fun ensureCapacity(length: Int) {
        if (firstPower.size >= length) {
            return
        }
        val newLength = maxOf(length + 1, firstPower.size shl 1)
        val oldFirst = firstPower
        val oldSecond = secondPower
        val newFirst = LongArray(newLength)
        val newSecond = LongArray(newLength)
        System.arraycopy(oldFirst, 0, newFirst, 0, oldFirst.size)
        System.arraycopy(oldSecond, 0, newSecond, 0, oldSecond.size)
        newFirst[0] = 1
        newSecond[0] = 1
        for (i in maxOf(oldFirst.size, 1) until newLength) {
            newFirst[i] = newFirst[i - 1] * MULTIPLIER % FIRST_MOD
            newSecond[i] = newSecond[i - 1] * MULTIPLIER % SECOND_MOD
        }
        firstPower = newFirst
        secondPower = newSecond
    }

    override fun hash(from: Int, to: Int): Long {
        val firstFirst: Long
        val firstSecond: Long
        val secondFirst: Long
        val secondSecond: Long
        if (to <= first.length) {
            secondFirst = 0
            secondSecond = 0
        } else {
            val value = second.hash(maxOf(0, from - first.length), to - first.length)
            secondFirst = value ushr 32
            secondSecond = value and ((1L shl 32) - 1)
        }
        if (from >= first.length) {
            firstFirst = 0
            firstSecond = 0
        } else {
            val value = first.hash(from, minOf(to, first.length))
            firstFirst = value ushr 32
            firstSecond = value and ((1L shl 32) - 1)
        }
        return (((firstFirst + secondFirst * firstPower[maxOf(0, first.length - from)]) % FIRST_MOD) shl 32) +
                ((firstSecond + secondSecond * secondPower[maxOf(0, first.length - from)]) % SECOND_MOD)
    }

    override val length: Int get() = first.length + second.length

    companion object {
        private var firstPower: LongArray = LongArray(0)
        private var secondPower: LongArray = LongArray(0)
    }
}
