package net.egork.generated.collections.function

fun interface DoubleToCharFunction {
    fun value(key: Double): Char

    fun combine(f: DoubleToDoubleFunction): DoubleToCharFunction = DoubleToCharFunction { v -> value(f.value(v)) }

    fun combine(f: IntToDoubleFunction): IntToCharFunction = IntToCharFunction { v -> value(f.value(v)) }

    fun combine(f: LongToDoubleFunction): LongToCharFunction = LongToCharFunction { v -> value(f.value(v)) }

    fun combine(f: CharToDoubleFunction): CharToCharFunction = CharToCharFunction { v -> value(f.value(v)) }
}
