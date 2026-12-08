package net.egork.io

import net.egork.generated.collections.pair.IntIntPair
import net.egork.generated.collections.pair.LongLongPair
import java.io.IOException
import java.io.InputStream
import java.math.BigInteger
import java.util.InputMismatchException

class InputReader(private val stream: InputStream) {
    private val buf = ByteArray(1024)
    private var curChar = 0
    private var numChars = 0
    private var filter: SpaceCharFilter? = null

    fun readDoubleArray(size: Int): DoubleArray {
        val array = DoubleArray(size)
        for (i in 0 until size) {
            array[i] = readDouble()
        }
        return array
    }

    fun readStringArray(size: Int): Array<String> = Array(size) { readString() }

    fun readCharArray(size: Int): CharArray {
        val array = CharArray(size)
        for (i in 0 until size) {
            array[i] = readCharacter()
        }
        return array
    }

    fun readIntPairArray(size: Int): Array<IntIntPair> = Array(size) { readIntPair() }

    fun readLongPairArray(size: Int): Array<LongLongPair> = Array(size) { readLongPair() }

    fun readIntArrays(vararg arrays: IntArray) {
        for (i in 0 until arrays[0].size) {
            for (j in 0 until arrays.size) {
                arrays[j][i] = readInt()
            }
        }
    }

    fun readLongArrays(vararg arrays: LongArray) {
        for (i in 0 until arrays[0].size) {
            for (j in 0 until arrays.size) {
                arrays[j][i] = readLong()
            }
        }
    }

    fun readDoubleArrays(vararg arrays: DoubleArray) {
        for (i in 0 until arrays[0].size) {
            for (j in 0 until arrays.size) {
                arrays[j][i] = readDouble()
            }
        }
    }

    fun readTable(rowCount: Int, columnCount: Int): Array<CharArray> = Array(rowCount) { readCharArray(columnCount) }

    fun readIntTable(rowCount: Int, columnCount: Int): Array<IntArray> = Array(rowCount) { readIntArray(columnCount) }

    fun readDoubleTable(rowCount: Int, columnCount: Int): Array<DoubleArray> =
        Array(rowCount) { readDoubleArray(columnCount) }

    fun readLongTable(rowCount: Int, columnCount: Int): Array<LongArray> = Array(rowCount) { readLongArray(columnCount) }

    fun readStringTable(rowCount: Int, columnCount: Int): Array<Array<String>> =
        Array(rowCount) { readStringArray(columnCount) }

    fun readText(): String {
        val result = StringBuilder()
        while (true) {
            val character = read()
            if (character == '\r'.code) {
                continue
            }
            if (character == -1) {
                break
            }
            result.append(character.toChar())
        }
        return result.toString()
    }

    fun readStringArrays(vararg arrays: Array<String>) {
        for (i in 0 until arrays[0].size) {
            for (j in 0 until arrays.size) {
                arrays[j][i] = readString()
            }
        }
    }

    fun readLongArray(size: Int): LongArray {
        val array = LongArray(size)
        for (i in 0 until size) {
            array[i] = readLong()
        }
        return array
    }

    fun readIntArray(size: Int): IntArray {
        val array = IntArray(size)
        for (i in 0 until size) {
            array[i] = readInt()
        }
        return array
    }

    fun readLongPair(): LongLongPair {
        val first = readLong()
        val second = readLong()
        return LongLongPair(first, second)
    }

    fun readIntPair(): IntIntPair {
        val first = readInt()
        val second = readInt()
        return IntIntPair(first, second)
    }

    fun read(): Int {
        if (numChars == -1) {
            throw InputMismatchException()
        }
        if (curChar >= numChars) {
            curChar = 0
            try {
                numChars = stream.read(buf)
            } catch (e: IOException) {
                throw InputMismatchException()
            }
            if (numChars <= 0) {
                return -1
            }
        }
        return buf[curChar++].toInt()
    }

    fun peek(): Int {
        if (numChars == -1) {
            return -1
        }
        if (curChar >= numChars) {
            curChar = 0
            try {
                numChars = stream.read(buf)
            } catch (e: IOException) {
                return -1
            }
            if (numChars <= 0) {
                return -1
            }
        }
        return buf[curChar].toInt()
    }

