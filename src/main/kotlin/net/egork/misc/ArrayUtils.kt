package net.egork.misc

import net.egork.collections.FenwickTree
import net.egork.collections.intcollection.Range
import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.list.CharArrayWrapper
import net.egork.generated.collections.list.DoubleArrayWrapper
import net.egork.generated.collections.list.IntArrayWrapper
import net.egork.generated.collections.list.LongArrayWrapper
import java.util.Arrays

fun fill(array: Array<ShortArray>, value: Short) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<LongArray>, value: Long) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<DoubleArray>, value: Double) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<Array<DoubleArray>>, value: Double) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<DoubleArray>>>, value: Double) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<DoubleArray>>>>, value: Double) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<LongArray>>, value: Long) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<LongArray>>>, value: Long) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<LongArray>>>>, value: Long) {
    for (row in array) {
        fill(row, value)
    }
}

fun fillColumn(array: Array<LongArray>, index: Int, value: Long) {
    for (row in array) {
        row[index] = value
    }
}

fun fillColumn(array: Array<IntArray>, index: Int, value: Int) {
    for (row in array) {
        row[index] = value
    }
}

fun fill(array: Array<IntArray>, value: Int) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<BooleanArray>, value: Boolean) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<Array<BooleanArray>>, value: Boolean) {
    for (row in array) {
        fill(row, value)
    }
}

fun sumArray(array: IntArray): Long = IntArrayWrapper(array).sum()

fun range(from: Int, to: Int): IntArray = Range.range(from, to).toArray()

fun fill(array: Array<Array<IntArray>>, value: Int) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<ShortArray>>, value: Short) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<IntArray>>>, value: Int) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<ShortArray>>>, value: Short) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<IntArray>>>>, value: Int) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<ShortArray>>>>, value: Short) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<Array<IntArray>>>>>, value: Int) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<Array<ShortArray>>>>>, value: Short) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<Array<Array<IntArray>>>>>>, value: Int) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<Array<Array<Array<ShortArray>>>>>>, value: Short) {
    for (row in array) {
        fill(row, value)
    }
}

fun <T> fill(array: Array<Array<T>>, value: T) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<CharArray>, value: Char) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<ByteArray>, value: Byte) {
    for (row in array) {
        Arrays.fill(row, value)
    }
}

fun fill(array: Array<Array<ByteArray>>, value: Byte) {
    for (row in array) {
        fill(row, value)
    }
}

fun fill(array: Array<Array<Array<ByteArray>>>, value: Byte) {
    for (row in array) {
        fill(row, value)
    }
}

fun multiply(first: IntArray, second: IntArray): Long {
    var result = 0L
    for (i in 0 until first.size) {
        result += first[i].toLong() * second[i]
    }
    return result
}

fun createOrder(size: Int): IntArray = range(0, size)

fun sort(array: IntArray): IntArray = sort(array, IntComparator.DEFAULT)

fun sort(array: IntArray, comparator: IntComparator): IntArray = sort(array, 0, array.size, comparator)

fun sort(array: IntArray, from: Int, to: Int, comparator: IntComparator): IntArray {
    if (from == 0 && to == array.size) {
        IntArrayWrapper(array).sort(comparator)
    } else {
        IntArrayWrapper(array).subList(from, to).sort(comparator)
    }
    return array
}

fun order(array: IntArray): IntArray = sort(createOrder(array.size), IntComparator { first, second ->
    if (array[first] < array[second]) {
        -1
    } else if (array[first] > array[second]) {
        1
    } else {
        0
    }
})

fun <T : Comparable<T>> order(array: Array<T>): IntArray =
    sort(createOrder(array.size), IntComparator { first, second -> array[first].compareTo(array[second]) })

fun order(array: LongArray): IntArray = sort(createOrder(array.size), IntComparator { first, second ->
    if (array[first] < array[second]) {
        -1
    } else if (array[first] > array[second]) {
        1
    } else {
        0
    }
})

fun unique(array: IntArray): IntArray = IntArrayWrapper(array).unique().toArray()

fun unique(array: LongArray): LongArray = LongArrayWrapper(array).unique().toArray()

fun unique(array: CharArray): CharArray = CharArrayWrapper(array).unique().toArray()

fun maxElement(array: IntArray, from: Int, to: Int): Int = IntArrayWrapper(array).subList(from, to).max()

fun order(array: DoubleArray): IntArray = sort(
    createOrder(array.size),
    IntComparator { first, second -> java.lang.Double.compare(array[first], array[second]) }
)

fun reversePermutation(permutation: IntArray): IntArray {
    val result = IntArray(permutation.size)
    for (i in 0 until permutation.size) {
        result[permutation[i]] = i
    }
    return result
}

fun minPosition(array: IntArray): Int = IntArrayWrapper(array).minIndex()

fun minPosition(array: LongArray): Int = LongArrayWrapper(array).minIndex()

fun maxPosition(array: IntArray): Int = IntArrayWrapper(array).maxIndex()

fun maxPosition(array: DoubleArray): Int = DoubleArrayWrapper(array).maxIndex()

fun minPosition(array: IntArray, from: Int, to: Int): Int = IntArrayWrapper(array).subList(from, to).minIndex() + from

fun maxPosition(array: IntArray, from: Int, to: Int): Int = IntArrayWrapper(array).subList(from, to).maxIndex() + from

fun multiplyPermutations(first: IntArray, second: IntArray): IntArray {
    val count = first.size
    val result = IntArray(count)
    for (i in 0 until count) {
        result[i] = first[second[i]]
    }
    return result
}

