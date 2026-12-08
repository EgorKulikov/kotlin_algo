package net.egork.generated.collections.function

fun interface IntLongToIntFunction {
    fun value(first: Int, second: Long): Int

    fun setSecond(second: Long): IntToIntFunction = IntToIntFunction { v -> value(v, second) }

    fun setFirst(first: Int): LongToIntFunction = LongToIntFunction { v -> value(first, v) }
}
