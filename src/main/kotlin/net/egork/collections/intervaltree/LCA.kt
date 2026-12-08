package net.egork.collections.intervaltree

import net.egork.graph.Graph

class LCA(private val graph: Graph, root: Int) {
    private val order: LongArray = LongArray(2 * graph.vertexCount - 1)
    private val position: IntArray = IntArray(graph.vertexCount)
    private val lcaTree: IntervalTree
    private val level: IntArray = IntArray(graph.vertexCount)

    constructor(graph: Graph) : this(graph, 0)

    init {
        val index = IntArray(graph.vertexCount)
        for (i in index.indices) {
            index[i] = graph.firstOutbound(i)
        }
        val last = IntArray(graph.vertexCount)
        val stack = IntArray(graph.vertexCount)
        stack[0] = root
        var size = 1
        var j = 0
        last[root] = -1
        position.fill(-1)
        while (size > 0) {
            val vertex = stack[--size]
            if (position[vertex] == -1) {
                position[vertex] = j
            }
            order[j++] = vertex.toLong()
            if (last[vertex] != -1) {
                level[vertex] = level[last[vertex]] + 1
            }
            while (index[vertex] != -1 && last[vertex] == graph.destination(index[vertex])) {
                index[vertex] = graph.nextOutbound(index[vertex])
            }
            if (index[vertex] != -1) {
                stack[size++] = vertex
                stack[size++] = graph.destination(index[vertex])
                last[graph.destination(index[vertex])] = vertex
                index[vertex] = graph.nextOutbound(index[vertex])
            }
        }
        lcaTree = object : ReadOnlyIntervalTree(order) {
            override fun joinValue(left: Long, right: Long): Long {
                if (left == -1L) {
                    return right
                }
                if (right == -1L) {
                    return left
                }
                if (level[left.toInt()] < level[right.toInt()]) {
                    return left
                }
                return right
            }

            override fun neutralValue(): Long {
                return -1
            }
        }
        lcaTree.init()
    }

    fun getPosition(vertex: Int): Int {
        return position[vertex]
    }

    fun getLCA(first: Int, second: Int): Int {
        return lcaTree.query(minOf(position[first], position[second]), maxOf(position[first], position[second])).toInt()
    }

    fun getLevel(vertex: Int): Int {
        return level[vertex]
    }

    fun getPathLength(first: Int, second: Int): Int {
        return level[first] + level[second] - 2 * level[getLCA(first, second)]
    }

    private fun calculate(vertex: Int, last: Int, currentPosition: Int): Int {
        var current = currentPosition
        if (last != -1) {
            level[vertex] = level[last] + 1
        }
        position[vertex] = current
        order[current++] = vertex.toLong()
        var i = graph.firstOutbound(vertex)
        while (i != -1) {
            val to = graph.destination(i)
            if (to != last) {
                current = calculate(to, vertex, current)
                order[current++] = vertex.toLong()
            }
            i = graph.nextOutbound(i)
        }
        return current
    }
}
