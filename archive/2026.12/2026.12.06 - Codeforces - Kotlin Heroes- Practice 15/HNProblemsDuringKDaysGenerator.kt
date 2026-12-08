package tasks

import net.egork.chelper.task.Test
import net.egork.chelper.tester.TestGenerator
import net.egork.misc.Memoization3
import java.util.Random
import kotlin.math.max

class HNProblemsDuringKDaysGenerator : TestGenerator {
    private val random = Random(239)

    val mem = Memoization3<Int, Int, Int, Boolean> { sum, last, k ->
        if (sum < 0) {
            return@Memoization3 false
        }
        if (k == 0) {
            if (sum == 0) {
                return@Memoization3 true
            } else {
                return@Memoization3 false
            }
        } else {
            val to = if (last == 0) sum else 2 * last
            for (cur in last + 1..to) {
                val res = call(sum - cur, cur, k - 1)
                if (res) {
                    return@Memoization3 true
                }
            }
            return@Memoization3 false
        }
    }

    // called with 0, 1, 2, ... until the solution fails; the failing test is added to the task
    override fun generate(iteration: Int): Test {
        val input = StringBuilder()
        val n = random.nextInt(1, 200)
        val k = random.nextInt(1, 20)
        input.append("$n $k")
        val res = mem(n, 0, k)
        val output = StringBuilder()
        if (res) {
            output.append("YES\n")
        } else {
            output.append("NO")
        }
        return Test(input.toString(), output.toString())
    }
}
