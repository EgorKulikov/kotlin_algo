package net.egork.graph

/**
 * Assignment problem: `cost` is a matrix with `rows <= columns`; every row has to get a distinct column so that
 * the sum of `cost[row][column]` is minimal (costs may be negative). Returns the column chosen for every row.
 * Hungarian algorithm (dense shortest augmenting paths), O(rows^2 * columns).
 */
fun hungarianAssignment(cost: Array<LongArray>): IntArray {
    val n = cost.size
    val m = if (n == 0) 0 else cost[0].size
    require(n <= m)
    val u = LongArray(n)
    val v = LongArray(m)
    val columnOfRow = IntArray(n)
    val rowOfColumn = IntArray(m)
    columnOfRow.fill(-1)
    rowOfColumn.fill(-1)
    // row minima as initial potentials, with a greedy matching on tight edges
    for (i in 0 until n) {
        val row = cost[i]
        var best = 0
        for (j in 1 until m) {
            if (row[j] < row[best]) {
                best = j
            }
        }
        u[i] = row[best]
        if (rowOfColumn[best] == -1) {
            rowOfColumn[best] = i
            columnOfRow[i] = best
        }
    }
    val shortest = LongArray(m)
    val path = IntArray(m)
    val remaining = IntArray(m)
    val scannedColumns = IntArray(m)
    val scannedRows = IntArray(n)
    for (start in 0 until n) {
        if (columnOfRow[start] != -1) {
            continue
        }
        shortest.fill(Long.MAX_VALUE)
        for (j in 0 until m) {
            remaining[j] = j
        }
        var remainingSize = m
        var columnCount = 0
        var rowCount = 0
        var minValue = 0L
        var i = start
        val sink: Int
        while (true) {
            scannedRows[rowCount++] = i
            val row = cost[i]
            val base = minValue - u[i]
            var lowest = Long.MAX_VALUE
            var index = 0
            for (at in 0 until remainingSize) {
                val j = remaining[at]
                val reduced = base + row[j] - v[j]
                if (reduced < shortest[j]) {
                    shortest[j] = reduced
                    path[j] = i
                }
                val current = shortest[j]
                if (current < lowest || current == lowest && rowOfColumn[j] == -1) {
                    lowest = current
                    index = at
                }
            }
            minValue = lowest
            val j = remaining[index]
            remaining[index] = remaining[--remainingSize]
            scannedColumns[columnCount++] = j
            if (rowOfColumn[j] == -1) {
                sink = j
                break
            }
            i = rowOfColumn[j]
        }
        u[start] += minValue
        for (k in 0 until rowCount) {
            val row = scannedRows[k]
            if (row != start) {
                u[row] += minValue - shortest[columnOfRow[row]]
            }
        }
        for (k in 0 until columnCount) {
            val j = scannedColumns[k]
            v[j] -= minValue - shortest[j]
        }
        var j = sink
        while (true) {
            val row = path[j]
            rowOfColumn[j] = row
            val previous = columnOfRow[row]
            columnOfRow[row] = j
            j = previous
            if (row == start) {
                break
            }
        }
    }
    return columnOfRow
}

/**
 * Minimal total cost of assigning every row of `cost` a distinct column (`rows <= columns`), see
 * [hungarianAssignment]. O(rows^2 * columns).
 */
fun hungarianAlgorithm(cost: Array<LongArray>): Long {
    val assignment = hungarianAssignment(cost)
    var total = 0L
    for (i in cost.indices) {
        total += cost[i][assignment[i]]
    }
    return total
}
