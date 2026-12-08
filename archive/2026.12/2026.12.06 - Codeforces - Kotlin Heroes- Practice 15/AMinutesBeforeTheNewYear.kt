package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter

class AMinutesBeforeTheNewYear {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val h = inp.readInt()
        val m = inp.readInt()

        val ans = (24 - h) * 60 - m
        out.printLine(ans)
    }
}
