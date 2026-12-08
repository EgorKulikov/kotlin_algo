package net.egork.numbers

class BooleanMatrix(val rowCount: Int, val columnCount: Int) {
    val data: Array<BooleanArray> = Array(rowCount) { BooleanArray(columnCount) }

    fun power(exponent: Int): BooleanMatrix {
        if (exponent == 0) {
            return identityMatrix(rowCount)
        }
        if (exponent == 1) {
            return this
        }
        var result = power(exponent shr 1)
        result = multiply(result, result)
        if ((exponent and 1) == 1) {
            result = multiply(result, this)
        }
        return result
    }

    companion object {
        fun add(first: BooleanMatrix, second: BooleanMatrix): BooleanMatrix {
            val result = BooleanMatrix(first.rowCount, first.columnCount)
            for (i in 0 until result.rowCount) {
                for (j in 0 until result.columnCount) {
                    result.data[i][j] = first.data[i][j] || second.data[i][j]
                }
            }
            return result
        }

        fun multiply(first: BooleanMatrix, second: BooleanMatrix): BooleanMatrix {
            val result = BooleanMatrix(first.rowCount, second.columnCount)
            for (i in 0 until first.rowCount) {
                for (j in 0 until second.rowCount) {
                    for (k in 0 until second.columnCount) {
                        result.data[i][k] = result.data[i][k] or (first.data[i][j] && second.data[j][k])
                    }
                }
            }
            return result
        }

        fun identityMatrix(size: Int): BooleanMatrix {
            val result = BooleanMatrix(size, size)
            for (i in 0 until size) {
                result.data[i][i] = true
            }
            return result
        }
    }
}
