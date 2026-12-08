package net.egork.collections.intcollection

import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.iterator.IntIterator
import net.egork.generated.collections.set.IntSet

class IntSplaySet(private val comparator: IntComparator?, capacity: Int) : IntSet {
    protected var value = IntArray(capacity)
    protected var left = IntArray(capacity)
    protected var right = IntArray(capacity)
    protected var parent = IntArray(capacity)
    private var subtreeSize = IntArray(capacity)
    private var nextFree = 0

    protected var root = -1

    constructor() : this(null)

    constructor(comparator: IntComparator?) : this(comparator, 5)

    constructor(capacity: Int) : this(null, capacity)

    protected fun compare(first: Int, second: Int): Int {
        val comparator = this.comparator
        if (comparator == null) {
            return if (first < second) -1 else if (first == second) 0 else 1
        } else {
            return comparator.compare(first, second)
        }
    }

    override fun intIterator(): IntIterator {
        return object : IntIterator {
            private var first = true
            private var exhausted = root == -1

            override val value: Int
                get() {
                    if (first) {
                        if (root == -1) {
                            throw NoSuchElementException()
                        }
                        val leftmost = leftmost(root)
                        splay(leftmost)
                        first = false
                    }
                    return this@IntSplaySet.value[root]
                }

            override fun advance(): Boolean {
                if (root == -1 || exhausted) {
                    throw NoSuchElementException()
                }
                val next = leftmost(right[root])
                if (next == -1) {
                    exhausted = true
                    return false
                }
                splay(next)
                return true
            }

            override val isValid: Boolean
                get() = !exhausted

            override fun remove() {
                throw UnsupportedOperationException()
            }
        }
    }

    private fun splay(node: Int) {
        if (node == -1) {
            return
        }
        while (parent[node] != -1) {
            if (parent[parent[node]] == -1) {
                rotate(node)
            } else if ((left[parent[node]] == node) == (left[parent[parent[node]]] == parent[node])) {
                rotate(parent[node])
                rotate(node)
            } else {
                rotate(node)
                rotate(node)
            }
        }
        this.root = node
    }

    private fun rotate(node: Int) {
        val cParent = parent[node]
        if (node == left[cParent]) {
            setLeft(cParent, right[node])
            if (parent[cParent] != -1) {
                if (cParent == left[parent[cParent]]) {
                    setLeft(parent[cParent], node)
                } else {
                    setRight(parent[cParent], node)
                }
            } else {
                parent[node] = -1
            }
            setRight(node, cParent)
        } else {
            setRight(cParent, left[node])
            if (parent[cParent] != -1) {
                if (cParent == left[parent[cParent]]) {
                    setLeft(parent[cParent], node)
                } else {
                    setRight(parent[cParent], node)
                }
            } else {
                parent[node] = -1
            }
            setLeft(node, cParent)
        }
        update(cParent)
        update(node)
    }

    protected fun update(node: Int) {
        subtreeSize[node] = size(left[node]) + size(right[node]) + 1
    }

    protected fun size(node: Int): Int {
        if (node != -1) {
            return subtreeSize[node]
        }
        return 0
    }

    protected fun leftmost(root: Int): Int {
        var node = root
        if (node == -1) {
            return -1
        }
        while (left[node] != -1) {
            node = left[node]
        }
        return node
    }

    protected fun rightmost(root: Int): Int {
        var node = root
        if (node == -1) {
            return -1
        }
        while (right[node] != -1) {
            node = right[node]
        }
        return node
    }

    override val size: Int
        get() = size(root)

    override fun add(value: Int) {
        if (contains(value)) {
            return
        }
        ensureCapacity(nextFree + 1)
        val roots = split(root, value)
        setLeft(nextFree, roots.left)
        setRight(nextFree, roots.right)
        parent[nextFree] = -1
        this.value[nextFree] = value
        update(nextFree)
        root = nextFree++
    }

    private fun merge(left: Int, right: Int) {
        if (left == -1) {
            root = right
        } else if (right == -1) {
            root = left
        } else {
            splay(rightmost(left))
            setRight(root, right)
            update(root)
        }
    }

    private fun setLeft(node: Int, child: Int) {
        left[node] = child
        if (child != -1) {
            parent[child] = node
        }
    }

    private fun setRight(node: Int, child: Int) {
        right[node] = child
        if (child != -1) {
            parent[child] = node
        }
    }

    protected fun split(root: Int, value: Int): Split {
        if (root == -1) {
            return Split()
        }
        val compare = compare(this.value[root], value)
        if (compare < 0) {
            val result = split(right[root], value)
            setRight(root, result.left)
            result.left = root
            update(root)
            behead(root)
            return result
        } else if (compare > 0) {
            val result = split(left[root], value)
            setLeft(root, result.right)
            result.right = root
            update(root)
            behead(root)
            return result
        } else {
            val result = Split()
            result.left = left[root]
            result.right = right[root]
            behead(left[root])
            behead(right[root])
            return result
        }
    }

    protected fun ensureCapacity(capacity: Int): Int {
        if (parent.size < capacity) {
            val newCapacity = maxOf(2 * parent.size, capacity)
            left = left.copyOf(newCapacity)
            right = right.copyOf(newCapacity)
            parent = parent.copyOf(newCapacity)
            subtreeSize = subtreeSize.copyOf(newCapacity)
            value = value.copyOf(newCapacity)
            return newCapacity
        }
        return parent.size
    }

    override fun remove(value: Int): Boolean {
        if (contains(value)) {
            behead(left[root])
            behead(right[root])
            merge(left[root], right[root])
            return true
        }
        return false
    }

    override fun contains(value: Int): Boolean {
        var node = root
        var lastNode = -1
        while (node != -1) {
            lastNode = node
            val compare = compare(value, this.value[node])
            if (compare == 0) {
                splay(node)
                return true
            }
            if (compare < 0) {
                node = left[node]
            } else {
                node = right[node]
            }
        }
        if (lastNode != -1) {
            splay(lastNode)
        }
        return false
    }

    protected fun behead(node: Int) {
        if (node != -1) {
            parent[node] = -1
        }
    }

    fun indexOf(value: Int): Int {
        if (!contains(value)) {
            return -1
        }
        return size(left[root])
    }

    fun subSetSize(fromValue: Int, includeFrom: Boolean, toValue: Int, includeTo: Boolean): Int {
        return headSetSize(toValue, includeTo) - headSetSize(fromValue, !includeFrom)
    }

    fun headSetSize(value: Int, include: Boolean): Int {
        if (contains(value)) {
            return size(left[root]) + (if (include) 1 else 0)
        }
        var result = 0
        var node = root
        while (node != -1) {
            if (compare(value, this.value[node]) > 0) {
                result += 1 + size(left[node])
                node = right[node]
            } else {
                node = left[node]
            }
        }
        return result
    }

    fun tailSetSize(value: Int, include: Boolean): Int {
        return size - headSetSize(value, !include)
    }

    protected class Split {
        var left = -1
        var right = -1
    }
}
