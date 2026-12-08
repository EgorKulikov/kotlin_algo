package net.egork.generated.collections.function

fun interface LongToLongFunction {
    fun value(key: Long): Long

    fun combine(f: DoubleToLongFunction): DoubleToLongFunction = DoubleToLongFunction { v -> value(f.value(v)) }

    fun combine(f: IntToLongFunction): IntToLongFunction = IntToLongFunction { v -> value(f.value(v)) }

    fun combine(f: LongToLongFunction): LongToLongFunction = LongToLongFunction { v -> value(f.value(v)) }

    fun combine(f: CharToLongFunction): CharToLongFunction = CharToLongFunction { v -> value(f.value(v)) }
}
