package net.egork.generated.collections.pair

class CharVPair<V> private constructor(val first: Char, val second: V) : Comparable<CharVPair<V>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as CharVPair<*>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first.hashCode()
        result = 31 * result + second.hashCode()
        return result
    }

    fun swap(): KCharPair<V> = KCharPair.makePair(second, first)

    override fun toString(): String = "($first,$second)"

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: CharVPair<V>): Int {
        val value = first - other.first
        if (value != 0) {
            return value
        }
        return (second as Comparable<V>).compareTo(other.second)
    }

    companion object {
        fun <V> makePair(first: Char, second: V): CharVPair<V> = CharVPair(first, second)
    }
}
