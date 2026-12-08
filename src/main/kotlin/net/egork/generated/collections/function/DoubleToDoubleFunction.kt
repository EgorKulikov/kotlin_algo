package net.egork.generated.collections.function

fun interface DoubleToDoubleFunction {
    fun value(key: Double): Double

    fun combine(f: DoubleToDoubleFunction): DoubleToDoubleFunction = DoubleToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: IntToDoubleFunction): IntToDoubleFunction = IntToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: LongToDoubleFunction): LongToDoubleFunction = LongToDoubleFunction { v -> value(f.value(v)) }

    fun combine(f: CharToDoubleFunction): CharToDoubleFunction = CharToDoubleFunction { v -> value(f.value(v)) }
}
