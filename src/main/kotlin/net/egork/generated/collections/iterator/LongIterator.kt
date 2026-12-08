package net.egork.generated.collections.iterator

interface LongIterator {
    val value: Long

    /**
     * Returns true if next call to isValid will return true
     */
    fun advance(): Boolean

    val isValid: Boolean

    fun remove()
}
