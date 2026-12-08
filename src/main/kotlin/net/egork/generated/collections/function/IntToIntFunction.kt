package net.egork.generated.collections.function

fun interface IntToIntFunction {
    fun value(key: Int): Int

    fun combine(f: DoubleToIntFunction): DoubleToIntFunction = DoubleToIntFunction { v -> value(f.value(v)) }

    fun combine(f: IntToIntFunction): IntToIntFunction = IntToIntFunction { v -> value(f.value(v)) }

    fun combine(f: LongToIntFunction): LongToIntFunction = LongToIntFunction { v -> value(f.value(v)) }

    fun combine(f: CharToIntFunction): CharToIntFunction = CharToIntFunction { v -> value(f.value(v)) }
}
