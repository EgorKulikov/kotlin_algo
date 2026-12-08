package net.egork.string

class SimpleStringHash(string: CharSequence) : AbstractStringHash() {
    private val firstHash: LongArray
    private val secondHash: LongArray

    init {
        val length = string.length
        ensureCapacity(length)
        firstHash = LongArray(length + 1)
        secondHash = LongArray(length + 1)
        var firstPower = 1L
        var secondPower = 1L
        for (i in 0 until length) {
            firstHash[i + 1] = (firstHash[i] + string[i].code * firstPower) % FIRST_MOD
            secondHash[i + 1] = (secondHash[i] + string[i].code * secondPower) % SECOND_MOD
            firstPower *= MULTIPLIER
            firstPower %= FIRST_MOD
            secondPower *= MULTIPLIER
            secondPower %= SECOND_MOD
        }
    }

    override fun hash(from: Int, to: Int): Long {
        return (((firstHash[to] - firstHash[from] + FIRST_MOD) * firstReversePower[from] % FIRST_MOD) shl 32) +
                ((secondHash[to] - secondHash[from] + SECOND_MOD) * secondReversePower[from] % SECOND_MOD)
    }

    override val length: Int get() = firstHash.size - 1

    companion object {
        var firstReversePower: LongArray = LongArray(0)
        var secondReversePower: LongArray = LongArray(0)

        fun ensureCapacity(length: Int) {
            if (firstReversePower.size >= length) {
                return
            }
            val newLength = maxOf(length + 1, firstReversePower.size shl 1)
            val oldFirst = firstReversePower
            val oldSecond = secondReversePower
            val newFirst = LongArray(newLength)
            val newSecond = LongArray(newLength)
            System.arraycopy(oldFirst, 0, newFirst, 0, oldFirst.size)
            System.arraycopy(oldSecond, 0, newSecond, 0, oldSecond.size)
            newFirst[0] = 1
            newSecond[0] = 1
            for (i in maxOf(oldFirst.size, 1) until newLength) {
                newFirst[i] = newFirst[i - 1] * FIRST_REVERSE_MULTIPLIER % FIRST_MOD
                newSecond[i] = newSecond[i - 1] * SECOND_REVERSE_MULTIPLIER % SECOND_MOD
            }
            firstReversePower = newFirst
            secondReversePower = newSecond
        }
    }
}
