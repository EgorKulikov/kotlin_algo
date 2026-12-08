package net.egork.generated.collections.pair

class LongIntPair(val first: Long, val second: Int) : Comparable<LongIntPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as LongIntPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second
        return result
    }

    fun swap(): IntLongPair = IntLongPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: LongIntPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Long, second: Int): LongIntPair = LongIntPair(first, second)
    }
}
