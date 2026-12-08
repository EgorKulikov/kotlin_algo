package net.egork.generated.collections.pair

class CharIntPair(val first: Char, val second: Int) : Comparable<CharIntPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as CharIntPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second
        return result
    }

    fun swap(): IntCharPair = IntCharPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: CharIntPair): Int {
        val value = first - other.first
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Char, second: Int): CharIntPair = CharIntPair(first, second)
    }
}
