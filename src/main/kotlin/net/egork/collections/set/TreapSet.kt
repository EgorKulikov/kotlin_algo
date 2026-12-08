package net.egork.collections.set

import java.util.NavigableSet
import java.util.Random
import java.util.SortedSet

@Suppress("UNCHECKED_CAST")
open class TreapSet<K> protected constructor(
    private val from: K?,
    private val to: K?,
    private val fromInclusive: Boolean,
    private val toInclusive: Boolean,
    protected val comparator: Comparator<in K>?,
    root: TreapSet<K>.Node?,
    nullNode: TreapSet<K>.Node?
) : NavigableSet<K> {
    protected val nullNode: Node = nullNode ?: NullNode()
    protected var root: Node = root ?: this.nullNode

    constructor() : this(null as Comparator<in K>?)

    constructor(comparator: Comparator<in K>?) : this(null, null, false, false, comparator, null, null)

    constructor(collection: Iterable<K>) : this(collection, null)

    constructor(collection: Iterable<K>, comparator: Comparator<in K>?) : this(comparator) {
        addAll(collection)
    }

    fun addAll(collection: Iterable<K>): Boolean {
        var result = false
        for (element in collection) {
            result = result or add(element)
        }
        return result
    }

    override fun lower(k: K): K? {
        val target = root.lower(k)
        if (target === nullNode) {
            return null
        }
        if (belongs(target.key)) {
            return target.key
        }
        return null
    }

    private fun belongs(key: K?): Boolean {
        val valueFrom = compare(from, key)
        val valueTo = compare(key, to)
        return (valueFrom < 0 || valueFrom == 0 && fromInclusive) && (valueTo < 0 || valueTo == 0 && toInclusive)
    }

    override fun floor(k: K): K? {
        val target = root.floor(k)
        if (target === nullNode) {
            return null
        }
        if (belongs(target.key)) {
            return target.key
        }
        return null
    }

    override fun ceiling(k: K): K? {
        val target = root.ceil(k)
        if (target === nullNode) {
            return null
        }
        if (belongs(target.key)) {
            return target.key
        }
        return null
    }

    override fun higher(k: K): K? {
        val target = root.higher(k)
        if (target === nullNode) {
            return null
        }
        if (belongs(target.key)) {
            return target.key
        }
        return null
    }

    override fun pollFirst(): K? {
        val first = first() ?: throw NoSuchElementException()
        root.erase(first)
        return first
    }

    override fun pollLast(): K? {
        val last = last() ?: throw NoSuchElementException()
        root.erase(last)
        return last
    }

    override val size: Int
        get() {
            if (from == null && to == null) {
                return root.size
            }
            if (from == null) {
                val toNode = if (toInclusive) root.floor(to) else root.lower(to)
                if (toNode === nullNode) {
                    return 0
                }
                return root.indexOf(toNode) + 1
            }
            if (to == null) {
                val fromNode = if (fromInclusive) root.ceil(from) else root.higher(from)
                if (fromNode === nullNode) {
                    return 0
                }
                return root.size - root.indexOf(fromNode)
            }
            val fromNode = if (fromInclusive) root.ceil(from) else root.higher(from)
            if (fromNode === nullNode || !belongs(fromNode.key)) {
                return 0
            }
            val toNode = if (toInclusive) root.floor(to) else root.lower(to)
            return root.indexOf(toNode) - root.indexOf(fromNode) + 1
        }

    override fun isEmpty(): Boolean {
        return size == 0
    }

    override fun contains(element: K): Boolean {
        return belongs(element) && root.search(element) !== nullNode
    }

    override fun iterator(): MutableIterator<K> {
        return object : MutableIterator<K> {
            private var current: K? = first()

            override fun hasNext(): Boolean {
                return current != null
            }

            override fun next(): K {
                val result = current
                current = higher(current as K)
                return result as K
            }

            override fun remove() {
                this@TreapSet.remove(current as K)
            }
        }
    }

    override fun add(element: K): Boolean {
        if (element == null) {
            throw NullPointerException()
        }
        if (contains(element)) {
            return false
        }
        root = root.insert(createNode(element))
        return true
    }

    protected open fun createNode(k: K): Node {
        return Node(k, rnd.nextLong())
    }

    override fun remove(element: K): Boolean {
        if (!contains(element)) {
            return false
        }
        root = root.erase(element)
        return true
    }

    override fun containsAll(elements: Collection<K>): Boolean {
        for (o in elements) {
            if (!contains(o)) {
                return false
            }
        }
        return true
    }

    override fun addAll(elements: Collection<K>): Boolean {
        return addAll(elements as Iterable<K>)
    }

    override fun retainAll(elements: Collection<K>): Boolean {
        val toRemove = ArrayList<K>()
        for (key in this) {
            if (!elements.contains(key)) {
                toRemove.add(key)
            }
        }
        return removeAll(toRemove)
    }

    override fun removeAll(elements: Collection<K>): Boolean {
        var result = false
        for (o in elements) {
            result = result or remove(o)
        }
        return result
    }

    override fun clear() {
        retainAll(emptySet())
    }

    override fun descendingSet(): NavigableSet<K> {
        throw UnsupportedOperationException()
    }

    override fun descendingIterator(): MutableIterator<K> {
        return object : MutableIterator<K> {
            private var current: K? = last()

            override fun hasNext(): Boolean {
                return current != null
            }

            override fun next(): K {
                val result = current
                current = lower(current as K)
                return result as K
            }

            override fun remove() {
                this@TreapSet.remove(current as K)
            }
        }
    }

    private fun subSetImpl(fromElement: K?, fromInclusive: Boolean, toElement: K?, toInclusive: Boolean): TreapSet<K> {
        return TreapSet(fromElement, toElement, fromInclusive, toInclusive, comparator, root, nullNode)
    }

    override fun subSet(fromElement: K, fromInclusive: Boolean, toElement: K, toInclusive: Boolean): NavigableSet<K> {
        return subSetImpl(fromElement, fromInclusive, toElement, toInclusive)
    }

    override fun headSet(toElement: K, inclusive: Boolean): NavigableSet<K> {
        return subSetImpl(null, false, toElement, inclusive)
    }

    override fun tailSet(fromElement: K, inclusive: Boolean): NavigableSet<K> {
        return subSetImpl(fromElement, inclusive, null, false)
    }

    override fun comparator(): Comparator<in K>? {
        return comparator
    }

    override fun subSet(fromElement: K, toElement: K): SortedSet<K> {
        return subSetImpl(fromElement, true, toElement, false)
    }

    override fun headSet(toElement: K): SortedSet<K> {
        return subSetImpl(null, false, toElement, false)
    }

    override fun tailSet(fromElement: K): SortedSet<K> {
        return subSetImpl(fromElement, true, null, false)
    }

    override fun first(): K? {
        if (isEmpty()) {
            return null
        }
        if (from == null) {
            return root.first().key
        }
        if (fromInclusive) {
            return ceiling(from)
        }
        return higher(from)
    }

    override fun last(): K? {
        if (isEmpty()) {
            return null
        }
        if (to == null) {
            return root.last().key
        }
        if (toInclusive) {
            return floor(to)
        }
        return lower(to)
    }

    fun get(index: Int): K {
        var at = index
        if (at >= size || at < 0) {
            throw IndexOutOfBoundsException(at.toString())
        }
        if (from != null) {
            at += subSetImpl(null, false, from, !fromInclusive).size
        }
        return root.get(at) as K
    }

    protected open fun compare(first: K?, second: K?): Int {
        if (first == null || second == null) {
            return -1
        }
        if (comparator != null) {
            return comparator.compare(first, second)
        }
        return (first as Comparable<K>).compareTo(second)
    }

    open inner class Node(val key: K?, val priority: Long) {
        var left: Node = nullNode
        var right: Node = nullNode
        var size = 1

        open fun split(key: K?): Array<Any?> {
            if (compare(key, this.key) < 0) {
                val result = left.split(key)
                left = result[1] as TreapSet<K>.Node
                result[1] = this
                updateSize()
                return result
            }
            val result = right.split(key)
            right = result[0] as TreapSet<K>.Node
            result[0] = this
            updateSize()
            return result
        }

        open fun updateSize() {
            size = left.size + right.size + 1
        }

        open fun insert(node: Node): Node {
            if (node.priority > priority) {
                val result = split(node.key)
                node.left = result[0] as TreapSet<K>.Node
                node.right = result[1] as TreapSet<K>.Node
                node.updateSize()
                return node
            }
            if (compare(node.key, this.key) < 0) {
                left = left.insert(node)
                updateSize()
                return this
            }
            right = right.insert(node)
            updateSize()
            return this
        }

        open fun merge(left: Node, right: Node): Node {
            if (left === nullNode) {
                return right
            }
            if (right === nullNode) {
                return left
            }
            if (left.priority > right.priority) {
                left.right = left.right.merge(left.right, right)
                left.updateSize()
                return left
            }
            right.left = right.left.merge(left, right.left)
            right.updateSize()
            return right
        }

        open fun erase(key: K?): Node {
            val value = compare(key, this.key)
            if (value == 0) {
                return merge(left, right)
            }
            if (value < 0) {
                left = left.erase(key)
                updateSize()
                return this
            }
            right = right.erase(key)
            updateSize()
            return this
        }

        open fun lower(key: K?): Node {
            if (compare(key, this.key) <= 0) {
                return left.lower(key)
            }
            val result = right.lower(key)
            if (result === nullNode) {
                return this
            }
            return result
        }

        open fun floor(key: K?): Node {
            if (compare(key, this.key) < 0) {
                return left.floor(key)
            }
            val result = right.floor(key)
            if (result === nullNode) {
                return this
            }
            return result
        }

        open fun higher(key: K?): Node {
            if (compare(key, this.key) >= 0) {
                return right.higher(key)
            }
            val result = left.higher(key)
            if (result === nullNode) {
                return this
            }
            return result
        }

        open fun ceil(key: K?): Node {
            if (compare(key, this.key) > 0) {
                return right.ceil(key)
            }
            val result = left.ceil(key)
            if (result === nullNode) {
                return this
            }
            return result
        }

        open fun first(): Node {
            if (left === nullNode) {
                return this
            }
            return left.first()
        }

        open fun last(): Node {
            if (right === nullNode) {
                return this
            }
            return right.last()
        }

        open fun search(key: K?): Node {
            val value = compare(key, this.key)
            if (value == 0) {
                return this
            }
            if (value < 0) {
                return left.search(key)
            }
            return right.search(key)
        }

        fun indexOf(node: Node): Int {
            if (this === node) {
                return left.size
            }
            if (compare(node.key, this.key) > 0) {
                return left.size + 1 + right.indexOf(node)
            }
            return left.indexOf(node)
        }

        fun get(index: Int): K? {
            if (index < left.size) {
                return left.get(index)
            } else if (index == left.size) {
                return key
            } else {
                return right.get(index - left.size - 1)
            }
        }
    }

    private inner class NullNode : Node(null, Long.MIN_VALUE) {
        private val splitResult = arrayOfNulls<Any>(2)

        init {
            left = this
            right = this
            size = 0
        }

        override fun split(key: K?): Array<Any?> {
            splitResult[0] = this
            splitResult[1] = this
            return splitResult
        }

        override fun insert(node: Node): Node {
            return node
        }

        override fun erase(key: K?): Node {
            return this
        }

        override fun lower(key: K?): Node {
            return this
        }

        override fun floor(key: K?): Node {
            return this
        }

        override fun higher(key: K?): Node {
            return this
        }

        override fun ceil(key: K?): Node {
            return this
        }

        override fun first(): Node {
            throw NoSuchElementException()
        }

        override fun last(): Node {
            throw NoSuchElementException()
        }

        override fun updateSize() {
        }

        override fun search(key: K?): Node {
            return this
        }
    }

    companion object {
        val rnd = Random(239)
    }
}
