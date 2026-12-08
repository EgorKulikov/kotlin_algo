package tasks.i_devices_on_a_circle

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.chelper.task.Test
import net.egork.chelper.tester.TestCase
import net.egork.numbers.generatePrimes
import java.io.StringWriter
import java.util.Random

class IDevicesOnACircleTestCase {
    private val random = Random(239)

    // how many tests to create; all of them are run every time the task is run
    private val testCount = 1

    @TestCase
    fun createTests(): Collection<Test> {
        return (0 until testCount).map { create(it) }
    }

    private fun create(index: Int): Test {
        val inputText = StringWriter()
        val test = OutputWriter(inputText)
        input(index, test)
        test.flush()
        val input = inputText.toString()

        val outputText = StringWriter()
        val out = OutputWriter(outputText)
        val hasOutput = output(InputReader(input.byteInputStream()), out)
        out.flush()
        return Test(input, if (hasOutput) outputText.toString() else null)
    }

    // writes the input of test number index
    private fun input(index: Int, out: OutputWriter) {
        out.printLine(1)
        val p = generatePrimes(2_000_000).take(80_000)
        out.printLine(p.size)
        out.printLine(p.toIntArray())
    }

    // writes the expected output, e.g. by brute force; return false when it is not known,
    // then only crashes and the checker's verdict count
    private fun output(inp: InputReader, out: OutputWriter): Boolean {
        return false
    }
}
