package net.egork.graph

import net.egork.collections.ComparablePair
import net.egork.collections.intcollection.Heap
import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.list.IntArrayList
import net.egork.generated.collections.list.IntList
import net.egork.numbers.longCompare
import java.util.Arrays

fun dijkstraAlgorithm(graph: Graph, source: Int): ComparablePair<LongArray, IntArray> {
    val vertexCount = graph.vertexCount
    val distance = LongArray(vertexCount)
    val last = IntArray(vertexCount)
    Arrays.fill(distance, Long.MAX_VALUE)
    Arrays.fill(last, -1)
    distance[source] = 0
    if (graph.isSparse) {
        val heap = Heap(vertexCount, IntComparator { first, second ->
            longCompare(distance[first], distance[second])
        }, vertexCount)
        heap.add(source)
        while (!heap.isEmpty) {
            val current = heap.poll()
            var id = graph.firstOutbound(current)
            while (id != -1) {
                val next = graph.destination(id)
                val total = graph.weight(id) + distance[current]
                if (distance[next] > total) {
                    distance[next] = total
                    if (heap.getIndex(next) == -1) {
                        heap.add(next)
                    } else {
                        heap.shiftUp(heap.getIndex(next))
                    }
                    last[next] = id
                }
                id = graph.nextOutbound(id)
            }
        }
    } else {
        val visited = BooleanArray(vertexCount)
        for (i in 0 until vertexCount) {
            var index = -1
            var length = Long.MAX_VALUE
            for (j in 0 until vertexCount) {
                if (!visited[j] && distance[j] < length) {
                    length = distance[j]
                    index = j
                }
            }
            if (index == -1) {
                break
            }
            visited[index] = true
            var id = graph.firstOutbound(index)
            while (id != -1) {
                val next = graph.destination(id)
                if (!visited[next]) {
                    val total = graph.weight(id) + length
                    if (distance[next] > total) {
                        distance[next] = total
                        last[next] = id
                    }
                }
                id = graph.nextOutbound(id)
            }
        }
    }
    return ComparablePair.makePair(distance, last)
}

fun dijkstraAlgorithm(graph: Graph, source: Int, destination: Int): ComparablePair<Long, IntList>? {
    if (source == destination) {
        return ComparablePair.makePair(0L, IntArrayList())
    }
    val result = dijkstraAlgorithm(graph, source)
    if (result.second[destination] == -1) {
        return null
    }
    val path: IntList = IntArrayList()
    var id = destination
    while (id != source) {
        path.add(result.second[id])
        id = graph.source(result.second[id])
    }
    path.inPlaceReverse()
    return ComparablePair.makePair(result.first[destination], path)
}
