package net.egork.generated.collections.function

fun interface DoubleCharPredicate {
    fun value(first: Double, second: Char): Boolean

    fun setSecond(second: Char): DoubleFilter = DoubleFilter { v -> value(v, second) }

    fun setFirst(first: Double): CharFilter = CharFilter { v -> value(first, v) }
}
