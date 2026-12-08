package net.egork.graph

/**
 * 2-SAT over [variableCount] boolean variables (0-based). A literal is a pair (variable, value) and holds when the
 * variable has that value. Clauses are added with [addOr] and friends, [solve] finds an assignment in
 * O(variables + clauses) with an iterative strongly connected components search (safe for long implication chains).
 */
class TwoSat(private val variableCount: Int) {
    private val graph = Graph(2 * variableCount, 2 * variableCount)

    private fun addImplicationEdge(a: Int, aValue: Boolean, b: Int, bValue: Boolean) {
        graph.addSimpleEdge(2 * a + (if (aValue) 1 else 0), 2 * b + (if (bValue) 1 else 0))
    }

    /** Requires `(a == aValue) or (b == bValue)`. */
    fun addOr(a: Int, aValue: Boolean, b: Int, bValue: Boolean) {
        addImplicationEdge(a, !aValue, b, bValue)
        addImplicationEdge(b, !bValue, a, aValue)
    }

    /** Requires `(a == aValue)` to imply `(b == bValue)`. */
    fun addImplication(a: Int, aValue: Boolean, b: Int, bValue: Boolean) {
        addOr(a, !aValue, b, bValue)
    }

    /** Requires variable [a] to be true. */
    fun setTrue(a: Int) {
        addImplicationEdge(a, false, a, true)
    }

    /** Requires variable [a] to be false. */
    fun setFalse(a: Int) {
        addImplicationEdge(a, true, a, false)
    }

    /**
     * Requires at most one of the literals `variables[i] == values[i]` to hold. Adds O(k) auxiliary variables and
     * clauses for k literals (the auxiliary variables are not part of the answer of [solve]).
     */
    fun maxOne(variables: IntArray, values: BooleanArray) {
        var prefix = -1
        for (i in variables.indices) {
            if (prefix != -1) {
                addImplication(prefix, true, variables[i], !values[i])
            }
            if (i + 1 < variables.size) {
                val next = graph.vertexCount shr 1
                graph.addVertices(2)
                addImplication(variables[i], values[i], next, true)
                if (prefix != -1) {
                    addImplication(prefix, true, next, true)
                }
                prefix = next
            }
        }
    }

    /** A satisfying assignment (value of every variable), or null if there is none. */
    fun solve(): BooleanArray? {
        val n = graph.vertexCount
        val enter = IntArray(n)
        val low = IntArray(n)
        val color = IntArray(n)
        val cursor = IntArray(n)
        val stack = IntArray(n)
        val open = IntArray(n)
        enter.fill(-1)
        color.fill(-1)
        var timer = 0
        var colors = 0
        var openSize = 0
        for (root in 0 until n) {
            if (enter[root] != -1) {
                continue
            }
            enter[root] = timer
            low[root] = timer++
            cursor[root] = graph.firstOutbound(root)
            open[openSize++] = root
            stack[0] = root
            var size = 1
            while (size > 0) {
                val vertex = stack[size - 1]
                val edge = cursor[vertex]
                if (edge != -1) {
                    cursor[vertex] = graph.nextOutbound(edge)
                    val to = graph.destination(edge)
                    if (enter[to] == -1) {
                        enter[to] = timer
                        low[to] = timer++
                        cursor[to] = graph.firstOutbound(to)
                        open[openSize++] = to
                        stack[size++] = to
                    } else if (color[to] == -1 && enter[to] < low[vertex]) {
                        low[vertex] = enter[to]
                    }
                    continue
                }
                size--
                if (low[vertex] == enter[vertex]) {
                    while (true) {
                        val current = open[--openSize]
                        color[current] = colors
                        if (current == vertex) {
                            break
                        }
                    }
                    colors++
                }
                if (size > 0) {
                    val up = stack[size - 1]
                    if (low[vertex] < low[up]) {
                        low[up] = low[vertex]
                    }
                }
            }
        }
        val result = BooleanArray(variableCount)
        for (i in 0 until n step 2) {
            if (color[i] == color[i + 1]) {
                return null
            }
            if (i < 2 * variableCount) {
                // components are numbered in reverse topological order
                result[i shr 1] = color[i + 1] < color[i]
            }
        }
        return result
    }
}
