package net.egork.numbers

class Matrix {
    val data: Array<LongArray>
    val rowCount: Int
    val columnCount: Int

    constructor(rowCount: Int, columnCount: Int) {
        this.rowCount = rowCount
        this.columnCount = columnCount
        this.data = Array(rowCount) { LongArray(columnCount) }
    }

    constructor(data: Array<LongArray>) {
        this.rowCount = data.size
        this.columnCount = data[0].size
        this.data = data
    }

    fun power(exponent: Long): Matrix {
        if (exponent == 0L) {
            return identityMatrix(rowCount)
        }
        if (exponent == 1L) {
            return this
        }
        var result = power(exponent shr 1)
        result = multiply(result, result)
        if ((exponent and 1) == 1L) {
            result = multiply(result, this)
        }
        return result
    }

    fun fastPower(exponent: Long): Matrix {
        if (exponent == 0L) {
            return identityMatrix(rowCount)
        }
        if (exponent == 1L) {
            return this
        }
        var result = power(exponent shr 1)
        result = fastMultiply(result, result)
        if ((exponent and 1) == 1L) {
            result = fastMultiply(result, this)
        }
        return result
    }

    companion object {
        var mod: Long = Long.MAX_VALUE

        fun add(first: Matrix, second: Matrix): Matrix {
            val result = Matrix(first.rowCount, first.columnCount)
            val mod = mod
            for (i in 0 until result.rowCount) {
                val row = result.data[i]
                for (j in 0 until result.columnCount) {
                    row[j] = first.data[i][j] + second.data[i][j]
                    if (row[j] >= mod) {
                        row[j] -= mod
                    }
                }
            }
            return result
        }

        fun multiply(first: Matrix, second: Matrix): Matrix {
            val result = Matrix(first.rowCount, second.columnCount)
            val mod = mod
            for (i in 0 until first.rowCount) {
                val row = result.data[i]
                for (j in 0 until second.rowCount) {
                    val f = first.data[i][j]
                    val secondRow = second.data[j]
                    for (k in 0 until second.columnCount) {
                        row[k] = (row[k] + f * secondRow[k]) % mod
                    }
                }
            }
            return result
        }

        fun fastMultiply(first: Matrix, second: Matrix): Matrix {
            val result = Matrix(first.rowCount, second.columnCount)
            val mod = mod
            for (i in 0 until first.rowCount) {
                val row = result.data[i]
                for (j in 0 until second.rowCount) {
                    val f = first.data[i][j]
                    val secondRow = second.data[j]
                    for (k in 0 until second.columnCount) {
                        row[k] += f * secondRow[k]
                    }
                }
            }
            for (i in 0 until first.rowCount) {
                for (j in 0 until second.columnCount) {
                    result.data[i][j] %= mod
                }
            }
            return result
        }

        fun identityMatrix(size: Int): Matrix {
            val result = Matrix(size, size)
            for (i in 0 until size) {
                result.data[i][i] = 1
            }
            return result
        }

        fun convert(matrix: Array<LongArray>): LongArray {
            val result = LongArray(matrix.size * matrix.size)
            for (i in matrix.indices) {
                for (j in matrix.indices) {
                    result[i * matrix.size + j] = matrix[i][j]
                }
            }
            return result
        }

        fun sumPowers(matrix: LongArray, exponent: Long, mod: Long, side: Int): LongArray {
            val result = LongArray(matrix.size)
            val power = LongArray(matrix.size)
            val temp = LongArray(matrix.size)
            val temp2 = LongArray(matrix.size)
            sumPowers(matrix, result, power, temp, temp2, exponent + 1, mod, side)
            return result
        }

        private fun sumPowers(
            matrix: LongArray, result: LongArray, pow: LongArray, temp: LongArray, temp2: LongArray, exponent: Long,
            mod: Long, side: Int
        ) {
            if (exponent == 0L) {
                var i = 0
                while (i < matrix.size) {
                    pow[i] = 1 % mod
                    i += side + 1
                }
                return
            }
            if ((exponent and 1) == 0L) {
                sumPowers(matrix, result, temp, pow, temp2, exponent shr 1, mod, side)
                multiply(temp2, result, temp, mod, side)
                add(result, temp2, mod)
                multiply(pow, temp, temp, mod, side)
            } else {
                sumPowers(matrix, result, temp, pow, temp2, exponent - 1, mod, side)
                add(result, temp, mod)
                multiply(pow, temp, matrix, mod, side)
            }
        }

        fun convert(matrix: LongArray, side: Int): Array<LongArray> {
            val result = Array(side) { LongArray(side) }
            for (i in 0 until side) {
                for (j in 0 until side) {
                    result[i][j] = matrix[i * side + j]
                }
            }
            return result
        }

        fun power(matrix: LongArray, exponent: Long, mod: Long, side: Int): LongArray {
            val result = LongArray(matrix.size)
            val temp = LongArray(result.size)
            power(matrix, result, temp, exponent, mod, side)
            return result
        }

        private fun power(matrix: LongArray, result: LongArray, temp: LongArray, exponent: Long, mod: Long, side: Int) {
            if (exponent == 0L) {
                var i = 0
                while (i < matrix.size) {
                    result[i] = 1 % mod
                    i += side + 1
                }
                return
            }
            if ((exponent and 1) == 0L) {
                power(matrix, temp, result, exponent shr 1, mod, side)
                multiply(result, temp, temp, mod, side)
            } else {
                power(matrix, temp, result, exponent - 1, mod, side)
                multiply(result, temp, matrix, mod, side)
            }
        }

        fun multiply(c: LongArray, a: LongArray, b: LongArray, mod: Long, side: Int) {
            c.fill(0)
            for (i in 0 until side) {
                for (j in 0 until side) {
                    for (k in 0 until side) {
                        c[i * side + k] += a[i * side + j] * b[j * side + k]
                        if ((j and 3) == 3) {
                            c[i * side + k] %= mod
                        }
                    }
                }
            }
            for (i in c.indices) {
                c[i] %= mod
            }
        }

        fun add(c: LongArray, a: LongArray, mod: Long) {
            for (i in c.indices) {
                c[i] += a[i]
                if (c[i] >= mod) {
                    c[i] -= mod
                }
            }
        }

        fun fastPower(matrix: LongArray, exponent: Long, mod: Long, side: Int): LongArray {
            val result = LongArray(matrix.size)
            val temp = LongArray(result.size)
            fastPower(matrix, result, temp, exponent, mod, side)
            return result
        }

        private fun fastPower(matrix: LongArray, result: LongArray, temp: LongArray, exponent: Long, mod: Long, side: Int) {
            if (exponent == 0L) {
                var i = 0
                while (i < matrix.size) {
                    result[i] = 1
                    i += side + 1
                }
                return
            }
            if ((exponent and 1) == 0L) {
                fastPower(matrix, temp, result, exponent shr 1, mod, side)
                fastMultiply(result, temp, temp, mod, side)
            } else {
                power(matrix, temp, result, exponent - 1, mod, side)
                fastMultiply(result, temp, matrix, mod, side)
            }
        }

        fun fastMultiply(c: LongArray, a: LongArray, b: LongArray, mod: Long, side: Int) {
            c.fill(0)
            for (i in 0 until side) {
                for (j in 0 until side) {
                    for (k in 0 until side) {
                        c[i * side + k] += a[i * side + j] * b[j * side + k]
                    }
                }
            }
            for (i in c.indices) {
                c[i] %= mod
            }
        }
    }
}
