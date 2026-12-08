package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter

class BDiverseStrings {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val s = inp.readString()

        val a = s.toCharArray().toList().sorted()
        for (i in 1 until a.size) {
            if (a[i] - a[i - 1] != 1) {
                out.printLine("No")
                return
            }
        }
        out.printLine("Yes")
    }
}
