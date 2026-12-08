package net.egork.generated.collections.function

fun interface CharFilter {
    fun accept(value: Char): Boolean

    fun or(f: CharFilter): CharFilter = CharFilter { v -> accept(v) || f.accept(v) }

    fun and(f: CharFilter): CharFilter = CharFilter { v -> accept(v) && f.accept(v) }

    fun xor(f: CharFilter): CharFilter = CharFilter { v -> accept(v) xor f.accept(v) }

    fun not(): CharFilter = CharFilter { v -> !accept(v) }
}
