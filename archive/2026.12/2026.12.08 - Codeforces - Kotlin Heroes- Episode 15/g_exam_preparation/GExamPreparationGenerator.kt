package tasks.g_exam_preparation

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.chelper.task.Test
import net.egork.chelper.tester.TestGenerator
import java.io.StringWriter
import java.util.Random
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

class GExamPreparationGenerator : TestGenerator {
    private val random = Random(239)

    // called with 0, 1, 2, ... until the solution fails; the failing test is added to the task
    override fun generate(iteration: Int): Test {
        val inputText = StringWriter()
        val test = OutputWriter(inputText)
        input(iteration, test)
        test.flush()
        val input = inputText.toString()

        val outputText = StringWriter()
        val out = OutputWriter(outputText)
        val hasOutput = output(InputReader(input.byteInputStream()), out)
        out.flush()
        return Test(input, if (hasOutput) outputText.toString() else null)
    }

    // writes the input of a test
    private fun input(iteration: Int, out: OutputWriter) {
        out.printLine(1)
        val n = random.nextInt(2, 6)
        val k = random.nextInt(n - 1)
        out.printLine(n, k)
        out.printLine(IntArray(n) { random.nextInt(0, 3) })
    }

    // writes the expected output, e.g. by brute force; return false when it is not known,
    // then only crashes and the checker's verdict count
    private fun output(inp: InputReader, out: OutputWriter): Boolean {
        inp.readInt()
        val n = inp.readInt()
        val k = inp.readInt()
        val a = inp.readIntArray(n)

        var ans = a.count { it == 0 }
        for (i in 0 until n) {
            for (j in i until n) {
                var cand = 0
                for (l in 0 until n) {
                    if (abs(i - l) > k || abs(j - l) > k) {
                        cand += 2 - a[l]
                    } else if (l < i || l > j) {
                        cand += max(1 - a[l], 0)
                    }
                }
                ans = min(ans, cand)
            }
        }
        out.printLine(ans)
        return true
    }
}
