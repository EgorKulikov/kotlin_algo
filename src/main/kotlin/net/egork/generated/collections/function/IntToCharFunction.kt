package net.egork.generated.collections.function

fun interface IntToCharFunction {
    fun value(key: Int): Char

    fun combine(f: DoubleToIntFunction): DoubleToCharFunction = DoubleToCharFunction { v -> value(f.value(v)) }

    fun combine(f: IntToIntFunction): IntToCharFunction = IntToCharFunction { v -> value(f.value(v)) }

    fun combine(f: LongToIntFunction): LongToCharFunction = LongToCharFunction { v -> value(f.value(v)) }

    fun combine(f: CharToIntFunction): CharToCharFunction = CharToCharFunction { v -> value(f.value(v)) }
}
