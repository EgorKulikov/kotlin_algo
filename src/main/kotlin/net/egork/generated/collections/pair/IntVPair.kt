package net.egork.generated.collections.pair

class IntVPair<V> private constructor(val first: Int, val second: V) : Comparable<IntVPair<V>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as IntVPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): KIntPair<V> = KIntPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: IntVPair<V>): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return (second as Comparable<V>).compareTo(other.second)
    }

    companion object {
        fun <V> makePair(first: Int, second: V): IntVPair<V> = IntVPair(first, second)
    }
}
