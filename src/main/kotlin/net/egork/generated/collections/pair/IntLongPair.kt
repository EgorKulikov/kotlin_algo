package net.egork.generated.collections.pair

class IntLongPair(val first: Int, val second: Long) : Comparable<IntLongPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as IntLongPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): LongIntPair = LongIntPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: IntLongPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Int, second: Long): IntLongPair = IntLongPair(first, second)
    }
}
