package net.egork.generated.collections.pair

class DoubleVPair<V> private constructor(val first: Double, val second: V) : Comparable<DoubleVPair<V>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as DoubleVPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): KDoublePair<V> = KDoublePair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: DoubleVPair<V>): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return (second as Comparable<V>).compareTo(other.second)
    }

    companion object {
        fun <V> makePair(first: Double, second: V): DoubleVPair<V> = DoubleVPair(first, second)
    }
}
