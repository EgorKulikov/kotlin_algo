package net.egork.collections.iss

import net.egork.collections.iss.IndependentSetSystem.Listener
import net.egork.generated.collections.function.IntTask
import net.egork.generated.collections.list.IntArrayList
import net.egork.generated.collections.list.IntList

class ListIndependentSetSystem(size: Int) : IndependentSetSystem {
    private val lists = arrayOfNulls<IntList>(size)
    private val parent = IntArray(size)
    override var setCount = size
        private set
    private var listener: Listener? = null

    init {
        for (i in 0 until size) {
            parent[i] = i
        }
    }

    override fun join(first: Int, second: Int): Boolean {
        var a = parent[first]
        var b = parent[second]
        if (a == b) {
            return false
        }
        val firstList = lists[a]
        val secondList = lists[b]
        val firstSize = if (firstList == null) 1 else firstList.size + 1
        val secondSize = if (secondList == null) 1 else secondList.size + 1
        if (firstSize < secondSize) {
            val temp = a
            a = b
            b = temp
        }
        var target = lists[a]
        if (target == null) {
            target = IntArrayList()
            lists[a] = target
        }
        target.add(b)
        parent[b] = a
        val source = lists[b]
        if (source != null) {
            target.addAll(source)
            val finalFirst = a
            val parent = this.parent
            source.forEach(IntTask { i -> parent[i] = finalFirst })
        }
        lists[b] = null
        listener?.joined(b, a)
        setCount--
        return true
    }

    override fun get(index: Int): Int {
        return parent[index]
    }

    override fun setListener(listener: Listener?) {
        this.listener = listener
    }

    fun getChildren(vertex: Int): IntList {
        if (parent[vertex] != vertex) {
            throw IllegalArgumentException()
        }
        return lists[vertex] ?: IntList.EMPTY
    }

    fun getSize(vertex: Int): Int {
        val list = lists[parent[vertex]] ?: return 1
        return list.size + 1
    }
}
