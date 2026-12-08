package net.egork.generated.collections.function

fun interface IntCharPredicate {
    fun value(first: Int, second: Char): Boolean

    fun setSecond(second: Char): IntFilter = IntFilter { v -> value(v, second) }

    fun setFirst(first: Int): CharFilter = CharFilter { v -> value(first, v) }
}
