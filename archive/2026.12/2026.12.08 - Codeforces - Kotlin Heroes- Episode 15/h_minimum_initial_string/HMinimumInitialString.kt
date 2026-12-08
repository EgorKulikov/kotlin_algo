package tasks.h_minimum_initial_string

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import kotlin.math.min

class HMinimumInitialString {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val k = inp.readInt()
        val s = inp.readString()

        val shiftRight = Array(13) { Array(n) { IntArray(n) { n } } }
        for (i in (0 until n).reversed()) {
            for (j in i + 1 until n) {
                if (s[i] == s[j]) {
                    shiftRight[0][i][j] = i + 1
                } else {
                    shiftRight[0][i][j] = shiftRight[0][i + 1][j]
                }
            }
        }
        for (i in 1 until 13) {
            for (j in 0 until n) {
                for (k in j + 1..n - (1 shl i)) {
                    val moved = shiftRight[i - 1][j][k]
                    if (moved == n) {
                        shiftRight[i][j][k] = n
                    } else {
                        shiftRight[i][j][k] = shiftRight[i - 1][moved][k + (1 shl (i - 1))]
                    }
                }
            }
        }
        val shiftLeft = Array(13) { Array(n) { IntArray(n) { -1 } } }
        for (i in 0 until n) {
            for (j in 0 until i) {
                if (s[i] == s[j]) {
                    shiftLeft[0][i][j] = i - 1
                } else {
                    shiftLeft[0][i][j] = shiftLeft[0][i - 1][j]
                }
            }
        }
        for (i in 1 until 13) {
            for (j in 0 until n) {
                for (k in (1 shl i) - 1 until j) {
                    val moved = shiftLeft[i - 1][j][k]
                    if (moved == -1) {
                        shiftLeft[i][j][k] = -1
                    } else {
                        shiftLeft[i][j][k] = shiftLeft[i - 1][moved][k - (1 shl (i - 1))]
                    }
                }
            }
        }
        var ans = n
        for (i in 0 until n) {
            var left = i
            var right = n
            while (left < right) {
                val mid = (left + right) / 2
                var good = false
                for (mask in 0 until (1 shl k)) {
                    var from = i
                    var to = mid
                    for (x in 0 until k) {
                        if (mask shr x and 1 == 0) {
                            var add = 0
                            var pos = from
                            for (y in (0 until 13).reversed()) {
                                if (to + add + 1 == n) {
                                    break
                                }
                                if (shiftRight[y][pos][to + add + 1] <= to + 1) {
                                    pos = shiftRight[y][pos][to + add + 1]
                                    add += 1 shl y
                                }
                            }
                            to += add
                        } else {
                            var add = 0
                            var pos = to
                            for (y in (0 until 13).reversed()) {
                                if (from == add) {
                                    break
                                }
                                if (shiftLeft[y][pos][from - add - 1] >= from - 1) {
                                    pos = shiftLeft[y][pos][from - add - 1]
                                    add += 1 shl y
                                }
                            }
                            from -= add
                        }
                    }
                    if (from == 0 && to == n - 1) {
                        good = true
                        break
                    }
                }
                if (good) {
                    right = mid
                } else {
                    left = mid + 1
                }
            }
            if (left < n) {
                ans = min(ans, left - i + 1)
            }
        }
        out.printLine(ans)
    }

    @Suppress("UNUSED_PARAMETER")
    fun solve2(testNumber: Int, inp: InputReader, out: OutputWriter) {
    }

    fun run(inp: InputReader, out: OutputWriter) {
        when (TEST_TYPE) {
            TestType.SINGLE -> solve(1, inp, out)
            TestType.MULTI_NUMBER -> for (i in 1..inp.readInt()) solve(i, inp, out)
            TestType.MULTI_EOF -> {
                var i = 1
                while (!inp.isExhausted()) solve(i++, inp, out)
            }
            TestType.RUN_TWICE_SINGLE, TestType.RUN_TWICE_MULTI_NUMBER -> {
                val first = inp.readString() == "first"
                val count = if (TEST_TYPE == TestType.RUN_TWICE_SINGLE) 1 else inp.readInt()
                for (i in 1..count) if (first) solve(i, inp, out) else solve2(i, inp, out)
            }
        }
    }

    companion object {
        val TEST_TYPE = TestType.MULTI_NUMBER
    }
}
