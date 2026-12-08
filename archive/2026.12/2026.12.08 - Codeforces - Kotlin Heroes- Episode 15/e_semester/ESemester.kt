package tasks.e_semester

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType

class ESemester {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val k = inp.readLong()
        val a = inp.readLongArray(n)

        var left = 0
        var right = n
        while (left < right) {
            val mid = (left + right) / 2
            var sum = 0L
            var at = n - 1 - mid
            while (at >= 0) {
                sum += a[at]
                at -= mid + 1
            }
            if (sum <= k) {
                right = mid
            } else {
                left = mid + 1
            }
        }
        out.printLine(left)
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
