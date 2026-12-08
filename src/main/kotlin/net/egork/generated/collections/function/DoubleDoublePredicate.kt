package net.egork.generated.collections.function

fun interface DoubleDoublePredicate {
    fun value(first: Double, second: Double): Boolean

    fun setSecond(second: Double): DoubleFilter = DoubleFilter { v -> value(v, second) }

    fun setFirst(first: Double): DoubleFilter = DoubleFilter { v -> value(first, v) }
}
