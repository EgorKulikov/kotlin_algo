package net.egork.generated.collections.function

fun interface CharLongPredicate {
    fun value(first: Char, second: Long): Boolean

    fun setSecond(second: Long): CharFilter = CharFilter { v -> value(v, second) }

    fun setFirst(first: Char): LongFilter = LongFilter { v -> value(first, v) }
}
