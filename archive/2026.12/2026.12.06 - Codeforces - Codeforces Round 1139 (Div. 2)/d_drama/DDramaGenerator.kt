package tasks.d_drama

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.chelper.task.Test
import net.egork.chelper.tester.TestGenerator
import net.egork.misc.nextPermutation
import net.egork.misc.sort
import java.io.StringWriter
import java.util.Random
import kotlin.math.max

class DDramaGenerator : TestGenerator {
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
        val n = random.nextInt(2, 6)
        out.printLine(1)
        out.printLine(n)
        out.printLine(IntArray(n) { random.nextInt(0, 15) })
    }

    // writes the expected output, e.g. by brute force; return false when it is not known,
    // then only crashes and the checker's verdict count
    private fun output(inp: InputReader, out: OutputWriter): Boolean {
        inp.readInt()
        val n = inp.readInt()
        val a = inp.readIntArray(n)
        sort(a)
        var ans = 0
        while (true) {
            var cur = 0
            for (i in 1 until n) {
                var left = 0
                for (j in 0 until i) {
                    left = left or a[j]
                }
                var right = 0
                for (j in i until n) {
                    right = right or a[j]
                }
                if (left > right) {
                    cur++
                }
            }
            ans = max(ans, cur)
            if (!nextPermutation(a)) {
                break
            }
        }
        out.printLine(ans)
        return true
    }
}
