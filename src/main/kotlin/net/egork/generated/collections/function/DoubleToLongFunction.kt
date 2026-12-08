package net.egork.generated.collections.function

fun interface DoubleToLongFunction {
    fun value(key: Double): Long

    fun combine(f: DoubleToDoubleFunction): DoubleToLongFunction = DoubleToLongFunction { v -> value(f.value(v)) }

    fun combine(f: IntToDoubleFunction): IntToLongFunction = IntToLongFunction { v -> value(f.value(v)) }

    fun combine(f: LongToDoubleFunction): LongToLongFunction = LongToLongFunction { v -> value(f.value(v)) }

    fun combine(f: CharToDoubleFunction): CharToLongFunction = CharToLongFunction { v -> value(f.value(v)) }
}
