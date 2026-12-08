package net.egork.generated.collections.function

fun interface CharToLongFunction {
    fun value(key: Char): Long

    fun combine(f: DoubleToCharFunction): DoubleToLongFunction = DoubleToLongFunction { v -> value(f.value(v)) }

    fun combine(f: IntToCharFunction): IntToLongFunction = IntToLongFunction { v -> value(f.value(v)) }

    fun combine(f: LongToCharFunction): LongToLongFunction = LongToLongFunction { v -> value(f.value(v)) }

    fun combine(f: CharToCharFunction): CharToLongFunction = CharToLongFunction { v -> value(f.value(v)) }
}
