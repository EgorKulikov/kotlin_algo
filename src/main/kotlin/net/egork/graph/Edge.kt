package net.egork.graph

interface Edge {
    val source: Int

    val destination: Int

    val weight: Long

    val capacity: Long

    val flow: Long

    fun pushFlow(flow: Long)

    fun getFlag(bit: Int): Boolean

    fun setFlag(bit: Int)

    fun removeFlag(bit: Int)

    val transposedID: Int

    val transposedEdge: Edge?

    val reverseID: Int

    val reverseEdge: Edge?

    val id: Int

    fun remove()

    fun restore()
}
