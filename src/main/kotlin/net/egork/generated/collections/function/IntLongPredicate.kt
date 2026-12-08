package net.egork.generated.collections.function

fun interface IntLongPredicate {
    fun value(first: Int, second: Long): Boolean

    fun setSecond(second: Long): IntFilter = IntFilter { v -> value(v, second) }

    fun setFirst(first: Int): LongFilter = LongFilter { v -> value(first, v) }
}
