package net.egork.generated.collections

interface CharCollection : CharStream {
    //abstract
    val size: Int

    //base
    val isEmpty: Boolean
        get() = size == 0

    fun add(value: Char) {
        throw UnsupportedOperationException()
    }

    fun remove(value: Char): Boolean {
        val it = charIterator()
        while (it.isValid) {
            if (value == it.value) {
                it.remove()
                return true
            }
            it.advance()
        }
        return false
    }

    fun toArray(): CharArray {
        val size = this.size
        val array = CharArray(size)
        var i = 0
        val it = charIterator()
        while (it.isValid) {
            array[i++] = it.value
            it.advance()
        }
        return array
    }

    fun addAll(values: CharStream): CharCollection {
        val it = values.charIterator()
        while (it.isValid) {
            add(it.value)
            it.advance()
        }
        return this
    }

    fun removeAll(values: CharStream): CharCollection {
        val it = values.charIterator()
        while (it.isValid) {
            remove(it.value)
            it.advance()
        }
        return this
    }

    fun retainAll(values: CharCollection): CharCollection {
        val it = charIterator()
        while (it.isValid) {
            if (!values.contains(it.value)) {
                it.remove()
            }
            it.advance()
        }
        return this
    }

    override fun compute(): CharCollection = this
}
