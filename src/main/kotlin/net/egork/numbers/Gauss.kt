package net.egork.numbers

import kotlin.math.abs

/**
 * Gaussian elimination modulo the current prime [modulus], in place: brings [a] (rows of equal size) to reduced
 * row echelon form with respect to its first [columns] columns (further columns, e.g. right-hand sides, are
 * transformed along). Returns the pivot columns, increasing; their count is the rank and row i ends with a 1 in
 * column `result[i]` which is the only non-zero of that column. O(rows * width * rank).
 */
fun modGauss(a: Array<ModIntArray>, columns: Int): IntArray {
    val n = a.size
    val pivots = IntArray(minOf(n, columns))
    var rank = 0
    for (col in 0 until columns) {
        if (rank == n) {
            break
        }
        var pivot = rank
        while (pivot < n && a[pivot].data[col] == 0) {
            pivot++
        }
        if (pivot == n) {
            continue
        }
        val row = a[pivot]
        a[pivot] = a[rank]
        a[rank] = row
        val data = row.data
        val width = data.size
        val inverse = ModInt(data[col]).inv()
        for (k in col until width) {
            data[k] = (ModInt(data[k]) * inverse).value
        }
        for (i in 0 until n) {
            if (i == rank) {
                continue
            }
            val other = a[i].data
            val factor = ModInt(other[col])
            if (factor.value == 0) {
                continue
            }
            for (k in col until width) {
                other[k] = (ModInt(other[k]) - factor * ModInt(data[k])).value
            }
        }
        pivots[rank++] = col
    }
    return pivots.copyOf(rank)
}

private fun modMatrixCopy(a: Array<ModIntArray>, extraColumns: Int): Array<ModIntArray> =
    Array(a.size) { a[it].copyOf(a[it].size + extraColumns) }

/** Rank of the matrix [a] modulo the current prime [modulus]; [a] is not modified. O(n * m * rank). */
fun modRank(a: Array<ModIntArray>): Int {
    if (a.isEmpty()) {
        return 0
    }
    return modGauss(modMatrixCopy(a, 0), a[0].size).size
}

/** Determinant of the square matrix [a] modulo the current prime [modulus]; [a] is not modified. O(n^3). */
fun modDeterminant(a: Array<ModIntArray>): ModInt {
    val n = a.size
    val rows = Array(n) { a[it].data.copyOf() }
    var result = ModInt(1 % modulus)
    for (col in 0 until n) {
        var pivot = col
        while (pivot < n && rows[pivot][col] == 0) {
            pivot++
        }
        if (pivot == n) {
            return ModInt(0)
        }
        if (pivot != col) {
            val temp = rows[pivot]
            rows[pivot] = rows[col]
            rows[col] = temp
            result = -result
        }
        val data = rows[col]
        result *= ModInt(data[col])
        val inverse = ModInt(data[col]).inv()
        for (i in col + 1 until n) {
            val other = rows[i]
            if (other[col] == 0) {
                continue
            }
            val factor = ModInt(other[col]) * inverse
            for (k in col until n) {
                other[k] = (ModInt(other[k]) - factor * ModInt(data[k])).value
            }
        }
    }
    return result
}

/** Inverse of the square matrix [a] modulo the current prime [modulus], null if singular. O(n^3). */
fun modInverseMatrix(a: Array<ModIntArray>): Array<ModIntArray>? {
    val n = a.size
    val extended = modMatrixCopy(a, n)
    val one = ModInt(1 % modulus)
    for (i in 0 until n) {
        extended[i][n + i] = one
    }
    if (modGauss(extended, n).size != n) {
        return null
    }
    return Array(n) { extended[it].copyOfRange(n, 2 * n) }
}

/**
 * Some solution x of the system `a x = b` modulo the current prime [modulus] (free variables are set to 0), or
 * null if there is none. [a] has b.size rows of [variables] columns each. Add any combination of [modKernel] to
 * get the other solutions. O(n * m * rank).
 */
fun modSolve(a: Array<ModIntArray>, b: ModIntArray, variables: Int): ModIntArray? {
    val extended = modMatrixCopy(a, 1)
    for (i in a.indices) {
        extended[i][variables] = b[i]
    }
    val pivots = modGauss(extended, variables)
    for (i in pivots.size until a.size) {
        if (extended[i].data[variables] != 0) {
            return null
        }
    }
    val result = ModIntArray(variables)
    for (i in pivots.indices) {
        result[pivots[i]] = extended[i][variables]
    }
    return result
}

/**
 * Basis of the solutions of `a x = 0` modulo the current prime [modulus]; [a] has rows of [variables] columns.
 * The result has `variables - rank` vectors. O(n * m * rank).
 */
