package net.egork.collections

import java.util.Random

abstract class AbstractTreapNode<T : AbstractTreapNode<T>>(val key: Int) {
    protected val priority: Long = RANDOM.nextLong()
    private var size = 0
    protected var left: T? = null
    protected var right: T? = null

    protected open fun update() {
        size = 1 + size(left) + size(right)
    }

    companion object {
        private val RANDOM = Random(239)

        fun size(node: AbstractTreapNode<*>?): Int {
            return node?.size ?: 0
        }

        fun <T : AbstractTreapNode<T>> merge(left: T?, right: T?): T? {
            if (left == null) {
                return right
            }
            if (right == null) {
                return left
            }
            if (left.priority < right.priority) {
                right.left = merge(left, right.left)
                right.update()
                return right
            } else {
                left.right = merge(left.right, right)
                left.update()
                return left
            }
        }

        fun <T : AbstractTreapNode<T>> split(node: T?, key: Int): ComparablePair<T?, T?> {
            val result = arrayOfNulls<Any>(2)
            split(node, key, result)
            @Suppress("UNCHECKED_CAST")
            return ComparablePair.makePair(result[0] as T?, result[1] as T?)
        }

        @Suppress("UNCHECKED_CAST")
        private fun <T : AbstractTreapNode<T>> split(node: T?, key: Int, result: Array<Any?>) {
            if (node == null) {
                return
            }
            if (node.key >= key) {
                split(node.left, key, result)
                node.left = result[1] as T?
                result[1] = node
            } else {
                split(node.right, key, result)
                node.right = result[0] as T?
                result[0] = node
            }
        }
    }
}
