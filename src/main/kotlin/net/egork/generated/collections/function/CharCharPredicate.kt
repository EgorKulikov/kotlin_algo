package net.egork.generated.collections.function

fun interface CharCharPredicate {
    fun value(first: Char, second: Char): Boolean

    fun setSecond(second: Char): CharFilter = CharFilter { v -> value(v, second) }

    fun setFirst(first: Char): CharFilter = CharFilter { v -> value(first, v) }
}
