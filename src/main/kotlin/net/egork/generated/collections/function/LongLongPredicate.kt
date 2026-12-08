package net.egork.generated.collections.function

fun interface LongLongPredicate {
    fun value(first: Long, second: Long): Boolean

    fun setSecond(second: Long): LongFilter = LongFilter { v -> value(v, second) }

    fun setFirst(first: Long): LongFilter = LongFilter { v -> value(first, v) }
}
