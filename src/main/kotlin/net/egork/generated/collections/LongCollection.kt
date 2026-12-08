package net.egork.generated.collections

interface LongCollection : LongStream {
    //abstract
    val size: Int

    //base
    val isEmpty: Boolean
        get() = size == 0

    fun add(value: Long) {
        throw UnsupportedOperationException()
    }

    fun remove(value: Long): Boolean {
        val it = longIterator()
        while (it.isValid) {
            if (value == it.value) {
                it.remove()
                return true
            }
            it.advance()
        }
        return false
    }

    fun toArray(): LongArray {
        val size = this.size
        val array = LongArray(size)
        var i = 0
        val it = longIterator()
        while (it.isValid) {
            array[i++] = it.value
            it.advance()
        }
        return array
    }

    fun addAll(values: LongStream): LongCollection {
        val it = values.longIterator()
        while (it.isValid) {
            add(it.value)
            it.advance()
        }
        return this
    }

    fun removeAll(values: LongStream): LongCollection {
        val it = values.longIterator()
        while (it.isValid) {
            remove(it.value)
            it.advance()
        }
        return this
    }

    fun retainAll(values: LongCollection): LongCollection {
        val it = longIterator()
        while (it.isValid) {
            if (!values.contains(it.value)) {
                it.remove()
            }
            it.advance()
        }
        return this
    }

    override fun compute(): LongCollection = this
}
