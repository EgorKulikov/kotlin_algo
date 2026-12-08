package net.egork.generated.collections.pair

class DoubleDoublePair(val first: Double, val second: Double) : Comparable<DoubleDoublePair> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as DoubleDoublePair
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): DoubleDoublePair = DoubleDoublePair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    override fun compareTo(other: DoubleDoublePair): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun makePair(first: Double, second: Double): DoubleDoublePair = DoubleDoublePair(first, second)
    }
}
