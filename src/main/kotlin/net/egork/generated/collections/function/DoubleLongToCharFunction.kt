package net.egork.generated.collections.function

fun interface DoubleLongToCharFunction {
    fun value(first: Double, second: Long): Char

    fun setSecond(second: Long): DoubleToCharFunction = DoubleToCharFunction { v -> value(v, second) }

    fun setFirst(first: Double): LongToCharFunction = LongToCharFunction { v -> value(first, v) }
}
