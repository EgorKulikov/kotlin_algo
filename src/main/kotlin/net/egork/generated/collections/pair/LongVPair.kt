package net.egork.generated.collections.pair

class LongVPair<V> private constructor(val first: Long, val second: V) : Comparable<LongVPair<V>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as LongVPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): KLongPair<V> = KLongPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: LongVPair<V>): Int {
        val value = first.compareTo(other.first)
        if (value != 0) {
            return value
        }
        return (second as Comparable<V>).compareTo(other.second)
    }

    companion object {
        fun <V> makePair(first: Long, second: V): LongVPair<V> = LongVPair(first, second)
    }
}
