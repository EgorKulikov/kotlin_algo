package tasks.i_devices_on_a_circle

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.Memoization3d
import net.egork.misc.TestType
import java.math.BigInteger

class IDevicesOnACircle {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val p = inp.readIntArray(n)

        data class Result(val mult: BigInteger, val v00: BigInteger, val v01: BigInteger, val v10: BigInteger, val v11: BigInteger)

        fun go(from: Int, to: Int): Result {
            if (from == to) {
                return Result(
                    p[from].toBigInteger(),
                    BigInteger.ONE,
                    BigInteger.ZERO,
                    BigInteger.ZERO,
                    (p[from] - 1).toBigInteger()
                )
            } else {
                val mid = (from + to) / 2
                val left = go(from, mid)
                val right = go(mid + 1, to)
                return Result(
                    left.mult * right.mult,
                    left.v00 * right.v10 + left.v01 * right.v00 + left.v01 * right.v10,
                    left.v00 * right.v11 + left.v01 * right.v01 + left.v01 * right.v11,
                    left.v10 * right.v10 + left.v11 * right.v00 + left.v11 * right.v10,
                    left.v10 * right.v11 + left.v11 * right.v01 + left.v11 * right.v11
                )
            }
        }

        val ans = go(0, n - 1)
        out.printLine(ans.mult - ans.v01 - ans.v10 - ans.v11)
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
