package net.egork.generated.collections.comparator

fun interface CharComparator {
    fun compare(first: Char, second: Char): Int

    companion object {
        val DEFAULT: CharComparator = CharComparator { first, second ->
            if (first < second) {
                -1
            } else if (first > second) {
                1
            } else {
                0
            }
        }

        val REVERSE: CharComparator = CharComparator { first, second ->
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
