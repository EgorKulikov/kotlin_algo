package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import kotlin.math.min

class DBerlandPoker {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val m = inp.readInt()
        val k = inp.readInt()

        val we = min(m, n / k)
        val rem = m - we
        val max = (rem + k - 2) / (k - 1)
        out.printLine(we - max)
    }
}
