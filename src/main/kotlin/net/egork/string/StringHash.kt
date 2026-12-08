package net.egork.string

interface StringHash {
    fun hash(from: Int, to: Int): Long

    fun hash(from: Int): Long

    val length: Int
}
