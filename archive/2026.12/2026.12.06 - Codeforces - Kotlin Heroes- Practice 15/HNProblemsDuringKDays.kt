package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter

class HNProblemsDuringKDays {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readLong()
        val k = inp.readLong()

        val ans = mutableListOf<Long>()
        var rem = n
        while (ans.size < k.toInt()) {
            val last = ans.lastOrNull() ?: 0L
            var left = last + 1
            var right = if (last == 0L) n else 2 * last
            val len = k - ans.size.toLong()
            while (left < right) {
                val mid = (left + right + 1) / 2
                val sum = (2 * mid + len - 1) * len / 2
                if (sum > rem) {
                    right = mid - 1
                } else {
                    left = mid
                }
            }
            ans.add(left)
            rem -= left
        }
        if (rem == 0L) {
            out.printLine("YES")
            out.printLine(ans.toLongArray())
        } else {
            out.printLine("NO")
        }
    }
}
