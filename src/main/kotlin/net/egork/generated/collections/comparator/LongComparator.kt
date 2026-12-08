package net.egork.generated.collections.comparator

fun interface LongComparator {
    fun compare(first: Long, second: Long): Int

    companion object {
        val DEFAULT: LongComparator = LongComparator { first, second ->
            if (first < second) {
                -1
            } else if (first > second) {
                1
            } else {
                0
            }
        }

        val REVERSE: LongComparator = LongComparator { first, second ->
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
