package net.egork.generated.collections.function

fun interface DoubleToIntFunction {
    fun value(key: Double): Int

    fun combine(f: DoubleToDoubleFunction): DoubleToIntFunction = DoubleToIntFunction { v -> value(f.value(v)) }

    fun combine(f: IntToDoubleFunction): IntToIntFunction = IntToIntFunction { v -> value(f.value(v)) }

    fun combine(f: LongToDoubleFunction): LongToIntFunction = LongToIntFunction { v -> value(f.value(v)) }

    fun combine(f: CharToDoubleFunction): CharToIntFunction = CharToIntFunction { v -> value(f.value(v)) }
}
