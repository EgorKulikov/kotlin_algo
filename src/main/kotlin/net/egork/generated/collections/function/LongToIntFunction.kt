package net.egork.generated.collections.function

fun interface LongToIntFunction {
    fun value(key: Long): Int

    fun combine(f: DoubleToLongFunction): DoubleToIntFunction = DoubleToIntFunction { v -> value(f.value(v)) }

    fun combine(f: IntToLongFunction): IntToIntFunction = IntToIntFunction { v -> value(f.value(v)) }

    fun combine(f: LongToLongFunction): LongToIntFunction = LongToIntFunction { v -> value(f.value(v)) }

    fun combine(f: CharToLongFunction): CharToIntFunction = CharToIntFunction { v -> value(f.value(v)) }
}
