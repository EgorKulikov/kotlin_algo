package net.egork.generated.collections.function

fun interface CharIntPredicate {
    fun value(first: Char, second: Int): Boolean

    fun setSecond(second: Int): CharFilter = CharFilter { v -> value(v, second) }

    fun setFirst(first: Char): IntFilter = IntFilter { v -> value(first, v) }
}
