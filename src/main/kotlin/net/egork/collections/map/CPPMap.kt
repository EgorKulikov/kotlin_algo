package net.egork.collections.map

class CPPMap<K, V>(private val defaultValueFactory: () -> V) : EHashMap<K, V>() {
    @Suppress("UNCHECKED_CAST")
    override fun get(key: K): V {
        if (containsKey(key)) {
            return super.get(key) as V
        }
        val value = defaultValueFactory()
        try {
            super.put(key, value)
            return value
        } catch (e: ClassCastException) {
            return value
        }
    }
}
