package net.egork.generated.collections.function

fun interface IntToDoubleFunction {
    fun value(key: Int): Double

    fun combine(f: DoubleToIntFunction): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: IntToIntFunction): IntToDoubleFunction = IntToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: LongToIntFunction): LongToDoubleFunction = LongToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: CharToIntFunction): CharToDoubleFunction = CharToDoubleFunction { v -> value(f.value(v)) }
}
