package tasks.c_double_split_experiment

import net.egork.collections.map.CPPMap
import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import net.egork.misc.partialSums

class CDoubleSplitExperiment {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val a = inp.readIntArray(n)

        val p = partialSums(a)
        val qty = CPPMap<Long, Long>({ 0L })
        for (i in 1 until n) {
            qty[p[n] - p[i]]++
//            qty[p[n] - p[i]] = qty[p[n] - p[i]] + 1
        }
        var ans = 0L
        for (i in 1 until n) {
            val left = p[i]
            val right = p[n] - p[i]
            qty[right]--
            if (left != -1L && right % (left + 1) == 0L) {
                ans += qty[right / (left + 1)]
            } else if (left == -1L && right == 0L) {
                ans += (n - i - 1).toLong()
            }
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
