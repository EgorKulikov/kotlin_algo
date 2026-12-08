package net.egork.collections.set

import java.util.NavigableSet

interface PersistentSet<K> : NavigableSet<K> {
    fun markState(marker: Any?)

    fun getState(marker: Any?): PersistentSet<K>
}
