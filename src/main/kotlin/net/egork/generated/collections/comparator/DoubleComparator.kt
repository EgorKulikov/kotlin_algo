package net.egork.generated.collections.comparator

fun interface DoubleComparator {
    fun compare(first: Double, second: Double): Int

    companion object {
        val DEFAULT: DoubleComparator = DoubleComparator { first, second ->
            if (first < second) {
                -1
            } else if (first > second) {
                1
            } else {
                0
            }
        }

        val REVERSE: DoubleComparator = DoubleComparator { first, second ->
            if (first > second) {
                -1
            } else if (first < second) {
                1
            } else {
                0
            }
        }
    }
}
