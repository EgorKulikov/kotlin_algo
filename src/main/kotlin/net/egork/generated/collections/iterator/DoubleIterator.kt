package net.egork.generated.collections.iterator

interface DoubleIterator {
    val value: Double

    /**
     * Returns true if next call to isValid will return true
     */
    fun advance(): Boolean

    val isValid: Boolean

    fun remove()
}
