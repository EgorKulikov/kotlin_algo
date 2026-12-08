package tasks.b_koshary_ii

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType

class BKosharyII {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val x = inp.readInt()
        val k = inp.readInt()

        val min = k + k / 2
        val max = 3 * k - k / 2
        if (x >= min && x <= max) {
            out.printLine("YES")
        } else {
            out.printLine("NO")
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
        val TEST_TYPE = TestType.MULTI_NUMBER
    }
}
