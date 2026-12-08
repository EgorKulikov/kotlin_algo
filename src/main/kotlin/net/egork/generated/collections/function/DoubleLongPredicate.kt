package net.egork.generated.collections.function

fun interface DoubleLongPredicate {
    fun value(first: Double, second: Long): Boolean

    fun setSecond(second: Long): DoubleFilter = DoubleFilter { v -> value(v, second) }

    fun setFirst(first: Double): LongFilter = LongFilter { v -> value(first, v) }
}
