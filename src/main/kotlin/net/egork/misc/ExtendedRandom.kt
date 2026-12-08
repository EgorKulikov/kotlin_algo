package net.egork.misc

import java.util.Random

class ExtendedRandom(seed: Long) : Random(seed) {
    override fun nextInt(from: Int, to: Int): Int = nextInt(to - from) + from

    fun nextIntArray(size: Int, from: Int, to: Int): IntArray {
        val result = IntArray(size)
        for (i in 0 until size) {
            result[i] = nextInt(from, to)
        }
        return result
    }

    fun nextCharArray(size: Int, vararg letters: Char): CharArray {
        val result = CharArray(size)
        for (i in 0 until size) {
            result[i] = letters[nextInt(letters.size)]
        }
        return result
    }
}
