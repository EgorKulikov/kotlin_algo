package net.egork.collections

class ComparablePair<U, V> private constructor(val first: U, val second: V) : Comparable<ComparablePair<U, V>> {
    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other == null || javaClass != other.javaClass) {
            return false
        }
        val pair = other as ComparablePair<*, *>
        return first == pair.first && second == pair.second
    }

    override fun hashCode(): Int {
        var result = first?.hashCode() ?: 0
        result = 31 * result + (second?.hashCode() ?: 0)
        return result
    }

    fun swap(): ComparablePair<V, U> {
        return makePair(second, first)
    }

    override fun toString(): String {
        return "($first,$second)"
    }

    @Suppress("UNCHECKED_CAST")
    override fun compareTo(other: ComparablePair<U, V>): Int {
        val value = (first as Comparable<U>).compareTo(other.first)
        if (value != 0) {
            return value
        }
        return (second as Comparable<V>).compareTo(other.second)
    }

    companion object {
        fun <U, V> makePair(first: U, second: V): ComparablePair<U, V> {
            return ComparablePair(first, second)
        }
    }
}
