package net.egork.generated.collections.pair

class IntCharPair(val first: Int, val second: Char) : Comparable<IntCharPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as IntCharPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): CharIntPair = CharIntPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: IntCharPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second - other.second
    }

    companion object {
        fun makePair(first: Int, second: Char): IntCharPair = IntCharPair(first, second)
    }
}
