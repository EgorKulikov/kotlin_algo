package net.egork.generated.collections.list

import net.egork.generated.collections.comparator.CharComparator
import net.egork.generated.collections.comparator.DoubleComparator
import net.egork.generated.collections.comparator.IntComparator
import net.egork.generated.collections.comparator.LongComparator

private const val SORTER_INSERTION_THRESHOLD = 16

fun sort(list: DoubleList, comparator: DoubleComparator) {
    sorterQuickSort(list, 0, list.size - 1, ((list.size.takeHighestOneBit() - 1).countOneBits() * 5) shr 1,
        comparator)
}

private fun sorterQuickSort(list: DoubleList, from: Int, to: Int, remaining: Int, comparator: DoubleComparator) {
    if (to - from < SORTER_INSERTION_THRESHOLD) {
        sorterInsertionSort(list, from, to, comparator)
        return
    }
    if (remaining == 0) {
        sorterHeapSort(list, from, to, comparator)
        return
    }
    val pivotIndex = (from + to) shr 1
    val pivot = list.get(pivotIndex)
    list.swap(pivotIndex, to)
    var storeIndex = from
    var equalIndex = to
    var i = from
    while (i < equalIndex) {
        val value = comparator.compare(list.get(i), pivot)
        if (value < 0) {
            list.swap(storeIndex++, i)
        } else if (value == 0) {
            list.swap(--equalIndex, i--)
        }
        i++
    }
    sorterQuickSort(list, from, storeIndex - 1, remaining - 1, comparator)
    for (k in equalIndex..to) {
        list.swap(storeIndex++, k)
    }
    sorterQuickSort(list, storeIndex, to, remaining - 1, comparator)
}

private fun sorterHeapSort(list: DoubleList, from: Int, to: Int, comparator: DoubleComparator) {
    for (i in ((to + from - 1) shr 1) downTo from) {
        sorterSiftDown(list, i, to, comparator, from)
    }
    for (i in to downTo from + 1) {
        list.swap(from, i)
        sorterSiftDown(list, from, i - 1, comparator, from)
    }
}

private fun sorterSiftDown(list: DoubleList, start: Int, end: Int, comparator: DoubleComparator, delta: Int) {
    var at = start
    val value = list.get(at)
    while (true) {
        var child = ((at - delta) shl 1) + 1 + delta
        if (child > end) {
            return
        }
        var childValue = list.get(child)
        if (child + 1 <= end) {
            val otherValue = list.get(child + 1)
            if (comparator.compare(otherValue, childValue) > 0) {
                child++
                childValue = otherValue
            }
        }
        if (comparator.compare(value, childValue) >= 0) {
            return
        }
        list.swap(at, child)
        at = child
    }
}

private fun sorterInsertionSort(list: DoubleList, from: Int, to: Int, comparator: DoubleComparator) {
    for (i in from + 1..to) {
        val value = list.get(i)
        for (j in i - 1 downTo from) {
            if (comparator.compare(list.get(j), value) <= 0) {
                break
            }
            list.swap(j, j + 1)
        }
    }
}

fun sort(list: IntList, comparator: IntComparator) {
    sorterQuickSort(list, 0, list.size - 1, ((list.size.takeHighestOneBit() - 1).countOneBits() * 5) shr 1,
        comparator)
}

private fun sorterQuickSort(list: IntList, from: Int, to: Int, remaining: Int, comparator: IntComparator) {
    if (to - from < SORTER_INSERTION_THRESHOLD) {
        sorterInsertionSort(list, from, to, comparator)
        return
    }
    if (remaining == 0) {
        sorterHeapSort(list, from, to, comparator)
        return
    }
    val pivotIndex = (from + to) shr 1
    val pivot = list.get(pivotIndex)
    list.swap(pivotIndex, to)
    var storeIndex = from
    var equalIndex = to
    var i = from
    while (i < equalIndex) {
        val value = comparator.compare(list.get(i), pivot)
        if (value < 0) {
            list.swap(storeIndex++, i)
        } else if (value == 0) {
            list.swap(--equalIndex, i--)
        }
        i++
    }
    sorterQuickSort(list, from, storeIndex - 1, remaining - 1, comparator)
    for (k in equalIndex..to) {
        list.swap(storeIndex++, k)
    }
    sorterQuickSort(list, storeIndex, to, remaining - 1, comparator)
}

private fun sorterHeapSort(list: IntList, from: Int, to: Int, comparator: IntComparator) {
    for (i in ((to + from - 1) shr 1) downTo from) {
        sorterSiftDown(list, i, to, comparator, from)
    }
    for (i in to downTo from + 1) {
        list.swap(from, i)
        sorterSiftDown(list, from, i - 1, comparator, from)
    }
}

private fun sorterSiftDown(list: IntList, start: Int, end: Int, comparator: IntComparator, delta: Int) {
    var at = start
    val value = list.get(at)
    while (true) {
        var child = ((at - delta) shl 1) + 1 + delta
        if (child > end) {
            return
        }
        var childValue = list.get(child)
        if (child + 1 <= end) {
            val otherValue = list.get(child + 1)
            if (comparator.compare(otherValue, childValue) > 0) {
                child++
                childValue = otherValue
            }
        }
        if (comparator.compare(value, childValue) >= 0) {
            return
        }
        list.swap(at, child)
        at = child
    }
}

