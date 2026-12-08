package net.egork.generated.collections.pair

class IntDoublePair(val first: Int, val second: Double) : Comparable<IntDoublePair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as IntDoublePair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): DoubleIntPair = DoubleIntPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: IntDoublePair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Int, second: Double): IntDoublePair = IntDoublePair(first, second)
    }
}
