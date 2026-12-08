package net.egork.generated.collections.function

fun interface IntToLongFunction {
    fun value(key: Int): Long

    fun combine(f: DoubleToIntFunction): DoubleToLongFunction = DoubleToLongFunction { v -> value(f.value(v)) }

    fun combine(f: IntToIntFunction): IntToLongFunction = IntToLongFunction { v -> value(f.value(v)) }

    fun combine(f: LongToIntFunction): LongToLongFunction = LongToLongFunction { v -> value(f.value(v)) }

    fun combine(f: CharToIntFunction): CharToLongFunction = CharToLongFunction { v -> value(f.value(v)) }
}