private fun sorterInsertionSort(list: IntList, from: Int, to: Int, comparator: IntComparator) {
    for (i in from + 1..to) {
        val value = list.get(i)
        for (j in i - 1 downTo from) {
            if (comparator.compare(list.get(j), value) <= 0) {
                break
            }
            list.swap(j, j + 1)
        }
    }
}

fun sort(list: LongList, comparator: LongComparator) {
    sorterQuickSort(list, 0, list.size - 1, ((list.size.takeHighestOneBit() - 1).countOneBits() * 5) shr 1,
        comparator)
}

private fun sorterQuickSort(list: LongList, from: Int, to: Int, remaining: Int, comparator: LongComparator) {
    if (to - from < SORTER_INSERTION_THRESHOLD) {
        sorterInsertionSort(list, from, to, comparator)
        return
    }
    if (remaining == 0) {
        sorterHeapSort(list, from, to, comparator)
        return
    }
    val pivotIndex = (from + to) shr 1
    val pivot = list.get(pivotIndex)
    list.swap(pivotIndex, to)
    var storeIndex = from
    var equalIndex = to
    var i = from
    while (i < equalIndex) {
        val value = comparator.compare(list.get(i), pivot)
        if (value < 0) {
            list.swap(storeIndex++, i)
        } else if (value == 0) {
            list.swap(--equalIndex, i--)
        }
        i++
    }
    sorterQuickSort(list, from, storeIndex - 1, remaining - 1, comparator)
    for (k in equalIndex..to) {
        list.swap(storeIndex++, k)
    }
    sorterQuickSort(list, storeIndex, to, remaining - 1, comparator)
}

private fun sorterHeapSort(list: LongList, from: Int, to: Int, comparator: LongComparator) {
    for (i in ((to + from - 1) shr 1) downTo from) {
        sorterSiftDown(list, i, to, comparator, from)
    }
    for (i in to downTo from + 1) {
        list.swap(from, i)
        sorterSiftDown(list, from, i - 1, comparator, from)
    }
}

private fun sorterSiftDown(list: LongList, start: Int, end: Int, comparator: LongComparator, delta: Int) {
    var at = start
    val value = list.get(at)
    while (true) {
        var child = ((at - delta) shl 1) + 1 + delta
        if (child > end) {
            return
        }
        var childValue = list.get(child)
        if (child + 1 <= end) {
            val otherValue = list.get(child + 1)
            if (comparator.compare(otherValue, childValue) > 0) {
                child++
                childValue = otherValue
            }
        }
        if (comparator.compare(value, childValue) >= 0) {
            return
        }
        list.swap(at, child)
        at = child
    }
}

private fun sorterInsertionSort(list: LongList, from: Int, to: Int, comparator: LongComparator) {
    for (i in from + 1..to) {
        val value = list.get(i)
        for (j in i - 1 downTo from) {
            if (comparator.compare(list.get(j), value) <= 0) {
                break
            }
            list.swap(j, j + 1)
        }
    }
}

fun sort(list: CharList, comparator: CharComparator) {
    sorterQuickSort(list, 0, list.size - 1, ((list.size.takeHighestOneBit() - 1).countOneBits() * 5) shr 1,
        comparator)
}

private fun sorterQuickSort(list: CharList, from: Int, to: Int, remaining: Int, comparator: CharComparator) {
    if (to - from < SORTER_INSERTION_THRESHOLD) {
        sorterInsertionSort(list, from, to, comparator)
        return
    }
    if (remaining == 0) {
        sorterHeapSort(list, from, to, comparator)
        return
    }
    val pivotIndex = (from + to) shr 1
    val pivot = list.get(pivotIndex)
    list.swap(pivotIndex, to)
    var storeIndex = from
    var equalIndex = to
    var i = from
    while (i < equalIndex) {
        val value = comparator.compare(list.get(i), pivot)
        if (value < 0) {
            list.swap(storeIndex++, i)
        } else if (value == 0) {
            list.swap(--equalIndex, i--)
        }
        i++
    }
    sorterQuickSort(list, from, storeIndex - 1, remaining - 1, comparator)
    for (k in equalIndex..to) {
        list.swap(storeIndex++, k)
    }
    sorterQuickSort(list, storeIndex, to, remaining - 1, comparator)
}

private fun sorterHeapSort(list: CharList, from: Int, to: Int, comparator: CharComparator) {
    for (i in ((to + from - 1) shr 1) downTo from) {
        sorterSiftDown(list, i, to, comparator, from)
    }
    for (i in to downTo from + 1) {
        list.swap(from, i)
        sorterSiftDown(list, from, i - 1, comparator, from)
    }
}

private fun sorterSiftDown(list: CharList, start: Int, end: Int, comparator: CharComparator, delta: Int) {
    var at = start
    val value = list.get(at)
    while (true) {
        var child = ((at - delta) shl 1) + 1 + delta
        if (child > end) {
            return
        }
        var childValue = list.get(child)
        if (child + 1 <= end) {
            val otherValue = list.get(child + 1)
            if (comparator.compare(otherValue, childValue) > 0) {
                child++
                childValue = otherValue
            }
        }
        if (comparator.compare(value, childValue) >= 0) {
            return
        }
        list.swap(at, child)
        at = child
    }
}

private fun sorterInsertionSort(list: CharList, from: Int, to: Int, comparator: CharComparator) {
    for (i in from + 1..to) {
        val value = list.get(i)
        for (j in i - 1 downTo from) {
            if (comparator.compare(list.get(j), value) <= 0) {
                break
            }
            list.swap(j, j + 1)
        }
    }
}
