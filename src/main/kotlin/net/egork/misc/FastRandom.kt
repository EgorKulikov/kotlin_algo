package net.egork.misc

/**
 * Fast non-cryptographic generator (splitmix64), several times faster than `java.util.Random`. Not thread safe.
 * The no-argument constructor seeds from the clock, which protects randomized algorithms against anti-tests.
 */
class FastRandom(seed: Long) {
    private var state = seed

    constructor() : this(System.nanoTime() xor 0x5DEECE66DL)

    /** Uniform 64 random bits. */
    fun nextLong(): Long {
        state += -0x61c8864680b583ebL
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        return z xor (z ushr 31)
    }

    /** Uniform 32 random bits. */
    fun nextInt(): Int = (nextLong() ushr 32).toInt()

    /** Uniform value in `[0, bound)`, `bound > 0` (bias below 2^-32). */
    fun nextInt(bound: Int): Int = (((nextLong() ushr 32) * bound) ushr 32).toInt()

    /** Uniform value in `[from, to)`, `from < to`, `to - from` fits in Int. */
    fun nextInt(from: Int, to: Int): Int = from + nextInt(to - from)

    /** Uniform value in `[0, bound)`, `bound > 0` (bias below `bound / 2^63`). */
    fun nextLong(bound: Long): Long = (nextLong() ushr 1) % bound

    /** Uniform value in `[from, to)`, `from < to`, `to - from` fits in Long. */
    fun nextLong(from: Long, to: Long): Long = from + nextLong(to - from)

    /** Uniform value in `[0, 1)`. */
    fun nextDouble(): Double = (nextLong() ushr 11) * (1.0 / (1L shl 53))

    fun nextBoolean(): Boolean = nextLong() < 0

    /** Uniformly random permutation of the array in place (Fisher–Yates), O(n). */
    fun shuffle(array: IntArray) {
        for (i in array.size - 1 downTo 1) {
            val j = nextInt(i + 1)
            val temp = array[i]
            array[i] = array[j]
            array[j] = temp
        }
    }

    /** See [shuffle] for IntArray. */
    fun shuffle(array: LongArray) {
        for (i in array.size - 1 downTo 1) {
            val j = nextInt(i + 1)
            val temp = array[i]
            array[i] = array[j]
            array[j] = temp
        }
    }

    /** See [shuffle] for IntArray. */
    fun <T> shuffle(array: Array<T>) {
        for (i in array.size - 1 downTo 1) {
            val j = nextInt(i + 1)
            val temp = array[i]
            array[i] = array[j]
            array[j] = temp
        }
    }
}
