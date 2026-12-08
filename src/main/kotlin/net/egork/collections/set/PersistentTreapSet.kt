package net.egork.collections.set

@Suppress("UNCHECKED_CAST")
class PersistentTreapSet<K> : TreapSet<K>, PersistentSet<K> {
    private val states: MutableMap<Any?, TreapSet<K>.Node> = HashMap()

    constructor() : super()

    constructor(comparator: Comparator<in K>?) : super(comparator)

    constructor(collection: Iterable<K>) : super(collection)

    constructor(collection: Iterable<K>, comparator: Comparator<in K>?) : super(collection, comparator)

    constructor(root: TreapSet<K>.Node?, comparator: Comparator<in K>?, nullNode: TreapSet<K>.Node?) :
        super(null, null, false, false, comparator, root, nullNode)

    override fun markState(marker: Any?) {
        states[marker] = root
    }

    override fun getState(marker: Any?): PersistentTreapSet<K> {
        return PersistentTreapSet(states[marker], comparator, nullNode)
    }

    override fun createNode(k: K): TreapSet<K>.Node {
        return PersistentNode(k, rnd.nextLong())
    }

    protected inner class PersistentNode(key: K?, priority: Long) : TreapSet<K>.Node(key, priority) {
        fun clone(): TreapSet<K>.Node {
            val clone = PersistentNode(key, priority)
            clone.left = left
            clone.right = right
            clone.size = size
            return clone
        }

        override fun split(key: K?): Array<Any?> {
            val clone = clone()
            if (compare(key, this.key) < 0) {
                val result = left.split(key)
                clone.left = result[1] as TreapSet<K>.Node
                result[1] = clone
                clone.updateSize()
                return result
            }
            val result = right.split(key)
            clone.right = result[0] as TreapSet<K>.Node
            result[0] = clone
            clone.updateSize()
            return result
        }

        override fun insert(node: TreapSet<K>.Node): TreapSet<K>.Node {
            if (node.priority > priority) {
                val result = split(node.key)
                node.left = result[0] as TreapSet<K>.Node
                node.right = result[1] as TreapSet<K>.Node
                node.updateSize()
                return node
            }
            val clone = clone()
            if (compare(node.key, this.key) < 0) {
                clone.left = left.insert(node)
                clone.updateSize()
                return clone
            }
            clone.right = right.insert(node)
            clone.updateSize()
            return clone
        }

        override fun merge(left: TreapSet<K>.Node, right: TreapSet<K>.Node): TreapSet<K>.Node {
            if (left === nullNode) {
                return right
            }
            if (right === nullNode) {
                return left
            }
            if (left.priority > right.priority) {
                val leftClone = (left as PersistentNode).clone()
                leftClone.right = leftClone.right.merge(leftClone.right, right)
                leftClone.updateSize()
                return leftClone
            }
            val rightClone = (right as PersistentNode).clone()
            rightClone.left = rightClone.left.merge(left, rightClone.left)
            rightClone.updateSize()
            return rightClone
        }

        override fun erase(key: K?): TreapSet<K>.Node {
            val value = compare(key, this.key)
            if (value == 0) {
                return merge(left, right)
            }
            val clone = clone()
            if (value < 0) {
                clone.left = left.erase(key)
                clone.updateSize()
                return clone
            }
            clone.right = right.erase(key)
            clone.updateSize()
            return clone
        }
    }
}
