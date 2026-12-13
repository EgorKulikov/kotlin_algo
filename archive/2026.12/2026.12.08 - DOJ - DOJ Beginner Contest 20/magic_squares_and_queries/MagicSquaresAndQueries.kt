package tasks.magic_squares_and_queries

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType

class MagicSquaresAndQueries {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val t = inp.readInt()
        val n = inp.readInt()

        when (t) {
            1 -> {
                val x = inp.readInt() - 1
                val row = x / n
                val col = x % n
                if (row % 4 == col % 4 || row % 4 + col % 4 == 3) {
                    out.printLine(row + 1, col + 1)
                } else {
                    out.printLine(n - row, n - col)
                }
            }
            2 -> {
                val row = inp.readInt() - 1
                val col = inp.readInt() - 1
                if (row % 4 == col % 4 || row % 4 + col % 4 == 3) {
                    out.printLine(row * n + col + 1)
                } else {
                    out.printLine(n * n - row * n - col)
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
        val TEST_TYPE = TestType.MULTI_NUMBER
    }
}
