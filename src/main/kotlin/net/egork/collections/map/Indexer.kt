package net.egork.collections.map

class Indexer<K> : EHashMap<K, Int>() {
    private var index = 0

    override fun get(key: K): Int {
        if (!containsKey(key)) {
            put(key, index++)
        }
        return super.get(key)!!
    }
}
