package net.egork.string

class ExpandableStringHash : AbstractStringHash() {
    private var firstHash: LongArray
    private var secondHash: LongArray
    private var firstPower = 1L
    private var secondPower = 1L
    override var length: Int = 0
        private set
    private val s = StringBuilder()

    init {
        SimpleStringHash.ensureCapacity(length)
        firstHash = LongArray(length + 1)
        secondHash = LongArray(length + 1)
    }

    private fun ensureLocalCapacity(length: Int) {
        if (firstHash.size > length) {
            return
        }
        val newLength = maxOf(length + 1, firstHash.size shl 1)
        SimpleStringHash.ensureCapacity(newLength)
        firstHash = firstHash.copyOf(newLength)
        secondHash = secondHash.copyOf(newLength)
    }

    fun add(c: Char) {
        ensureLocalCapacity(length + 1)
        firstHash[length + 1] = (firstHash[length] + c.code * firstPower) % FIRST_MOD
        secondHash[length + 1] = (secondHash[length] + c.code * secondPower) % SECOND_MOD
        firstPower *= MULTIPLIER
        firstPower %= FIRST_MOD
        secondPower *= MULTIPLIER
        secondPower %= SECOND_MOD
        s.append(c)
        length++
    }

    fun charAt(at: Int): Char {
        return s[at]
    }

    override fun hash(from: Int, to: Int): Long {
        return (((firstHash[to] - firstHash[from] + FIRST_MOD) * SimpleStringHash.firstReversePower[from] % FIRST_MOD) shl 32) +
                ((secondHash[to] - secondHash[from] + SECOND_MOD) * SimpleStringHash.secondReversePower[from] % SECOND_MOD)
    }
}
