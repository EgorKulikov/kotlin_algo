package net.egork.generated.collections.function

fun interface IntLongToCharFunction {
    fun value(first: Int, second: Long): Char

    fun setSecond(second: Long): IntToCharFunction = IntToCharFunction { v -> value(v, second) }

    fun setFirst(first: Int): LongToCharFunction = LongToCharFunction { v -> value(first, v) }
}
