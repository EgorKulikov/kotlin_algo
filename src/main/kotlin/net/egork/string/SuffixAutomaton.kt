package net.egork.string

import net.egork.generated.collections.list.IntList
import net.egork.generated.collections.pair.IntIntPair
import java.util.Arrays
import java.util.HashMap

class SuffixAutomaton(s: IntList, private val useMap: Boolean) {
    val length: IntArray
    val link: IntArray
    val first: IntArray
    val next: IntArray
    val to: IntArray
    val label: IntArray
    var size: Int
    var last: Int
    var edgeSize: Int
    var edges: MutableMap<IntIntPair, Int> = HashMap()

    constructor(s: CharSequence) : this(s, false)

    constructor(s: CharSequence, useMap: Boolean) : this(charSequenceAsIntList(s), useMap)

    constructor(s: IntList) : this(s, false)

    init {
        val count = s.size
        length = IntArray(2 * count + 1)
        link = IntArray(2 * count + 1)
        first = IntArray(2 * count + 1)
        next = IntArray(4 * count)
        label = IntArray(4 * count)
        to = IntArray(4 * count)
        Arrays.fill(first, -1)
        link[0] = -1
        size = 1
        edgeSize = 0
        last = 0
        for (i in 0 until s.size) {
            val c = s.get(i)
            val current = size++
            length[current] = length[last] + 1
            var previous = last
            while (true) {
                if (previous == -1) {
                    link[current] = 0
                    break
                }
                val index = findEdge(previous, c)
                if (index != -1) {
                    val curLink = to[index]
                    if (length[previous] + 1 == length[curLink]) {
                        link[current] = curLink
                    } else {
                        val clone = size++
                        length[clone] = length[previous] + 1
                        link[clone] = link[curLink]
                        var linkEdge = first[curLink]
                        while (linkEdge != -1) {
                            next[edgeSize] = first[clone]
                            first[clone] = edgeSize
                            label[edgeSize] = label[linkEdge]
                            if (useMap) {
                                edges[IntIntPair(clone, label[linkEdge])] = edgeSize
                            }
                            to[edgeSize++] = to[linkEdge]
                            linkEdge = next[linkEdge]
                        }
                        while (previous != -1) {
                            val edge = findEdge(previous, c)
                            if (edge == -1 || to[edge] != curLink) {
                                break
                            }
                            to[edge] = clone
                            previous = link[previous]
                        }
                        link[curLink] = clone
                        link[current] = clone
                    }
                    break
                }
                next[edgeSize] = first[previous]
                first[previous] = edgeSize
                label[edgeSize] = c
                if (useMap) {
                    edges[IntIntPair(previous, c)] = edgeSize
                }
                to[edgeSize++] = current
                previous = link[previous]
            }
            last = current
        }
    }

    fun findEdge(vertex: Int, label: Int): Int {
        if (useMap) {
            return edges[IntIntPair(vertex, label)] ?: -1
        }
        var edge = first[vertex]
        while (edge != -1) {
            if (this.label[edge] == label) {
                return edge
            }
            edge = next[edge]
        }
        return -1
    }

    companion object {
        private fun charSequenceAsIntList(s: CharSequence): IntList {
            return object : IntList {
                override fun get(index: Int): Int {
                    return s[index].code
                }

                override fun set(index: Int, value: Int) {
                    throw UnsupportedOperationException()
                }

                override fun addAt(index: Int, value: Int) {
                    throw UnsupportedOperationException()
                }

                override fun removeAt(index: Int) {
                    throw UnsupportedOperationException()
                }

                override val size: Int get() = s.length
            }
        }
    }
}
