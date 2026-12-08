package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import kotlin.math.max
import kotlin.math.min

class FPolycarpsNewJob {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val q = inp.readInt()

        var min = 0
        var max = 0
        repeat(q) {
            val t = inp.readCharacter()
            when (t) {
                '+' -> {
                    val x = inp.readInt()
                    val y = inp.readInt()
                    val a = min(x, y)
                    val b = max(x, y)
                    min = max(min, a)
                    max = max(max, b)
                }
                '?' -> {
                    val h = inp.readInt()
                    val w = inp.readInt()
                    val a = min(h, w)
                    val b = max(h, w)
                    if (a >= min && b >= max) {
                        out.printLine("YES")
                    } else {
                        out.printLine("NO")
                    }
                }
            }
        }
    }
}
