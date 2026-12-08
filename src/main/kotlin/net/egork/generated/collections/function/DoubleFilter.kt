package net.egork.generated.collections.function

fun interface DoubleFilter {
    fun accept(value: Double): Boolean

    fun or(f: DoubleFilter): DoubleFilter = DoubleFilter { v -> accept(v) || f.accept(v) }

    fun and(f: DoubleFilter): DoubleFilter = DoubleFilter { v -> accept(v) && f.accept(v) }

    fun xor(f: DoubleFilter): DoubleFilter = DoubleFilter { v -> accept(v) xor f.accept(v) }

    fun not(): DoubleFilter = DoubleFilter { v -> !accept(v) }
}
