package net.egork.graph

import net.egork.collections.iss.IndependentSetSystem
import net.egork.collections.iss.RecursiveIndependentSetSystem
import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.set.IntHashSet
import net.egork.generated.collections.set.IntSet
import net.egork.misc.sort
import net.egork.numbers.longCompare

fun minimalTree(graph: BidirectionalGraph): IntSet? {
    val result: IntSet = IntHashSet(graph.vertexCount - 1)
    val edgeOrder = IntArray(graph.edgeCount shr 1)
    for (i in edgeOrder.indices) {
        edgeOrder[i] = i shl 1
    }
    sort(edgeOrder, IntComparator { first, second -> longCompare(graph.weight(first), graph.weight(second)) })
    val setSystem: IndependentSetSystem = RecursiveIndependentSetSystem(graph.vertexCount)
    for (i in edgeOrder) {
        if (setSystem.join(graph.source(i), graph.destination(i))) {
            result.add(i)
        }
    }
    return if (setSystem.setCount == 1) {
        result
    } else {
        null
    }
}
