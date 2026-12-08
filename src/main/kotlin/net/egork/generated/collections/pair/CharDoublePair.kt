package net.egork.generated.collections.pair

class CharDoublePair(val first: Char, val second: Double) : Comparable<CharDoublePair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as CharDoublePair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): DoubleCharPair = DoubleCharPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: CharDoublePair): Int {
        val value = first - other.first
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Char, second: Double): CharDoublePair = CharDoublePair(first, second)
    }
}
