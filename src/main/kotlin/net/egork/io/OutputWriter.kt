package net.egork.io

import net.egork.generated.collections.pair.IntIntPair
import java.io.BufferedWriter
import java.io.OutputStream
import java.io.OutputStreamWriter
import java.io.PrintWriter
import java.io.Writer

class OutputWriter {
    private val writer: PrintWriter

    constructor(outputStream: OutputStream) {
        writer = PrintWriter(BufferedWriter(OutputStreamWriter(outputStream)))
    }

    constructor(writer: Writer) {
        this.writer = PrintWriter(writer)
    }

    fun printTable(table: Array<CharArray>) {
        for (row in table) {
            writer.println(row)
        }
    }

    fun print(array: CharArray) {
        writer.print(array)
    }

    fun print(vararg objects: Any?) {
        for (i in 0 until objects.size) {
            if (i != 0) {
                writer.print(' ')
            }
            writer.print(objects[i])
        }
    }

    fun print(array: IntArray) {
        for (i in 0 until array.size) {
            if (i != 0) {
                writer.print(' ')
            }
            writer.print(array[i])
        }
    }

    fun print(array: DoubleArray) {
        for (i in 0 until array.size) {
            if (i != 0) {
                writer.print(' ')
            }
            writer.print(array[i])
        }
    }

    fun print(array: LongArray) {
        for (i in 0 until array.size) {
            if (i != 0) {
                writer.print(' ')
            }
            writer.print(array[i])
        }
    }

    fun printLine(array: IntArray) {
        print(array)
        writer.println()
    }

    fun printLine(array: DoubleArray) {
        print(array)
        writer.println()
    }

    fun printLine(array: LongArray) {
        print(array)
        writer.println()
    }

    fun printLine() {
        writer.println()
    }

    fun printLine(vararg objects: Any?) {
        print(*objects)
        writer.println()
    }

    fun print(i: Char) {
        writer.print(i)
    }

    fun printLine(i: Char) {
        writer.println(i)
    }

    fun printLine(array: CharArray) {
        writer.println(array)
    }

    fun printFormat(format: String, vararg objects: Any?) {
        writer.printf(format, *objects)
    }

    fun close() {
        writer.close()
    }

    fun flush() {
        writer.flush()
    }

    fun print(i: Long) {
        writer.print(i)
    }

    fun printLine(i: Long) {
        writer.println(i)
    }

    fun print(i: Int) {
        writer.print(i)
    }

    fun printLine(i: Int) {
        writer.println(i)
    }

    fun print(i: Double) {
        writer.print(i)
    }

    fun printLine(i: Double) {
        writer.println(i)
    }

    fun print(s: String) {
        writer.print(s)
    }

    fun printLine(s: String) {
        writer.println(s)
    }

    fun separateLines(array: IntArray) {
        for (i in array) {
            writer.println(i)
        }
    }

    fun printList(answer: List<*>) {
        for (o in answer) {
            writer.println(o)
        }
    }

    fun printPairList(answer: List<IntIntPair>) {
        for (pair in answer) {
            writer.print(pair.first)
            writer.print(' ')
            writer.println(pair.second)
        }
    }
}
