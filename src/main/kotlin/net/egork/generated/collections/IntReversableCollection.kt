package net.egork.generated.collections

import net.egork.generated.collections.iterator.IntIterator

interface IntReversableCollection : IntCollection {
    //abstract
    fun reverseIterator(): IntIterator

    //base
    fun last(): Int = reverseIterator().value

    fun reversed(): IntStream = IntStream { reverseIterator() }
}
