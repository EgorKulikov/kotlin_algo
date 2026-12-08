package net.egork.generated.collections.pair

class KCharPair<K> private constructor(val first: K, val second: Char) : Comparable<KCharPair<K>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as KCharPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): CharVPair<K> = CharVPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: KCharPair<K>): Int {
        val value = (first as Comparable<K>).compareTo(other.first)
        if (value != 0) {
            return value
        }
        return second - other.second
    }

    companion object {
        fun <K> makePair(first: K, second: Char): KCharPair<K> = KCharPair(first, second)
    }
}
