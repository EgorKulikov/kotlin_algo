package net.egork.generated.collections.function

fun interface CharToCharFunction {
    fun value(key: Char): Char

    fun combine(f: DoubleToCharFunction): DoubleToCharFunction = DoubleToCharFunction { v -> value(f.value(v)) }

    fun combine(f: IntToCharFunction): IntToCharFunction = IntToCharFunction { v -> value(f.value(v)) }

    fun combine(f: LongToCharFunction): LongToCharFunction = LongToCharFunction { v -> value(f.value(v)) }

    fun combine(f: CharToCharFunction): CharToCharFunction = CharToCharFunction { v -> value(f.value(v)) }
}
