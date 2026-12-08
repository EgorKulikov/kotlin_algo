package tasks

import net.egork.collections.DSU
import net.egork.generated.collections.list.IntArrayList
import net.egork.generated.collections.list.IntList
import net.egork.graph.BidirectionalGraph
import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.decreaseByOne

class GCoverIt {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val m = inp.readInt()
        val u = IntArray(m)
        val v = IntArray(m)
        inp.readIntArrays(u, v)
        decreaseByOne(u, v)

        val dsu = DSU(n)
        val graph = BidirectionalGraph(n)
        for ((u, v) in u.zip(v)) {
            if (dsu.union(u, v)) {
                graph.addSimpleEdge(u, v)
            }
        }
        val odd = IntArrayList()
        val even = IntArrayList()
        fun dfs(vert: Int, prev: Int, isOdd: Boolean) {
            if (isOdd) {
                odd.add(vert + 1)
            } else {
                even.add(vert + 1)
            }
            for (e in graph.outbound(vert)) {
                val next = e.destination
                if (next == prev) {
                    continue
                }
                dfs(next, vert, !isOdd)
            }
        }
        dfs(0, 0, false)
        val ans = if (odd.size < even.size) odd else even
        out.printLine(ans.size)
        out.printLine(ans.toList().toIntArray())
    }
}
