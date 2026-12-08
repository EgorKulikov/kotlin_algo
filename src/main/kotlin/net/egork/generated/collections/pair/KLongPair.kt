package net.egork.generated.collections.pair

class KLongPair<K> private constructor(val first: K, val second: Long) : Comparable<KLongPair<K>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as KLongPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): LongVPair<K> = LongVPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: KLongPair<K>): Int {
        val value = (first as Comparable<K>).compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun <K> makePair(first: K, second: Long): KLongPair<K> = KLongPair(first, second)
    }
}
