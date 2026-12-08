package net.egork.collections.map

class Counter<K> : EHashMap<K, Long> {
    constructor() : super()

    constructor(capacity: Int) : super(capacity)

    fun add(key: K): Long {
        val result = get(key)
        put(key, result + 1)
        return result + 1
    }

    fun add(key: K, delta: Long) {
        put(key, get(key) + delta)
    }

    override fun get(key: K): Long {
        if (containsKey(key)) {
            return super.get(key)!!
        }
        return 0L
    }
}
