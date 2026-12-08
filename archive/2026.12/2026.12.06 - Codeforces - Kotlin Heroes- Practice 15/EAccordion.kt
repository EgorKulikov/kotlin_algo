package tasks

import net.egork.io.InputReader
import net.egork.io.OutputWriter

class EAccordion {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val s = inp.readString()

        var seenOpen = false
        var prefix = s.length
        for (i in s.indices) {
            if (!seenOpen) {
                if (s[i] == '[') {
                    seenOpen = true
                }
            } else if (s[i] == ':') {
                prefix = i
                break
            }
        }
        seenOpen = false
        var suffix = 0
        for (i in s.indices.reversed()) {
            if (!seenOpen) {
                if (s[i] == ']') {
                    seenOpen = true
                }
            } else if (s[i] == ':') {
                suffix = i
                break
            }
        }
        var add = 0
        for (i in prefix until suffix) {
            if (s[i] == '|') {
                add++
            }
        }
        if (prefix < suffix) {
            out.printLine(add + 4)
        } else {
            out.printLine(-1)
        }
    }
}