    fun peekNonWhitespace(): Int {
        while (isWhitespace(peek())) {
            read()
        }
        return peek()
    }

    fun readInt(): Int {
        var c = read()
        while (isSpaceChar(c)) {
            c = read()
        }
        var sgn = 1
        if (c == '-'.code) {
            sgn = -1
            c = read()
        }
        var res = 0
        do {
            if (c < '0'.code || c > '9'.code) {
                throw InputMismatchException()
            }
            res *= 10
            res += c - '0'.code
            c = read()
        } while (!isSpaceChar(c))
        return res * sgn
    }

    fun readLong(): Long {
        var c = read()
        while (isSpaceChar(c)) {
            c = read()
        }
        var sgn = 1
        if (c == '-'.code) {
            sgn = -1
            c = read()
        }
        var res = 0L
        do {
            if (c < '0'.code || c > '9'.code) {
                throw InputMismatchException()
            }
            res *= 10
            res += c - '0'.code
            c = read()
        } while (!isSpaceChar(c))
        return res * sgn
    }

    fun readString(): String {
        var c = read()
        while (isSpaceChar(c)) {
            c = read()
        }
        val res = StringBuilder()
        do {
            if (Character.isValidCodePoint(c)) {
                res.appendCodePoint(c)
            }
            c = read()
        } while (!isSpaceChar(c))
        return res.toString()
    }

    fun isSpaceChar(c: Int): Boolean {
        val f = filter
        if (f != null) {
            return f.isSpaceChar(c)
        }
        return c == ' '.code || c == '\n'.code || c == '\r'.code || c == '\t'.code || c == -1
    }

    private fun readLine0(): String {
        val buf = StringBuilder()
        var c = read()
        while (c != '\n'.code && c != -1) {
            if (c != '\r'.code) {
                buf.appendCodePoint(c)
            }
            c = read()
        }
        return buf.toString()
    }

    fun readLine(): String {
        var s = readLine0()
        while (s.trim { it <= ' ' }.isEmpty()) {
            s = readLine0()
        }
        return s
    }

    fun readLine(ignoreEmptyLines: Boolean): String {
        return if (ignoreEmptyLines) {
            readLine()
        } else {
            readLine0()
        }
    }

    fun readBigInteger(): BigInteger {
        try {
            return BigInteger(readString())
        } catch (e: NumberFormatException) {
            throw InputMismatchException()
        }
    }

    fun readCharacter(): Char {
        var c = read()
        while (isSpaceChar(c)) {
            c = read()
        }
        return c.toChar()
    }

    fun readDouble(): Double {
        var c = read()
        while (isSpaceChar(c)) {
            c = read()
        }
        var sgn = 1
        if (c == '-'.code) {
            sgn = -1
            c = read()
        }
        var res = 0.0
        while (!isSpaceChar(c) && c != '.'.code) {
            if (c == 'e'.code || c == 'E'.code) {
                return res * Math.pow(10.0, readInt().toDouble())
            }
            if (c < '0'.code || c > '9'.code) {
                throw InputMismatchException()
            }
            res *= 10.0
            res += (c - '0'.code).toDouble()
            c = read()
        }
        if (c == '.'.code) {
            c = read()
            var m = 1.0
            while (!isSpaceChar(c)) {
                if (c == 'e'.code || c == 'E'.code) {
                    return res * Math.pow(10.0, readInt().toDouble())
                }
                if (c < '0'.code || c > '9'.code) {
                    throw InputMismatchException()
                }
                m /= 10.0
                res += (c - '0'.code) * m
                c = read()
            }
        }
        return res * sgn
    }

    fun isExhausted(): Boolean {
        var value = peek()
        while (isSpaceChar(value) && value != -1) {
            read()
            value = peek()
        }
        return value == -1
    }

    fun next(): String = readString()

    fun getFilter(): SpaceCharFilter? = filter

    fun setFilter(filter: SpaceCharFilter?) {
        this.filter = filter
    }

    fun interface SpaceCharFilter {
        fun isSpaceChar(ch: Int): Boolean
    }

    companion object {
        fun isWhitespace(c: Int): Boolean =
            c == ' '.code || c == '\n'.code || c == '\r'.code || c == '\t'.code || c == -1
    }
}
