package net.egork.generated.collections.pair

class LongDoublePair(val first: Long, val second: Double) : Comparable<LongDoublePair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as LongDoublePair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): DoubleLongPair = DoubleLongPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: LongDoublePair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Long, second: Double): LongDoublePair = LongDoublePair(first, second)
    }
}
