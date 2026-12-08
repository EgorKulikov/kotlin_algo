package tasks.d_drama

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import kotlin.math.max
import kotlin.math.min

class DDrama {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val a = inp.readIntArray(n)

        val m = IntArray(128, { 128 })
        m[0] = 0
        var or = 0
        for (i in a) {
            or = or or i
            if (m[i] != 1) {
                for (j in 0 until 128) {
                    val cand = m[j] + 1
                    if (cand < m[j or i])
                        m[j or i] = cand
                }
            }
        }
        for (i in 0 until 128) {
            for (j in 0 until 128) {
                if ((i or j) == j) {
                    m[i] = min(m[i], m[j])
                }
            }
        }
        var ans = 0
        for (i in 0 until 7) {
            var orPresent = 0
            var qty = 0
            for (j in a) {
                if ((j shr i and 1) == 1) {
                    orPresent = orPresent or j
                    qty++
                }
            }
            if (qty == 0) continue
            qty += m[(or - orPresent) shr (i + 1) shl (i + 1)]
            ans = max(ans, n - qty)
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
