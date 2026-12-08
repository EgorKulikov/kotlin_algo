package tasks.f_beacons

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.Memoization2d
import net.egork.misc.Memoization3d
import net.egork.misc.TestType
import net.egork.misc.decreaseByOne
import kotlin.math.max
import kotlin.math.min

class FBeacons {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val k = inp.readInt()
        val c = inp.readIntArray(n)
        val w = inp.readLongArray(k)

        decreaseByOne(c)
        val min = IntArray(k)
        val max = IntArray(k)
        for (i in (0 until n).reversed()) {
            max[c[i]] = max(max[c[i]], i)
            min[c[i]] = i
        }
        val total = w.sum() - w[c[0]]
        val weight = Memoization2d<Long>(n, n + 1) { f, t ->
            if (f + 1 == t) {
                0
            } else if (f != 0) {
                if (max[c[f]] < t && min[c[f]] == f) {
                    call(f - 1, t) - w[c[f]]
                } else {
                    call(f - 1, t)
                }
            } else if (t != n) {
                if (max[c[t]] == t && c[t] != c[0]) {
                    call(f, t + 1) - w[c[t]]
                } else {
                    call(f, t + 1)
                }
            } else {
                total
            }
        }
        val mem = Memoization3d<Long>(n, n + 1, 2) { f, t, s ->
            if (f + 1 == t) {
                0
            } else {
                val to0 = if (s == 0) { 1 } else { f + n - t + 1 }
                val to1 = if (s == 1) { 1 } else { f + n - t + 1 }
                val w = weight.call(f, t)
                min(call(f + 1, t, 0) + to0.toLong() * w, call(f, t - 1, 1) + to1.toLong() * w)
            }
        }
        out.printLine(mem.call(0, n, 0))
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
