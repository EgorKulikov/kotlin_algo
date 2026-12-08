package net.egork.collections

import net.egork.misc.Direction
import java.util.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NodeSegmentTreeTest {
    /** Range add, range assign, sum and maximum. */
    private class Node(value: Long = 0, var length: Int = 1) : SegmentTreeNode<Node> {
        var sum = value * length
        var max = value
        var assign: Long? = null
        var add = 0L

        override fun update(left: Node, right: Node) {
            sum = left.sum + right.sum
            max = maxOf(left.max, right.max)
            length = left.length + right.length
        }

        override fun accumulate(value: Node) {
            val assigned = value.assign
            if (assigned != null) {
                sum = assigned * length
                max = assigned
                assign = assigned
                add = 0
            }
            sum += value.add * length
            max += value.add
            add += value.add
        }

        override fun resetDelta() {
            assign = null
            add = 0
        }
    }

    private fun add(value: Long) = Node().also { it.add = value }
    private fun assign(value: Long) = Node().also { it.assign = value }

    @Test
    fun addAndSum() {
        val values = longArrayOf(1, 2, 3, 4, 5)
        val tree = NodeSegmentTree(5, ::Node) { Node(values[it]) }
        assertEquals(15, tree.query(0, 5).sum)
        assertEquals(9, tree.query(1, 4).sum)
        tree.update(1, 4, add(10))
        assertEquals(45, tree.query(0, 5).sum)
        assertEquals(39, tree.query(1, 4).sum)
        assertEquals(1, tree.query(0, 1).sum)
        assertEquals(5, tree.query(4, 5).sum)
    }

    @Test
    fun assignOverAssign() {
        val tree = NodeSegmentTree(8, ::Node)
        tree.update(0, 4, assign(5))
        tree.update(2, 6, assign(3))
        assertEquals(22, tree.query(0, 8).sum)
        assertEquals(10, tree.query(0, 2).sum)
        assertEquals(12, tree.query(2, 6).sum)
        assertEquals(0, tree.query(6, 8).sum)
    }

    @Test
    fun everyNodeFromItsSegment() {
        val tree = NodeSegmentTree.full(7, ::Node) { left, right -> Node(if (left + 1 == right) left.toLong() else 0, right - left) }
        assertEquals(21, tree.query(0, 7).sum)
        assertEquals(7, tree.query(0, 7).length)
        assertEquals(6, tree.query(-5, 100).max)
    }

    @Test
    fun emptyTree() {
        val tree = NodeSegmentTree(0, ::Node)
        assertEquals(0, tree.query(0, 0).sum)
        tree.update(0, 0, add(1))
        assertNull(tree.binarySearchIn(0, 0, { true }) { _, at -> at })
    }

    @Test
    fun againstNaive() {
        val random = Random(239)
        for (n in 1..40) {
            val a = LongArray(n) { random.nextInt(21) - 10L }
            val tree = NodeSegmentTree(n, ::Node) { Node(a[it]) }
            repeat(600) {
                var from = random.nextInt(n + 1)
                var to = random.nextInt(n + 1)
                if (from > to) {
                    from = to.also { to = from }
                }
                val at = random.nextInt(n)
                val x = random.nextInt(21) - 10L
                when (random.nextInt(12)) {
                    0 -> {
                        tree.update(from, to, add(x))
                        for (i in from until to) a[i] += x
                    }
                    1 -> {
                        tree.update(from, to, assign(x))
                        for (i in from until to) a[i] = x
                    }
                    2 -> {
                        tree.pointUpdate(at, Node(x))
                        a[at] = x
                    }
                    3 -> assertEquals(a[at], tree.pointQuery(at).sum)
                    4 -> {
                        // a node is not changed from the outside here, only walked through
                        var nodes = 0
                        tree.pointThroughUpdate(at) { nodes++ }
                        assert(nodes >= 1)
                    }
                    5 -> {
                        // every node of the range gets the change itself
                        tree.forEachMut(from, to) { it.accumulate(add(x)) }
                        for (i in from until to) a[i] += x
                    }
                    6 -> {
                        var sum = 0L
                        var length = 0
                        tree.forEach(from, to) {
                            sum += it.sum
                            length += it.length
                        }
                        assertEquals((from until to).sumOf { a[it] }, sum)
                        assertEquals(to - from, length)
                    }
                    7 -> {
                        val expected = (from until to).firstOrNull { a[it] >= x }
                        assertEquals(expected, tree.binarySearchIn(from, to, { it.max >= x }) { node, position ->
                            assertEquals(a[position], node.sum)
                            position
                        })
                        val last = (from until to).lastOrNull { a[it] >= x }
                        assertEquals(last, tree.binarySearchInRtl(from, to, { it.max >= x }) { _, position -> position })
                    }
                    8 -> {
                        // the first one that is at least x becomes x - 1
                        val expected = (from until to).firstOrNull { a[it] >= x }
                        val found = tree.binarySearchInMut(from, to, { it.max >= x }) { node, position ->
                            node.sum = x - 1
                            node.max = x - 1
                            position
                        }
                        assertEquals(expected, found)
                        if (expected != null) a[expected] = x - 1
                        val last = (from until to).lastOrNull { a[it] >= x }
                        val foundLast = tree.binarySearchInMutRtl(from, to, { it.max >= x }) { node, position ->
                            node.sum = x - 1
                            node.max = x - 1
                            position
                        }
                        assertEquals(last, foundLast)
                        if (last != null) a[last] = x - 1
                    }
                    9 -> {
                        // the position of the maximum, the first one
                        val max = a.max()
                        val expected = a.indexOfFirst { it == max }
                        assertEquals(expected, tree.binarySearch({ left, right ->
                            if (left.max >= right.max) Direction.LEFT else Direction.RIGHT
                        }) { _, position -> position })
                        assertEquals(at, tree.binarySearchWithMid({ _, _, mid ->
                            if (at < mid) Direction.LEFT else Direction.RIGHT
                        }) { _, position -> position })
                    }
                    10 -> {
                        // the maximum, the last one, is increased
                        val max = a.max()
                        val expected = a.indexOfLast { it == max }
                        val found = tree.binarySearchMut({ node, left, right ->
                            assertEquals(maxOf(left.max, right.max), node.max)
                            if (right.max >= left.max) Direction.RIGHT else Direction.LEFT
                        }) { node, position ->
                            node.sum += 1
                            node.max += 1
                            position
                        }
                        assertEquals(expected, found)
                        a[expected] += 1
                        tree.binarySearchMutWithMid({ _, _, _, mid ->
                            if (at < mid) Direction.LEFT else Direction.RIGHT
                        }) { node, _ ->
                            node.sum = x
                            node.max = x
                        }
                        a[at] = x
                    }
                    else -> {
                        val result = tree.query(from, to)
                        assertEquals((from until to).sumOf { a[it] }, result.sum)
                        if (from < to) {
                            assertEquals((from until to).maxOf { a[it] }, result.max)
                            assertEquals(to - from, result.length)
                        }
                    }
                }
            }
            for (i in 0 until n) {
                assertEquals(a[i], tree.query(i, i + 1).sum, "position $i of $n")
            }
        }
    }
}
