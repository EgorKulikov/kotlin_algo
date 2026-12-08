package net.egork.generated.collections.function

fun interface LongCharPredicate {
    fun value(first: Long, second: Char): Boolean

    fun setSecond(second: Char): LongFilter = LongFilter { v -> value(v, second) }

    fun setFirst(first: Long): CharFilter = CharFilter { v -> value(first, v) }
}
