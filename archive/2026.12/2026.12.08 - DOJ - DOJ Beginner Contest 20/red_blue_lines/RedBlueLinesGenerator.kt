package tasks.red_blue_lines

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.chelper.task.Test
import net.egork.chelper.tester.TestGenerator
import java.io.StringWriter
import java.util.Random

class RedBlueLinesGenerator : TestGenerator {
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
        val n = random.nextInt(2, 11)
        val m = random.nextInt(1, 11)
        out.printLine(n, m)
        repeat(n) {
            out.printLine(random.nextInt(-1_000_000, 1_000_001), random.nextInt(-1_000_000, 1_000_001))
        }
        repeat(m) {
            val a = random.nextInt(n)
            val b = (a + random.nextInt(1, n)) % n
            out.printLine(a + 1, b + 1, random.nextInt(2))
        }
    }

    // writes the expected output, e.g. by brute force; return false when it is not known,
    // then only crashes and the checker's verdict count
    private fun output(inp: InputReader, out: OutputWriter): Boolean {
        return false
    }
}
