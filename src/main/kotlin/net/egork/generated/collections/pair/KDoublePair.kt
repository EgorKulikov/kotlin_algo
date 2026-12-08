package net.egork.generated.collections.pair

class KDoublePair<K> private constructor(val first: K, val second: Double) : Comparable<KDoublePair<K>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as KDoublePair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): DoubleVPair<K> = DoubleVPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: KDoublePair<K>): Int {
        val value = (first as Comparable<K>).compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun <K> makePair(first: K, second: Double): KDoublePair<K> = KDoublePair(first, second)
    }
}
