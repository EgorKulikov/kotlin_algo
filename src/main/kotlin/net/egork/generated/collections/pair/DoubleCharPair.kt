package net.egork.generated.collections.pair

class DoubleCharPair(val first: Double, val second: Char) : Comparable<DoubleCharPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as DoubleCharPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): CharDoublePair = CharDoublePair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: DoubleCharPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second - other.second
    }

    companion object {
        fun makePair(first: Double, second: Char): DoubleCharPair = DoubleCharPair(first, second)
    }
}
