package net.egork.generated.collections.function

fun interface LongDoublePredicate {
    fun value(first: Long, second: Double): Boolean

    fun setSecond(second: Double): LongFilter = LongFilter { v -> value(v, second) }

    fun setFirst(first: Long): DoubleFilter = DoubleFilter { v -> value(first, v) }
}
