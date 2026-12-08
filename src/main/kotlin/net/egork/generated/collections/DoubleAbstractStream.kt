package net.egork.generated.collections

abstract class DoubleAbstractStream : DoubleStream {
    //base
    override fun toString(): String {
        val builder = StringBuilder()
        var first = true
        val it = doubleIterator()
        while (it.isValid) {
            if (first) {
                first = false
            } else {
                builder.append(' ')
            }
            builder.append(it.value)
            it.advance()
        }
        return builder.toString()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is DoubleStream) {
            return false
        }
        val it = doubleIterator()
        val jt = other.doubleIterator()
        while (it.isValid && jt.isValid) {
            if (it.value != jt.value) {
                return false
            }
            it.advance()
            jt.advance()
        }
        return !it.isValid && !jt.isValid
    }

    override fun hashCode(): Int {
        var result = 0
        val it = doubleIterator()
        while (it.isValid) {
            result *= 31
            result = (result + it.value).toInt()
            it.advance()
        }
        return result
    }
}
