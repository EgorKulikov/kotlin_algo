package net.egork.generated.collections.iterator

interface IntIterator {
    val value: Int

    /**
     * Returns true if next call to isValid will return true
     */
    fun advance(): Boolean

    val isValid: Boolean

    fun remove()
}
