package tasks

import net.egork.chelper.checkers.Checker
import net.egork.chelper.tester.StringInputStream
import net.egork.chelper.tester.Verdict
import net.egork.io.InputReader

class HChecker(parameters: String) : Checker {
    override fun check(input: String, expectedOutput: String?, actualOutput: String): Verdict {
        val inp = InputReader(StringInputStream(input))
        val n = inp.readLong()
        val k = inp.readInt()

        val actual = InputReader(StringInputStream(actualOutput))
        val found = actual.readString() == "YES"
        if (found) {
            val a = actual.readLongArray(k)
            if (a.sum() != n) {
                return Verdict.WA
            }
            if (a[0] <= 0L) {
                return Verdict.WA
            }
            for (i in 1 until k) {
                if (a[i] <= a[i - 1] || a[i] > 2 * a[i - 1]) {
                    return Verdict.WA
                }
            }
        }
        if (expectedOutput != null) {
            val expFound = expectedOutput.startsWith("YES")
            if (expFound != found) {
                return Verdict.WA
            }
        }
        return Verdict.OK
    }
}
