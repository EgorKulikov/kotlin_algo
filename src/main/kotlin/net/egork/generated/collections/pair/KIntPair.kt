package net.egork.generated.collections.pair

class KIntPair<K> private constructor(val first: K, val second: Int) : Comparable<KIntPair<K>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as KIntPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second
        return result
    }

    fun swap(): IntVPair<K> = IntVPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: KIntPair<K>): Int {
        val value = (first as Comparable<K>).compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second.compareTo(other.second)
    }

    companion object {
        fun <K> makePair(first: K, second: Int): KIntPair<K> = KIntPair(first, second)
    }
}
