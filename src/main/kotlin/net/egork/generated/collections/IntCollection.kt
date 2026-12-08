package net.egork.generated.collections

interface IntCollection : IntStream {
    //abstract
    val size: Int

    //base
    val isEmpty: Boolean
        get() = size == 0

    fun add(value: Int) {
        throw UnsupportedOperationException()
    }

    fun remove(value: Int): Boolean {
        val it = intIterator()
        while (it.isValid) {
            if (value == it.value) {
                it.remove()
                return true
            }
            it.advance()
        }
        return false
    }

    fun toArray(): IntArray {
        val size = this.size
        val array = IntArray(size)
        var i = 0
        val it = intIterator()
        while (it.isValid) {
            array[i++] = it.value
            it.advance()
        }
        return array
    }

    fun addAll(values: IntStream): IntCollection {
        val it = values.intIterator()
        while (it.isValid) {
            add(it.value)
            it.advance()
        }
        return this
    }

    fun removeAll(values: IntStream): IntCollection {
        val it = values.intIterator()
        while (it.isValid) {
            remove(it.value)
            it.advance()
        }
        return this
    }

    fun retainAll(values: IntCollection): IntCollection {
        val it = intIterator()
        while (it.isValid) {
            if (!values.contains(it.value)) {
                it.remove()
            }
            it.advance()
        }
        return this
    }

    override fun compute(): IntCollection = this
}
