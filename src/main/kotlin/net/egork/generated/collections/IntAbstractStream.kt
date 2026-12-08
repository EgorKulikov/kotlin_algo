package net.egork.generated.collections

abstract class IntAbstractStream : IntStream {
    //base
    override fun toString(): String {
        val builder = StringBuilder()
        var first = true
        val it = intIterator()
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
        if (other !is IntStream) {
            return false
        }
        val it = intIterator()
        val jt = other.intIterator()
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
        val it = intIterator()
        while (it.isValid) {
            result *= 31
            result += it.value
            it.advance()
        }
        return result
    }
}
