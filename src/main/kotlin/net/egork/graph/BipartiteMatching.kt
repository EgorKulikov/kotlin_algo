package net.egork.graph

/**
 * Maximum matching in a bipartite graph with [left] vertices in the left part and [right] in the right one (both
 * 0-based, numbered independently). Hopcroft-Karp with iterative searches, O(E sqrt(V)).
 *
 * After [run]: `leftMate[u]` is the right vertex matched with the left vertex `u` (-1 if free), `rightMate[v]` the
 * left vertex matched with the right vertex `v` (-1 if free).
 */
class BipartiteMatching(private val left: Int, private val right: Int) {
    val leftMate: IntArray = IntArray(left)
    val rightMate: IntArray = IntArray(right)
    private var from = IntArray(16)
    private var to = IntArray(16)
    private var edgeCount = 0
    private var start = IntArray(left + 1)
    private var adjacent = IntArray(0)
    private var matchingSize = -1

    /** Adds an edge between the left vertex [u] and the right vertex [v]. */
    fun addEdge(u: Int, v: Int) {
        if (edgeCount == from.size) {
            from = from.copyOf(2 * edgeCount)
            to = to.copyOf(2 * edgeCount)
        }
        from[edgeCount] = u
        to[edgeCount++] = v
        matchingSize = -1
    }

    /** Computes a maximum matching (filling [leftMate] and [rightMate]) and returns its size. */
    fun run(): Int {
        if (matchingSize != -1) {
            return matchingSize
        }
        start = IntArray(left + 1)
        adjacent = IntArray(edgeCount)
        for (i in 0 until edgeCount) {
            start[from[i] + 1]++
        }
        for (i in 0 until left) {
            start[i + 1] += start[i]
        }
        val cursor = start.copyOf(left)
        for (i in 0 until edgeCount) {
            adjacent[cursor[from[i]]++] = to[i]
        }
        leftMate.fill(-1)
        rightMate.fill(-1)
        var result = 0
        for (u in 0 until left) {
            for (i in start[u] until start[u + 1]) {
                val v = adjacent[i]
                if (rightMate[v] == -1) {
                    rightMate[v] = u
                    leftMate[u] = v
                    result++
                    break
                }
            }
        }
        val level = IntArray(left)
        val queue = IntArray(left)
        val stack = IntArray(left)
        while (true) {
            var tail = 0
            for (u in 0 until left) {
                if (leftMate[u] == -1) {
                    level[u] = 0
                    queue[tail++] = u
                } else {
                    level[u] = -1
                }
            }
            var found = false
            var head = 0
            while (head < tail) {
                val u = queue[head++]
                for (i in start[u] until start[u + 1]) {
                    val next = rightMate[adjacent[i]]
                    if (next == -1) {
                        found = true
                    } else if (level[next] == -1) {
                        level[next] = level[u] + 1
                        queue[tail++] = next
                    }
                }
            }
            if (!found) {
                break
            }
            System.arraycopy(start, 0, cursor, 0, left)
            for (root in 0 until left) {
                if (leftMate[root] != -1) {
                    continue
                }
                stack[0] = root
                var size = 1
                while (size > 0) {
                    val u = stack[size - 1]
                    if (cursor[u] == start[u + 1]) {
                        level[u] = -1
                        size--
                        continue
                    }
                    val v = adjacent[cursor[u]++]
                    val next = rightMate[v]
                    if (next == -1) {
                        for (i in size - 1 downTo 0) {
                            val current = stack[i]
                            val mate = adjacent[cursor[current] - 1]
                            leftMate[current] = mate
                            rightMate[mate] = current
                        }
                        result++
                        break
                    } else if (level[next] == level[u] + 1) {
                        stack[size++] = next
                    }
                }
            }
        }
        matchingSize = result
        return result
    }

    /**
     * A minimum vertex cover (its size equals the size of the maximum matching): the returned array has
     * `left + right` elements, element `u` tells whether the left vertex `u` is in the cover, element `left + v`
     * whether the right vertex `v` is. The vertices outside the cover form a maximum independent set. O(V + E)
     * after [run] (which is called if needed).
     */
    fun minimumVertexCover(): BooleanArray {
        run()
        val cover = BooleanArray(left + right)
        val queue = IntArray(left)
        var tail = 0
        for (u in 0 until left) {
            if (leftMate[u] == -1) {
                queue[tail++] = u
            } else {
                cover[u] = true
            }
        }
        var head = 0
        while (head < tail) {
            val u = queue[head++]
            for (i in start[u] until start[u + 1]) {
                val v = adjacent[i]
                if (!cover[left + v]) {
                    cover[left + v] = true
                    val next = rightMate[v]
                    if (next != -1 && cover[next]) {
                        cover[next] = false
                        queue[tail++] = next
                    }
                }
            }
        }
        return cover
    }
}
