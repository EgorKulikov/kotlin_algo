package net.egork.generated.collections

abstract class CharAbstractStream : CharStream {
    //base
    override fun toString(): String {
        val builder = StringBuilder()
        var first = true
        val it = charIterator()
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
        if (other !is CharStream) {
            return false
        }
        val it = charIterator()
        val jt = other.charIterator()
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
        val it = charIterator()
        while (it.isValid) {
            result *= 31
            result += it.value.code
            it.advance()
        }
        return result
    }
}
