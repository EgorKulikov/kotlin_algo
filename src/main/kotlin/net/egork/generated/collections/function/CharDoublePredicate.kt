package net.egork.generated.collections.function

fun interface CharDoublePredicate {
    fun value(first: Char, second: Double): Boolean

    fun setSecond(second: Double): CharFilter = CharFilter { v -> value(v, second) }

    fun setFirst(first: Char): DoubleFilter = DoubleFilter { v -> value(first, v) }
}