fun compress(vararg arrays: IntArray): IntArray {
    var totalLength = 0
    for (array in arrays) {
        totalLength += array.size
    }
    var all = IntArray(totalLength)
    var delta = 0
    for (array in arrays) {
        System.arraycopy(array, 0, all, delta, array.size)
        delta += array.size
    }
    sort(all, IntComparator.DEFAULT)
    all = unique(all)
    for (array in arrays) {
        for (i in 0 until array.size) {
            array[i] = Arrays.binarySearch(all, array[i])
        }
    }
    return all
}

fun compress(vararg arrays: LongArray): LongArray {
    var totalLength = 0
    for (array in arrays) {
        totalLength += array.size
    }
    var all = LongArray(totalLength)
    var delta = 0
    for (array in arrays) {
        System.arraycopy(array, 0, all, delta, array.size)
        delta += array.size
    }
    LongArrayWrapper(all).sort()
    all = unique(all)
    for (array in arrays) {
        for (i in 0 until array.size) {
            array[i] = Arrays.binarySearch(all, array[i]).toLong()
        }
    }
    return all
}

fun partialSums(array: IntArray): LongArray {
    val result = LongArray(array.size + 1)
    for (i in 0 until array.size) {
        result[i + 1] = result[i] + array[i]
    }
    return result
}

fun orderBy(base: IntArray, vararg arrays: IntArray) {
    val order = order(base)
    order(order, base)
    for (array in arrays) {
        order(order, array)
    }
}

fun orderBy(base: IntArray, vararg arrays: CharArray) {
    val order = order(base)
    order(order, base)
    for (array in arrays) {
        order(order, array)
    }
}

fun orderBy(base: LongArray, vararg arrays: LongArray) {
    val order = order(base)
    order(order, base)
    for (array in arrays) {
        order(order, array)
    }
}

fun order(order: IntArray, array: IntArray) {
    val tempInt = IntArray(order.size)
    for (i in 0 until order.size) {
        tempInt[i] = array[order[i]]
    }
    System.arraycopy(tempInt, 0, array, 0, array.size)
}

fun order(order: IntArray, array: CharArray) {
    val tempChar = CharArray(order.size)
    for (i in 0 until order.size) {
        tempChar[i] = array[order[i]]
    }
    System.arraycopy(tempChar, 0, array, 0, array.size)
}

fun order(order: IntArray, array: LongArray) {
    val tempLong = LongArray(order.size)
    for (i in 0 until order.size) {
        tempLong[i] = array[order[i]]
    }
    System.arraycopy(tempLong, 0, array, 0, array.size)
}

fun asLong(array: IntArray): LongArray {
    val result = LongArray(array.size)
    for (i in 0 until array.size) {
        result[i] = array[i].toLong()
    }
    return result
}

fun merge(first: IntArray, second: IntArray): IntArray {
    val result = IntArray(first.size + second.size)
    var firstIndex = 0
    var secondIndex = 0
    var index = 0
    while (firstIndex < first.size && secondIndex < second.size) {
        if (first[firstIndex] < second[secondIndex]) {
            result[index++] = first[firstIndex++]
        } else {
            result[index++] = second[secondIndex++]
        }
    }
    System.arraycopy(first, firstIndex, result, index, first.size - firstIndex)
    System.arraycopy(second, secondIndex, result, index, second.size - secondIndex)
    return result
}

fun nextPermutation(array: IntArray): Boolean = IntArrayWrapper(array).nextPermutation()

fun compareBy(vararg arrays: IntArray): IntComparator = IntComparator { first, second ->
    var result = 0
    for (array in arrays) {
        if (array[first] != array[second]) {
            result = if (array[first] < array[second]) -1 else 1
            break
        }
    }
    result
}

fun maxPosition(array: LongArray): Int = LongArrayWrapper(array).maxIndex()

fun maxPosition(array: LongArray, from: Int, to: Int): Int = LongArrayWrapper(array).subList(from, to).maxIndex() + from

fun partialSums(array: Array<IntArray>): Array<LongArray> {
    val height = array.size
    val width = array[0].size
    val result = Array(height + 1) { LongArray(width + 1) }
    for (i in 1..height) {
        for (j in 1..width) {
            result[i][j] = result[i][j - 1] + result[i - 1][j] - result[i - 1][j - 1] + array[i - 1][j - 1]
        }
    }
    return result
}

fun partialSums(array: Array<LongArray>): Array<LongArray> {
    val height = array.size
    val width = array[0].size
    val result = Array(height + 1) { LongArray(width + 1) }
    for (i in 1..height) {
        for (j in 1..width) {
            result[i][j] = result[i][j - 1] + result[i - 1][j] - result[i - 1][j - 1] + array[i - 1][j - 1]
        }
    }
    return result
}

fun transpose(array: Array<IntArray>): Array<IntArray> {
    if (array.isEmpty()) {
        return Array(0) { IntArray(0) }
    }
    val result = Array(array[0].size) { IntArray(array.size) }
    for (i in 0 until array.size) {
        for (j in 0 until array[i].size) {
            result[j][i] = array[i][j]
        }
    }
    return result
}

fun getOddity(p: IntArray): Boolean {
    val tree = FenwickTree(p.size)
    var total = 0L
    for (i in p) {
        total += i - tree.get(0, i)
        tree.add(i, 1)
    }
    return total % 2 == 1L
}

