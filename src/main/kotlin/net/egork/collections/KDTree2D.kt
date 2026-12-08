package net.egork.collections

import net.egork.generated.collections.comparator.IntComparator
import net.egork.misc.createOrder
import net.egork.misc.orderBy
import net.egork.misc.reversePermutation
import net.egork.misc.sort

class KDTree2D(x: IntArray, y: IntArray, startWeight: IntArray) {
    private val weight: IntArray
    private val x: IntArray = x.clone()
    private val y: IntArray = y.clone()
    private val at: IntArray
    private val maX: IntArray
    private val maY: IntArray
    private val miX: IntArray
    private val miY: IntArray

    init {
        val nodeCount = maxOf(1, Integer.highestOneBit(x.size) shl 2)
        weight = IntArray(nodeCount)
        maX = IntArray(nodeCount)
        maY = IntArray(nodeCount)
        miX = IntArray(nodeCount)
        miY = IntArray(nodeCount)
        val order = createOrder(x.size)
        init(0, 0, x.size - 1, true, startWeight, order)
        at = reversePermutation(order)
        orderBy(at.clone(), this.x, this.y)
    }

    private fun init(root: Int, from: Int, to: Int, byX: Boolean, startWeight: IntArray, order: IntArray) {
        if (from != to) {
            val x = this.x
            val y = this.y
            sort(order, from, to + 1, IntComparator { first, second ->
                if (byX) {
                    if (x[first] < x[second]) -1 else if (x[first] > x[second]) 1 else 0
                } else {
                    if (y[first] < y[second]) -1 else if (y[first] > y[second]) 1 else 0
                }
            })
            val middle = (from + to) shr 1
            init(2 * root + 1, from, middle, !byX, startWeight, order)
            init(2 * root + 2, middle + 1, to, !byX, startWeight, order)
            weight[root] = weight[2 * root + 1] + weight[2 * root + 2]
            miX[root] = minOf(miX[2 * root + 1], miX[2 * root + 2])
            maX[root] = maxOf(maX[2 * root + 1], maX[2 * root + 2])
            miY[root] = minOf(miY[2 * root + 1], miY[2 * root + 2])
            maY[root] = maxOf(maY[2 * root + 1], maY[2 * root + 2])
        } else {
            weight[root] = startWeight[order[from]]
            miX[root] = x[order[from]]
            maX[root] = miX[root]
            miY[root] = y[order[from]]
            maY[root] = miY[root]
        }
    }

    fun changeWeight(index: Int, newWeight: Int) {
        changeWeight(0, 0, x.size - 1, at[index], newWeight)
    }

    private fun changeWeight(root: Int, from: Int, to: Int, at: Int, newWeight: Int) {
        if (from > at || to < at) {
            return
        }
        if (from == to) {
            weight[root] = newWeight
        } else {
            val middle = (from + to) shr 1
            changeWeight(2 * root + 1, from, middle, at, newWeight)
            changeWeight(2 * root + 2, middle + 1, to, at, newWeight)
            weight[root] = weight[2 * root + 1] + weight[2 * root + 2]
        }
    }

    fun query(fX: Int, fY: Int, tX: Int, tY: Int): Int {
        return query(0, 0, x.size - 1, fX, fY, tX, tY)
    }

    private fun query(root: Int, from: Int, to: Int, fX: Int, fY: Int, tX: Int, tY: Int): Int {
        if (fX <= miX[root] && fY <= miY[root] && maX[root] <= tX && maY[root] <= tY) {
            return weight[root]
        }
        if (fX > maX[root] || fY > maY[root] || tX < miX[root] || tY < miY[root]) {
            return 0
        }
        val middle = (from + to) shr 1
        return query(2 * root + 1, from, middle, fX, fY, tX, tY) + query(2 * root + 2, middle + 1, to, fX, fY, tX, tY)
    }
}
