package net.egork.misc

abstract class SimpleMapVisitor(rowCount: Int, columnCount: Int, dRow: IntArray, dColumn: IntArray) :
    MapVisitor(rowCount, columnCount, dRow, dColumn) {
    protected val processed: Array<BooleanArray> = Array(rowCount) { BooleanArray(columnCount) }

    constructor(rowCount: Int, columnCount: Int) : this(rowCount, columnCount, DX4, DY4)

    override fun internalProcess(row: Int, column: Int, fromRow: Int, fromColumn: Int) {
        if (processed[row][column]) {
            return
        }
        processed[row][column] = true
        process(row, column, fromRow, fromColumn)
    }
}
