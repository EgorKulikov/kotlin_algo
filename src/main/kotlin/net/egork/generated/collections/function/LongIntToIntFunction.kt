package net.egork.generated.collections.function

fun interface LongIntToIntFunction {
    fun value(first: Long, second: Int): Int

    fun setSecond(second: Int): LongToIntFunction = LongToIntFunction { v -> value(v, second) }

    fun setFirst(first: Long): IntToIntFunction = IntToIntFunction { v -> value(first, v) }
}
