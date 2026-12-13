package tasks.red_blue_lines

import net.egork.graph.BidirectionalGraph
import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import net.egork.misc.decreaseByOne
import kotlin.math.max
import kotlin.math.min

class RedBlueLines {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val m = inp.readInt()
        val x = LongArray(n)
        val y = LongArray(n)
        inp.readLongArrays(x, y)
        val a = IntArray(m)
        val b = IntArray(m)
        val c = IntArray(m)
        inp.readIntArrays(a, b, c)

        decreaseByOne(a, b)
        val graph = BidirectionalGraph.createGraph(n, a, b)
        val col = IntArray(n)
        var ans = 0L
        for (i in 0 until n) {
            if (col[i] != 0) {
                continue
            }
            val same = mutableListOf<Int>()
            val diff = mutableListOf<Int>()
            fun dfs(vert: Int, cc: Int): Boolean {
                if (col[vert] != 0) {
                    if (col[vert] != cc) {
                        return false
                    }
                    return true
                }
                col[vert] = cc
                if (cc == 1) {
                    same.add(vert)
                } else {
                    diff.add(vert)
                }
                for (e in graph.outbound(vert)) {
                    if (c[e.id / 2] == 1) {
                        if (!dfs(e.destination, -cc)) return false
                    } else {
                        if (!dfs(e.destination, cc)) return false
                    }
                }
                return true
            }
            if (!dfs(i, 1)) {
                out.printLine(-1)
                return
            }
            var c1 = 0L
            var c2 = 0L
            for (v in same) {
                c1 += max(0L, 1L - y[v])
                c2 += max(0L, y[v] + 1L)
            }
            for (v in diff) {
                c1 += max(0L, y[v] + 1L)
                c2 += max(0L, 1L - y[v])
            }
            ans += min(c1, c2)
        }
        out.printLine(ans)
    }

    @Suppress("UNUSED_PARAMETER")
    fun solve2(testNumber: Int, inp: InputReader, out: OutputWriter) {
    }

    fun run(inp: InputReader, out: OutputWriter) {
        when (TEST_TYPE) {
            TestType.SINGLE -> solve(1, inp, out)
            TestType.MULTI_NUMBER -> for (i in 1..inp.readInt()) solve(i, inp, out)
            TestType.MULTI_EOF -> {
                var i = 1
                while (!inp.isExhausted()) solve(i++, inp, out)
            }
            TestType.RUN_TWICE_SINGLE, TestType.RUN_TWICE_MULTI_NUMBER -> {
                val first = inp.readString() == "first"
                val count = if (TEST_TYPE == TestType.RUN_TWICE_SINGLE) 1 else inp.readInt()
                for (i in 1..count) if (first) solve(i, inp, out) else solve2(i, inp, out)
            }
        }
    }

    companion object {
        val TEST_TYPE = TestType.MULTI_NUMBER
    }
}
