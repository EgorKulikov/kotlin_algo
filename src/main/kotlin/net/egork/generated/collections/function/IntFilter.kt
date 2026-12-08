package net.egork.generated.collections.function

fun interface IntFilter {
    fun accept(value: Int): Boolean

    fun or(f: IntFilter): IntFilter = IntFilter { v -> accept(v) || f.accept(v) }

    fun and(f: IntFilter): IntFilter = IntFilter { v -> accept(v) && f.accept(v) }

    fun xor(f: IntFilter): IntFilter = IntFilter { v -> accept(v) xor f.accept(v) }

    fun not(): IntFilter = IntFilter { v -> !accept(v) }
}
