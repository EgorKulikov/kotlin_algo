package net.egork.misc

abstract class MapVisitor(
    protected val rowCount: Int,
    protected val columnCount: Int,
    protected val dRow: IntArray,
    protected val dColumn: IntArray,
    queueCapacity: Int
) {
    protected var rowQueue: IntArray = IntArray(queueCapacity)
    protected var columnQueue: IntArray = IntArray(queueCapacity)
    protected var start = 0
    protected var end = 0

    constructor(rowCount: Int, columnCount: Int) : this(rowCount, columnCount, DX4, DY4)

    constructor(rowCount: Int, columnCount: Int, dRow: IntArray, dColumn: IntArray) :
        this(rowCount, columnCount, dRow, dColumn, rowCount * columnCount)

    protected abstract fun process(row: Int, column: Int, fromRow: Int, fromColumn: Int)

    fun processAll() {
        for (i in 0 until rowCount) {
            for (j in 0 until columnCount) {
                process(i, j)
            }
        }
    }

    fun process(startRow: Int, startColumn: Int) {
        start = 0
        end = 0
        internalProcess(startRow, startColumn, -1, -1)
        while (start != end) {
            val row = rowQueue[start]
            val column = columnQueue[start++]
            if (start == rowQueue.size) {
                start = 0
            }
            for (i in 0 until dRow.size) {
                val nextRow = row + dRow[i]
                val nextColumn = column + dColumn[i]
                if (nextRow >= 0 && nextRow < rowCount && nextColumn >= 0 && nextColumn < columnCount) {
                    internalProcess(nextRow, nextColumn, row, column)
                }
            }
        }
    }

    protected open fun internalProcess(row: Int, column: Int, fromRow: Int, fromColumn: Int) {
        process(row, column, fromRow, fromColumn)
    }

    protected fun add(row: Int, column: Int) {
        rowQueue[end] = row
        columnQueue[end++] = column
        if (end == rowQueue.size) {
            end = 0
        }
    }

    protected fun addFront(row: Int, column: Int) {
        if (--start == -1) {
            start = rowQueue.size - 1
        }
        rowQueue[start] = row
        columnQueue[start] = column
    }
}
