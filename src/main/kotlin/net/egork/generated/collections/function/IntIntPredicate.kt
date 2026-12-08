package net.egork.generated.collections.function

fun interface IntIntPredicate {
    fun value(first: Int, second: Int): Boolean

    fun setSecond(second: Int): IntFilter = IntFilter { v -> value(v, second) }

    fun setFirst(first: Int): IntFilter = IntFilter { v -> value(first, v) }
}
