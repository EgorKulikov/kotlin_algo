package tasks.b_subscription_extensions

import net.egork.collections.map.CPPMap
import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import kotlin.math.max

class BSubscriptionExtensions {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val q = inp.readInt()

        val end = CPPMap<String, Long> { 0L }
        repeat(q) {
            val t = inp.readLong()
            val command = inp.readString()
            val name = inp.readString()
            when (command) {
                "CHECK" -> {
                    if (end[name] > t) {
                        out.printLine("YES")
                    } else {
                        out.printLine("NO")
                    }
                }
                "BUY" -> {
                    end[name] = max(t, end[name]) + inp.readLong()
                }
            }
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
