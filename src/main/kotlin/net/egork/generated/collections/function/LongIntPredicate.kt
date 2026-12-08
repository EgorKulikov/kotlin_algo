package net.egork.generated.collections.function

fun interface LongIntPredicate {
    fun value(first: Long, second: Int): Boolean

    fun setSecond(second: Int): LongFilter = LongFilter { v -> value(v, second) }

    fun setFirst(first: Long): IntFilter = IntFilter { v -> value(first, v) }
}
