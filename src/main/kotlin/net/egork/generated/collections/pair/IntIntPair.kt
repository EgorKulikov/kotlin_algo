package net.egork.generated.collections.pair

class IntIntPair(val first: Int, val second: Int) : Comparable<IntIntPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as IntIntPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first
        result = 31 * result + second
        return result
    }

    fun swap(): IntIntPair = IntIntPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: IntIntPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Int, second: Int): IntIntPair = IntIntPair(first, second)
    }
}
