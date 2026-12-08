package net.egork.string

import net.egork.collections.map.Counter
import net.egork.collections.map.Indexer
import net.egork.graph.Graph
import java.util.Arrays

class SubstringAutomaton(words: Array<String>, first: Char, last: Char) {
    var edges: Array<IntArray>
    var ends: IntArray

    constructor(words: Array<String>) : this(words, 'a', 'z')

    init {
        val indexer = Indexer<Long>()
        val fullWords = Counter<Long>()
        val hashes = Array<StringHash>(words.size) { SimpleStringHash(words[it]) }
        var totalLength = 0
        for (i in words.indices) {
            val s = words[i]
            for (j in 0..s.length) {
                indexer.get(hashes[i].hash(0, j))
            }
            fullWords.add(hashes[i].hash(0))
            totalLength += s.length
        }
        val size = indexer.size
        val edges = Array(size) { IntArray(last - first + 1) }
        val ends = IntArray(size)
        this.edges = edges
        this.ends = ends
        val link = IntArray(size)
        Arrays.fill(link, -1)
        val start = IntArray(size)
        Arrays.fill(start, -1)
        val next = IntArray(totalLength)
        val to = IntArray(totalLength)
        var index = 0
        val graph = Graph(size)
        val length = IntArray(size)
        for (i in words.indices) {
            val s = words[i]
            for (j in 0..s.length) {
                val at: Int = indexer.get(hashes[i].hash(0, j))
                if (j != s.length) {
                    to[index] = i
                    next[index] = start[at]
                    start[at] = index++
                }
                if (link[at] == -1) {
                    length[at] = j
                    for (k in 1..j) {
                        val key = hashes[i].hash(k, j)
                        if (indexer.containsKey(key)) {
                            link[at] = indexer.get(key)
                            graph.addSimpleEdge(link[at], at)
                            break
                        }
                    }
                    for (k in 0..j) {
                        ends[at] += fullWords.get(hashes[i].hash(k, j)).toInt()
                    }
                }
            }
        }
        val queue = IntArray(size)
        var count = 1
        var i = 0
        while (i < count) {
            val current = queue[i]
            var j = start[current]
            while (j != -1) {
                val at = to[j]
                edges[current][words[at][length[current]] - first] =
                    indexer.get(hashes[at].hash(0, length[current] + 1))
                j = next[j]
            }
            j = graph.firstOutbound(current)
            while (j != -1) {
                val at = graph.destination(j)
                queue[count++] = at
                System.arraycopy(edges[current], 0, edges[at], 0, last - first + 1)
                j = graph.nextOutbound(j)
            }
            i++
        }
    }
}
