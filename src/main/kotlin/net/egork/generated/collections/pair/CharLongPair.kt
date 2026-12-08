package net.egork.generated.collections.pair

class CharLongPair(val first: Char, val second: Long) : Comparable<CharLongPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as CharLongPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): LongCharPair = LongCharPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: CharLongPair): Int {
        val value = first - other.first
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Char, second: Long): CharLongPair = CharLongPair(first, second)
    }
}
