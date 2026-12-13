package tasks.rock_paper_scissors

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import net.egork.misc.TestType
import kotlin.math.max

class RockPaperScissors {
    fun solve(testNumber: Int, inp: InputReader, out: OutputWriter) {
        val n = inp.readInt()
        val k = inp.readInt()
        val rock = mutableListOf<Long>()
        val paper = mutableListOf<Long>()
        val scissors = mutableListOf<Long>()
        repeat(n) {
            val t = inp.readCharacter()
            val q = inp.readLong()
            when (t) {
                'R' -> rock.add(q)
                'P' -> paper.add(q)
                'S' -> scissors.add(q)
            }
        }
        rock.sort()
        rock.reverse()
        paper.sort()
        paper.reverse()
        scissors.sort()
        scissors.reverse()
        var ans = 0L
        for ((r, p) in listOf( rock to scissors, scissors to paper, paper to rock )) {
            if (r.isNotEmpty()) {
                val cand = r[0] + p.take(k).sum()
                ans = max(ans, cand)
            }
        }
        if (k >= 2 && rock.isNotEmpty() && paper.isNotEmpty() && scissors.isNotEmpty()) {
            var all = rock.toMutableList()
            all.addAll(paper)
            all.addAll(scissors)
            all.sort()
            all.reverse()
            all = all.take(k + 1).toMutableList()
            var add = 0L
            for (a in listOf(rock, paper, scissors)) {
                val cur = a[0]
                if (all.contains(cur)) {
                    all.remove(cur)
                } else {
                    all.removeLast()
                }
                add += cur
            }
            ans = max(ans, add + all.sum())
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
        val TEST_TYPE = TestType.SINGLE
    }
}
