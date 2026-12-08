package net.egork.generated.collections.function

fun interface CharToIntFunction {
    fun value(key: Char): Int

    fun combine(f: DoubleToCharFunction): DoubleToIntFunction = DoubleToIntFunction { v -> value(f.value(v)) }

    fun combine(f: IntToCharFunction): IntToIntFunction = IntToIntFunction { v -> value(f.value(v)) }

    fun combine(f: LongToCharFunction): LongToIntFunction = LongToIntFunction { v -> value(f.value(v)) }

    fun combine(f: CharToCharFunction): CharToIntFunction = CharToIntFunction { v -> value(f.value(v)) }
}
