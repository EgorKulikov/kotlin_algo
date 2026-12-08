package net.egork.generated.collections.function

fun interface LongToCharFunction {
    fun value(key: Long): Char

    fun combine(f: DoubleToLongFunction): DoubleToCharFunction = DoubleToCharFunction { v -> value(f.value(v)) }

    fun combine(f: IntToLongFunction): IntToCharFunction = IntToCharFunction { v -> value(f.value(v)) }

    fun combine(f: LongToLongFunction): LongToCharFunction = LongToCharFunction { v -> value(f.value(v)) }

    fun combine(f: CharToLongFunction): CharToCharFunction = CharToCharFunction { v -> value(f.value(v)) }
}
