package net.egork.generated.collections

import net.egork.generated.collections.iterator.CharIterator

interface CharReversableCollection : CharCollection {
    //abstract
    fun reverseIterator(): CharIterator

    //base
    fun last(): Char = reverseIterator().value

    fun reversed(): CharStream = CharStream { reverseIterator() }
}
