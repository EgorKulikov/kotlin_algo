package net.egork.generated.collections

import net.egork.generated.collections.iterator.LongIterator

interface LongReversableCollection : LongCollection {
    //abstract
    fun reverseIterator(): LongIterator

    //base
    fun last(): Long = reverseIterator().value

    fun reversed(): LongStream = LongStream { reverseIterator() }
}
