package net.egork.string

import net.egork.numbers.nextPrime
import net.egork.numbers.reverse
import java.util.Random

abstract class AbstractStringHash : StringHash {
    override fun hash(from: Int): Long {
        return hash(from, length)
    }

    companion object {
        val MULTIPLIER: Long
        val FIRST_REVERSE_MULTIPLIER: Long
        val SECOND_REVERSE_MULTIPLIER: Long
        val FIRST_MOD: Long
        val SECOND_MOD: Long

        init {
            val random = Random(System.currentTimeMillis())
            FIRST_MOD = nextPrime((1e9 + random.nextInt(1e9.toInt())).toLong())
            SECOND_MOD = nextPrime((1e9 + random.nextInt(1e9.toInt())).toLong())
            MULTIPLIER = (random.nextInt(1e9.toInt() - 257) + 257).toLong()
            FIRST_REVERSE_MULTIPLIER = reverse(MULTIPLIER, FIRST_MOD)
            SECOND_REVERSE_MULTIPLIER = reverse(MULTIPLIER, SECOND_MOD)
        }
    }
}
