package net.egork.generated.collections.function

fun interface CharToDoubleFunction {
    fun value(key: Char): Double

    fun combine(f: DoubleToCharFunction): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: IntToCharFunction): IntToDoubleFunction = IntToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: LongToCharFunction): LongToDoubleFunction = LongToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: CharToCharFunction): CharToDoubleFunction = CharToDoubleFunction { v -> value(f.value(v)) }
}
