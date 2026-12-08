package net.egork.generated.collections.function

fun interface DoubleIntPredicate {
    fun value(first: Double, second: Int): Boolean

    fun setSecond(second: Int): DoubleFilter = DoubleFilter { v -> value(v, second) }

    fun setFirst(first: Double): IntFilter = IntFilter { v -> value(first, v) }
}
