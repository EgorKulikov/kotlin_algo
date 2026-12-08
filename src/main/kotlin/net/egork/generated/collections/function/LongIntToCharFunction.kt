package net.egork.generated.collections.function

fun interface LongIntToCharFunction {
    fun value(first: Long, second: Int): Char

    fun setSecond(second: Int): LongToCharFunction = LongToCharFunction { v -> value(v, second) }

    fun setFirst(first: Long): IntToCharFunction = IntToCharFunction { v -> value(first, v) }
}
