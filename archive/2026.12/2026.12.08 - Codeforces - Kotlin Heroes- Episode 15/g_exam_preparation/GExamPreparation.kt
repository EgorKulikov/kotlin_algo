package tasks.g_exam_preparation

import net.egork.collections.set.MultiSet
import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import net.egork.misc.partialSums
import java.util.SortedSet
import java.util.TreeMap
import java.util.TreeSet
import kotlin.math.min

class GExamPreparation {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val k = inp.readInt()
        val a = inp.readIntArray(n)

        var ans = a.count { it == 0 }
        var at = n
        var add = 0
        var v = 0
        val set = MultiSet(TreeMap<Int, Int>())
        val list = mutableListOf<Int>()
        val tail = IntArray(n) { if (a[it] == 0) 1 else 0 }
        val tailSum = partialSums(tail).map { it.toInt() }
        for (i in (0 until n).reversed()) {
            if (a[i] == 0) {
                while (at > i + k + 1) {
                    at--
                    if (a[at] != 2) {
                        v++
                    }
                }
                add++
                set.add(v - add)
                list.add(v - add)
            }
        }
        if (set.isEmpty) {
            out.printLine(ans)
            return
        }
        v = 0
        for (i in 0 until n) {
            var cand = set.first() + add + v
            if (i + k + 1 < n) {
                cand += tailSum[n] - tailSum[i + k + 1]
            }
            ans = min(ans, cand)
            if (a[i] == 0) {
                set.remove(list.removeLast())
                add--
                if (set.isEmpty) {
                    break
                }
            }
            v += 2 - a[i]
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
