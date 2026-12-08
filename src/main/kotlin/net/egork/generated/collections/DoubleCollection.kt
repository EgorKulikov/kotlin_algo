package net.egork.generated.collections

interface DoubleCollection : DoubleStream {
    //abstract
    val size: Int

    //base
    val isEmpty: Boolean
        get() = size == 0

    fun add(value: Double) {
        throw UnsupportedOperationException()
    }

    fun remove(value: Double): Boolean {
        val it = doubleIterator()
        while (it.isValid) {
            if (value == it.value) {
                it.remove()
                return true
            }
            it.advance()
        }
        return false
    }

    fun toArray(): DoubleArray {
        val size = this.size
        val array = DoubleArray(size)
        var i = 0
        val it = doubleIterator()
        while (it.isValid) {
            array[i++] = it.value
            it.advance()
        }
        return array
    }

    fun addAll(values: DoubleStream): DoubleCollection {
        val it = values.doubleIterator()
        while (it.isValid) {
            add(it.value)
            it.advance()
        }
        return this
    }

    fun removeAll(values: DoubleStream): DoubleCollection {
        val it = values.doubleIterator()
        while (it.isValid) {
            remove(it.value)
            it.advance()
        }
        return this
    }

    fun retainAll(values: DoubleCollection): DoubleCollection {
        val it = doubleIterator()
        while (it.isValid) {
            if (!values.contains(it.value)) {
                it.remove()
            }
            it.advance()
        }
        return this
    }

    override fun compute(): DoubleCollection = this
}
