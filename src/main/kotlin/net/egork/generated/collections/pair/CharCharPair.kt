package net.egork.generated.collections.pair

class CharCharPair(val first: Char, val second: Char) : Comparable<CharCharPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as CharCharPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): CharCharPair = CharCharPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: CharCharPair): Int {
        val value = first - other.first
        if (value != 0) {
            return value
        }
        return second - other.second
    }

    companion object {
        fun makePair(first: Char, second: Char): CharCharPair = CharCharPair(first, second)
    }
}
