package net.egork.generated.collections.function

fun interface IntDoublePredicate {
    fun value(first: Int, second: Double): Boolean

    fun setSecond(second: Double): IntFilter = IntFilter { v -> value(v, second) }

    fun setFirst(first: Int): DoubleFilter = DoubleFilter { v -> value(first, v) }
}
