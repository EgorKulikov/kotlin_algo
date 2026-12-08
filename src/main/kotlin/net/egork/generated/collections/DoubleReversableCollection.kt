package net.egork.generated.collections

import net.egork.generated.collections.iterator.DoubleIterator

interface DoubleReversableCollection : DoubleCollection {
    //abstract
    fun reverseIterator(): DoubleIterator

    //base
    fun last(): Double = reverseIterator().value

    fun reversed(): DoubleStream = DoubleStream { reverseIterator() }
}
