package net.egork.generated.collections.function

fun interface LongFilter {
    fun accept(value: Long): Boolean

    fun or(f: LongFilter): LongFilter = LongFilter { v -> accept(v) || f.accept(v) }

    fun and(f: LongFilter): LongFilter = LongFilter { v -> accept(v) && f.accept(v) }

    fun xor(f: LongFilter): LongFilter = LongFilter { v -> accept(v) xor f.accept(v) }

    fun not(): LongFilter = LongFilter { v -> !accept(v) }
}
