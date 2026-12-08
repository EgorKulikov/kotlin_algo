package tasks.c_white_regions

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import net.egork.misc.partialSums

class CWhiteRegions {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val m = inp.readInt()
        val a = inp.readIntArray(m)
        val b = inp.readIntArray(m)
        val q = inp.readInt()

        val x = IntArray(m - 1) {
            if (a[it] == a[it + 1] || b[it] + b[it + 1] > n) {
                0
            } else {
                1
            }
        }
        val y = partialSums(x)

        repeat(q) {
            val l = inp.readInt() - 1
            val r = inp.readInt() - 1
            out.printLine(1L + y[r] - y[l])
        }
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
        val TEST_TYPE = TestType.SINGLE
    }
}
