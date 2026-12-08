package net.egork.generated.collections.function

fun interface LongToDoubleFunction {
    fun value(key: Long): Double

    fun combine(f: DoubleToLongFunction): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: IntToLongFunction): IntToDoubleFunction = IntToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: LongToLongFunction): LongToDoubleFunction = LongToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: CharToLongFunction): CharToDoubleFunction = CharToDoubleFunction { v -> value(f.value(v)) }
}