fun modKernel(a: Array<ModIntArray>, variables: Int): Array<ModIntArray> {
    val reduced = modMatrixCopy(a, 0)
    val pivots = modGauss(reduced, variables)
    val isPivot = BooleanArray(variables)
    for (col in pivots) {
        isPivot[col] = true
    }
    val free = IntArray(variables - pivots.size)
    var count = 0
    for (col in 0 until variables) {
        if (!isPivot[col]) {
            free[count++] = col
        }
    }
    val one = ModInt(1 % modulus)
    return Array(free.size) {
        val col = free[it]
        val vector = ModIntArray(variables)
        vector[col] = one
        for (i in pivots.indices) {
            vector[pivots[i]] = -reduced[i][col]
        }
        vector
    }
}

/**
 * Gaussian elimination over doubles with partial pivoting, in place: brings [a] to reduced row echelon form with
 * respect to its first [columns] columns (further columns are transformed along); values of absolute value at
 * most [eps] are treated as zero. Returns the pivot columns, increasing; their count is the rank.
 * O(rows * width * rank).
 */
fun gaussEliminate(a: Array<DoubleArray>, columns: Int, eps: Double): IntArray {
    val n = a.size
    val pivots = IntArray(minOf(n, columns))
    var rank = 0
    for (col in 0 until columns) {
        if (rank == n) {
            break
        }
        var pivot = rank
        for (i in rank + 1 until n) {
            if (abs(a[i][col]) > abs(a[pivot][col])) {
                pivot = i
            }
        }
        if (abs(a[pivot][col]) <= eps) {
            for (i in rank until n) {
                a[i][col] = 0.0
            }
            continue
        }
        val row = a[pivot]
        a[pivot] = a[rank]
        a[rank] = row
        val width = row.size
        val inverse = 1 / row[col]
        for (k in col until width) {
            row[k] *= inverse
        }
        row[col] = 1.0
        for (i in 0 until n) {
            if (i == rank) {
                continue
            }
            val other = a[i]
            val factor = other[col]
            if (factor == 0.0) {
                continue
            }
            for (k in col until width) {
                other[k] -= factor * row[k]
            }
            other[col] = 0.0
        }
        pivots[rank++] = col
    }
    return pivots.copyOf(rank)
}

/** Rank of the real matrix [a] (not modified), pivots of absolute value at most [eps] count as zero. */
fun gaussRank(a: Array<DoubleArray>, eps: Double): Int {
    if (a.isEmpty()) {
        return 0
    }
    return gaussEliminate(Array(a.size) { a[it].copyOf() }, a[0].size, eps).size
}

/** Determinant of the square real matrix [a] (not modified), partial pivoting. O(n^3). */
fun gaussDeterminant(a: Array<DoubleArray>): Double {
    val n = a.size
    val rows = Array(n) { a[it].copyOf() }
    var result = 1.0
    for (col in 0 until n) {
        var pivot = col
        for (i in col + 1 until n) {
            if (abs(rows[i][col]) > abs(rows[pivot][col])) {
                pivot = i
            }
        }
        if (rows[pivot][col] == 0.0) {
            return 0.0
        }
        if (pivot != col) {
            val temp = rows[pivot]
            rows[pivot] = rows[col]
            rows[col] = temp
            result = -result
        }
        val row = rows[col]
        result *= row[col]
        for (i in col + 1 until n) {
            val other = rows[i]
            val factor = other[col] / row[col]
            if (factor == 0.0) {
                continue
            }
            for (k in col until n) {
                other[k] -= factor * row[k]
            }
        }
    }
    return result
}

/**
 * Some solution x of the real system `a x = b` (free variables are set to 0), or null if it is inconsistent up
 * to [eps]. [a] has b.size rows of [variables] columns; nothing is modified. O(n * m * rank).
 */
fun gaussSolve(a: Array<DoubleArray>, b: DoubleArray, variables: Int, eps: Double): DoubleArray? {
    val extended = Array(a.size) {
        val row = a[it].copyOf(variables + 1)
        row[variables] = b[it]
        row
    }
    val pivots = gaussEliminate(extended, variables, eps)
    for (i in pivots.size until a.size) {
        if (abs(extended[i][variables]) > eps) {
            return null
        }
    }
    val result = DoubleArray(variables)
    for (i in pivots.indices) {
        result[pivots[i]] = extended[i][variables]
    }
    return result
}

/** Inverse of the square real matrix [a] (not modified), null if singular up to [eps]. O(n^3). */
fun gaussInverseMatrix(a: Array<DoubleArray>, eps: Double): Array<DoubleArray>? {
    val n = a.size
    val extended = Array(n) {
        val row = a[it].copyOf(2 * n)
        row[n + it] = 1.0
        row
    }
    if (gaussEliminate(extended, n, eps).size != n) {
        return null
    }
    return Array(n) { extended[it].copyOfRange(n, 2 * n) }
}
