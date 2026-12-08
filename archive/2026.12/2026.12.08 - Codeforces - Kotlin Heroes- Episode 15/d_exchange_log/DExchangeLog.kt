package tasks.d_exchange_log

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import net.egork.misc.decreaseByOne

class DExchangeLog {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val q = inp.readInt()
        val a = IntArray(q)
        val b = IntArray(q)
        inp.readIntArrays(a, b)

        decreaseByOne(a, b)
        val p = IntArray(n) { it }
        for (i in 0 until q) {
            val x = a[i]
            val y = b[i]
            val t = p[x]
            p[x] = p[y]
            p[y] = t
        }
        val bad = mutableListOf<Int>()
        for (i in 0 until n) {
            if (p[i] != i) bad.add(i)
        }
        if (bad.size == 2) {
            for (i in 0 until n) {
                p[i] = i
            }
            var ans = 0
            for (i in 0 until q) {
                val x = a[i]
                val y = b[i]
                if (p[x] == bad[0] && p[y] == bad[1] || p[x] == bad[1] && p[y] == bad[0]) ans++
                val t = p[x]
                p[x] = p[y]
                p[y] = t
            }
            out.printLine(ans)
        } else {
            out.printLine(0)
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
