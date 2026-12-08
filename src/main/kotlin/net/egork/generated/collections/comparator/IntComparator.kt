package net.egork.generated.collections.comparator

fun interface IntComparator {
    fun compare(first: Int, second: Int): Int

    companion object {
        val DEFAULT: IntComparator = IntComparator { first, second ->
            if (first < second) {
                -1
            } else if (first > second) {
                1
            } else {
                0
            }
        }

        val REVERSE: IntComparator = IntComparator { first, second ->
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
