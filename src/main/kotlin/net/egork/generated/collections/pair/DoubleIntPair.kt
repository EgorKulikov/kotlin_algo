package net.egork.generated.collections.pair

class DoubleIntPair(val first: Double, val second: Int) : Comparable<DoubleIntPair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as DoubleIntPair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second
        return result
    }

    fun swap(): IntDoublePair = IntDoublePair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: DoubleIntPair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Double, second: Int): DoubleIntPair = DoubleIntPair(first, second)
    }
}
