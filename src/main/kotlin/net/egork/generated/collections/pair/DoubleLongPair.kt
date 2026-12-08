package net.egork.generated.collections.pair

class DoubleLongPair(val first: Double, val second: Long) : Comparable<DoubleLongPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as DoubleLongPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): LongDoublePair = LongDoublePair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: DoubleLongPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Double, second: Long): DoubleLongPair = DoubleLongPair(first, second)
    }
}
