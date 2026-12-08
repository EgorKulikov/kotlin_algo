package net.egork.collections

abstract class ReadOnlyIterator<T> : MutableIterator<T> {
    final override fun remove() {
        throw UnsupportedOperationException()
    }
}
