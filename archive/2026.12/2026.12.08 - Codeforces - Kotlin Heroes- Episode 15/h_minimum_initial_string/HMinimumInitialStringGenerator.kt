package tasks.h_minimum_initial_string

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.chelper.task.Test
import net.egork.chelper.tester.TestGenerator
import java.io.StringWriter
import java.util.Random
import kotlin.math.min

class HMinimumInitialStringGenerator : TestGenerator {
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
        val n = random.nextInt(1, 7)
        val k = random.nextInt(5)
        out.printLine(n, k)
        val s = StringBuilder()
        repeat(n) {
            s.append('a' + random.nextInt(4))
        }
        out.printLine(s)
    }

    // writes the expected output, e.g. by brute force; return false when it is not known,
    // then only crashes and the checker's verdict count
    private fun output(inp: InputReader, out: OutputWriter): Boolean {
        inp.readInt()
        val n = inp.readInt()
        val k = inp.readInt()
        val s = inp.readString()
        var ans = n
        for (i in 0 until n) {
            for (j in i until n) {
                for (x in 0 until (1 shl k)) {
                    var from = i
                    var to = j
                    for (y in 0 until k) {
                        if ((x shr y and 1) == 1) {
                            var at = from
                            for (z in (from..to).reversed()) {
                                if (at > 0 && s[at - 1] == s[z]) {
                                    at--
                                }
                            }
                            from = at
                        } else {
                            var at = to
                            for (z in from..to) {
                                if (at + 1 < n && s[at + 1] == s[z]) {
                                    at++
                                }
                            }
                            to = at
                        }
                    }
                    if (from == 0 && to == n - 1) {
                        ans = min(ans, j - i + 1)
                    }
                }
            }
        }
        out.printLine(ans)
        return true
    }
}
