package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import kotlin.math.min

class CArrayStabilization {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val a = inp.readIntArray(n).sorted()

        out.printLine(min(a[n - 1] - a[1], a[n - 2] - a[0]))
    }
}
