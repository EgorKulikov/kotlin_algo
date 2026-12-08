package net.egork.generated.collections.comparator

fun reverse(comparator: DoubleComparator): DoubleComparator = DoubleComparator { first, second -> comparator.compare(second, first) }

fun reverse(comparator: IntComparator): IntComparator = IntComparator { first, second -> comparator.compare(second, first) }

fun reverse(comparator: LongComparator): LongComparator = LongComparator { first, second -> comparator.compare(second, first) }

fun reverse(comparator: CharComparator): CharComparator = CharComparator { first, second -> comparator.compare(second, first) }
