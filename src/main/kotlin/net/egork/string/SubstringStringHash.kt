package net.egork.string

class SubstringStringHash(private val base: StringHash, private val from: Int, private val to: Int) :
    AbstractStringHash() {
    constructor(base: StringHash, from: Int) : this(base, from, base.length)

    override fun hash(from: Int, to: Int): Long {
        if (to + this.from > this.to) {
            throw IndexOutOfBoundsException()
        }
        return base.hash(from + this.from, to + this.from)
    }

    override val length: Int get() = to - from
}
