package net.egork.graph

import java.util.Arrays

open class Graph(vertexCount: Int, edgeCapacity: Int) {
    var vertexCount: Int = vertexCount
        protected set
    var edgeCount: Int = 0
        protected set

    private var firstOutbound: IntArray = IntArray(vertexCount)
    private var firstInbound: IntArray? = null

    private var edges: Array<Edge?>? = null
    private var nextInbound: IntArray? = null
    private var nextOutbound: IntArray = IntArray(edgeCapacity)
    private var from: IntArray = IntArray(edgeCapacity)
    private var to: IntArray = IntArray(edgeCapacity)
    private var weight: LongArray? = null
    var capacity: LongArray? = null
    private var reverseEdge: IntArray? = null
    private var flags: IntArray = IntArray(edgeCapacity)

    init {
        Arrays.fill(firstOutbound, -1)
    }

    constructor(vertexCount: Int) : this(vertexCount, vertexCount)

    open fun addEdge(fromID: Int, toID: Int, weight: Long, capacity: Long, reverseEdge: Int): Int {
        ensureEdgeCapacity(edgeCount + 1)
        if (firstOutbound[fromID] != -1) {
            nextOutbound[edgeCount] = firstOutbound[fromID]
        } else {
            nextOutbound[edgeCount] = -1
        }
        firstOutbound[fromID] = edgeCount
        val firstInbound = this.firstInbound
        if (firstInbound != null) {
            val nextInbound = this.nextInbound!!
            if (firstInbound[toID] != -1) {
                nextInbound[edgeCount] = firstInbound[toID]
            } else {
                nextInbound[edgeCount] = -1
            }
            firstInbound[toID] = edgeCount
        }
        this.from[edgeCount] = fromID
        this.to[edgeCount] = toID
        if (capacity != 0L) {
            var capacities = this.capacity
            if (capacities == null) {
                capacities = LongArray(from.size)
                this.capacity = capacities
            }
            capacities[edgeCount] = capacity
        }
        if (weight != 0L) {
            var weights = this.weight
            if (weights == null) {
                weights = LongArray(from.size)
                this.weight = weights
            }
            weights[edgeCount] = weight
        }
        if (reverseEdge != -1) {
            var reverseEdges = this.reverseEdge
            if (reverseEdges == null) {
                reverseEdges = IntArray(from.size)
                Arrays.fill(reverseEdges, 0, edgeCount, -1)
                this.reverseEdge = reverseEdges
            }
            reverseEdges[edgeCount] = reverseEdge
        }
        val edges = this.edges
        if (edges != null) {
            edges[edgeCount] = createEdge(edgeCount)
        }
        return edgeCount++
    }

    protected fun createEdge(id: Int): GraphEdge {
        return GraphEdge(id)
    }

    fun addFlowWeightedEdge(from: Int, to: Int, weight: Long, capacity: Long): Int {
        if (capacity == 0L) {
            return addEdge(from, to, weight, 0, -1)
        } else {
            val lastEdgeCount = edgeCount
            addEdge(to, from, -weight, 0, lastEdgeCount + entriesPerEdge)
            return addEdge(from, to, weight, capacity, lastEdgeCount)
        }
    }

    protected open val entriesPerEdge: Int
        get() = 1

    fun addFlowEdge(from: Int, to: Int, capacity: Long): Int {
        return addFlowWeightedEdge(from, to, 0, capacity)
    }

    fun addWeightedEdge(from: Int, to: Int, weight: Long): Int {
        return addFlowWeightedEdge(from, to, weight, 0)
    }

    fun addSimpleEdge(from: Int, to: Int): Int {
        return addWeightedEdge(from, to, 0)
    }

    fun degrees(): IntArray {
        val degrees = IntArray(vertexCount)
        for (i in 0 until edgeCount) {
            degrees[from[i]]++
        }
        return degrees
    }

    protected val edgeCapacity: Int
        get() = from.size

    fun edge(id: Int): Edge {
        initEdges()
        return edges!![id]!!
    }

    fun firstOutbound(vertex: Int): Int {
        var id = firstOutbound[vertex]
        while (id != -1 && isRemoved(id)) {
            id = nextOutbound[id]
        }
        return id
    }

    fun nextOutbound(id: Int): Int {
        var current = nextOutbound[id]
        while (current != -1 && isRemoved(current)) {
            current = nextOutbound[current]
        }
        return current
    }

    fun firstInbound(vertex: Int): Int {
        initInbound()
        val nextInbound = this.nextInbound!!
        var id = firstInbound!![vertex]
        while (id != -1 && isRemoved(id)) {
            id = nextInbound[id]
        }
        return id
    }

    fun nextInbound(id: Int): Int {
        initInbound()
        val nextInbound = this.nextInbound!!
        var current = nextInbound[id]
        while (current != -1 && isRemoved(current)) {
            current = nextInbound[current]
        }
        return current
    }

    fun source(id: Int): Int {
        return from[id]
    }

    fun destination(id: Int): Int {
        return to[id]
    }

    fun weight(id: Int): Long {
        val weight = this.weight ?: return 0
        return weight[id]
    }

    fun capacity(id: Int): Long {
        val capacity = this.capacity ?: return 0
        return capacity[id]
    }

    fun flow(id: Int): Long {
        val reverseEdge = this.reverseEdge ?: return 0
        return capacity!![reverseEdge[id]]
    }

    fun pushFlow(id: Int, flow: Long) {
        if (flow == 0L) {
            return
        }
        if (flow > 0) {
            if (capacity(id) < flow) {
                throw IllegalArgumentException("Not enough capacity")
            }
        } else {
            if (flow(id) < -flow) {
                throw IllegalArgumentException("Not enough capacity")
            }
        }
        val capacity = this.capacity!!
        capacity[id] -= flow
        capacity[reverseEdge!![id]] += flow
    }

    open fun transposed(id: Int): Int {
        return -1
    }

    fun reverse(id: Int): Int {
        val reverseEdge = this.reverseEdge ?: return -1
        return reverseEdge[id]
    }

    fun addVertices(count: Int) {
        ensureVertexCapacity(vertexCount + count)
        Arrays.fill(firstOutbound, vertexCount, vertexCount + count, -1)
        val firstInbound = this.firstInbound
        if (firstInbound != null) {
            Arrays.fill(firstInbound, vertexCount, vertexCount + count, -1)
        }
        vertexCount += count
    }

    protected fun initEdges() {
        if (edges == null) {
            val edges = arrayOfNulls<Edge>(from.size)
            for (i in 0 until edgeCount) {
                edges[i] = createEdge(i)
            }
            this.edges = edges
        }
    }

    fun removeVertex(vertex: Int) {
        var id = firstOutbound[vertex]
        while (id != -1) {
            removeEdge(id)
            id = nextOutbound[id]
        }
        initInbound()
        val nextInbound = this.nextInbound!!
        id = firstInbound!![vertex]
        while (id != -1) {
            removeEdge(id)
            id = nextInbound[id]
        }
    }

    private fun initInbound() {
        if (firstInbound == null) {
            val firstInbound = IntArray(firstOutbound.size)
            Arrays.fill(firstInbound, 0, vertexCount, -1)
            val nextInbound = IntArray(from.size)
            for (i in 0 until edgeCount) {
                nextInbound[i] = firstInbound[to[i]]
                firstInbound[to[i]] = i
            }
            this.firstInbound = firstInbound
            this.nextInbound = nextInbound
        }
    }

    fun flag(id: Int, bit: Int): Boolean {
        return ((flags[id] shr bit) and 1) != 0
    }

    fun setFlag(id: Int, bit: Int) {
        flags[id] = flags[id] or (1 shl bit)
    }

    fun removeFlag(id: Int, bit: Int) {
        flags[id] = flags[id] and (-1 - (1 shl bit))
    }

    fun removeEdge(id: Int) {
        setFlag(id, REMOVED_BIT)
    }

    fun restoreEdge(id: Int) {
        removeFlag(id, REMOVED_BIT)
    }

    fun isRemoved(id: Int): Boolean {
        return flag(id, REMOVED_BIT)
    }

    fun outbound(id: Int): MutableIterable<Edge> {
        initEdges()
        return object : MutableIterable<Edge> {
            override fun iterator(): MutableIterator<Edge> {
                return EdgeIterator(id, firstOutbound, nextOutbound)
            }
        }
    }

    fun inbound(id: Int): MutableIterable<Edge> {
        initEdges()
        initInbound()
        return object : MutableIterable<Edge> {
            override fun iterator(): MutableIterator<Edge> {
                return EdgeIterator(id, firstInbound!!, nextInbound!!)
            }
        }
    }

    protected open fun ensureEdgeCapacity(size: Int) {
        if (from.size < size) {
            val newSize = maxOf(size, 2 * from.size)
            val edges = this.edges
            if (edges != null) {
                this.edges = edges.copyOf(newSize)
            }
            from = resize(from, newSize)
            to = resize(to, newSize)
            nextOutbound = resize(nextOutbound, newSize)
            val nextInbound = this.nextInbound
            if (nextInbound != null) {
                this.nextInbound = resize(nextInbound, newSize)
            }
            val weight = this.weight
            if (weight != null) {
                this.weight = resize(weight, newSize)
            }
            val capacity = this.capacity
            if (capacity != null) {
                this.capacity = resize(capacity, newSize)
            }
            val reverseEdge = this.reverseEdge
            if (reverseEdge != null) {
                this.reverseEdge = resize(reverseEdge, newSize)
            }
            flags = resize(flags, newSize)
        }
    }

    private fun ensureVertexCapacity(size: Int) {
        if (firstOutbound.size < size) {
            val newSize = maxOf(size, 2 * firstOutbound.size)
            firstOutbound = resize(firstOutbound, newSize)
            val firstInbound = this.firstInbound
            if (firstInbound != null) {
                this.firstInbound = resize(firstInbound, newSize)
            }
        }
    }

    protected fun resize(array: IntArray, size: Int): IntArray {
        val newArray = IntArray(size)
        System.arraycopy(array, 0, newArray, 0, array.size)
        return newArray
    }

    private fun resize(array: LongArray, size: Int): LongArray {
        val newArray = LongArray(size)
        System.arraycopy(array, 0, newArray, 0, array.size)
        return newArray
    }

    val isSparse: Boolean
        get() = vertexCount == 0 || edgeCount * 20 / vertexCount <= vertexCount

    protected inner class GraphEdge(override val id: Int) : Edge {
        override val source: Int
            get() = this@Graph.source(id)

        override val destination: Int
            get() = this@Graph.destination(id)

        override val weight: Long
            get() = this@Graph.weight(id)

        override val capacity: Long
            get() = this@Graph.capacity(id)

        override val flow: Long
            get() = this@Graph.flow(id)

        override fun pushFlow(flow: Long) {
            this@Graph.pushFlow(id, flow)
        }

        override fun getFlag(bit: Int): Boolean {
            return flag(id, bit)
        }

        override fun setFlag(bit: Int) {
            this@Graph.setFlag(id, bit)
        }

        override fun removeFlag(bit: Int) {
            this@Graph.removeFlag(id, bit)
        }

        override val transposedID: Int
            get() = this@Graph.transposed(id)

        override val transposedEdge: Edge?
            get() {
                val reverseID = transposedID
                if (reverseID == -1) {
                    return null
                }
                initEdges()
                return edge(reverseID)
            }

        override val reverseID: Int
            get() = this@Graph.reverse(id)

        override val reverseEdge: Edge?
            get() {
                val reverseID = reverseID
                if (reverseID == -1) {
                    return null
                }
                initEdges()
                return edge(reverseID)
            }

        override fun remove() {
            removeEdge(id)
        }

        override fun restore() {
            restoreEdge(id)
        }
    }

    inner class EdgeIterator(id: Int, first: IntArray, private val next: IntArray) : MutableIterator<Edge> {
        private var edgeID: Int = nextEdge(first[id])
        private var lastID = -1

        private fun nextEdge(id: Int): Int {
            var current = id
            while (current != -1 && isRemoved(current)) {
                current = next[current]
            }
            return current
        }

        override fun hasNext(): Boolean {
            return edgeID != -1
        }

        override fun next(): Edge {
            if (edgeID == -1) {
                throw NoSuchElementException()
            }
            lastID = edgeID
            edgeID = nextEdge(next[lastID])
            return edges!![lastID]!!
        }

        override fun remove() {
            if (lastID == -1) {
                throw IllegalStateException()
            }
            removeEdge(lastID)
            lastID = -1
        }
    }

    companion object {
        const val REMOVED_BIT = 0

        fun createGraph(vertexCount: Int, from: IntArray, to: IntArray): Graph {
            val graph = Graph(vertexCount, from.size)
            for (i in from.indices) {
                graph.addSimpleEdge(from[i], to[i])
            }
            return graph
        }

        fun createWeightedGraph(vertexCount: Int, from: IntArray, to: IntArray, weight: LongArray): Graph {
            val graph = Graph(vertexCount, from.size)
            for (i in from.indices) {
                graph.addWeightedEdge(from[i], to[i], weight[i])
            }
            return graph
        }

        fun createFlowGraph(vertexCount: Int, from: IntArray, to: IntArray, capacity: LongArray): Graph {
            val graph = Graph(vertexCount, from.size * 2)
            for (i in from.indices) {
                graph.addFlowEdge(from[i], to[i], capacity[i])
            }
            return graph
        }

        fun createFlowWeightedGraph(
            vertexCount: Int, from: IntArray, to: IntArray, weight: LongArray, capacity: LongArray
        ): Graph {
            val graph = Graph(vertexCount, from.size * 2)
            for (i in from.indices) {
                graph.addFlowWeightedEdge(from[i], to[i], weight[i], capacity[i])
            }
            return graph
        }

        fun createTree(parent: IntArray): Graph {
            val graph = Graph(parent.size + 1, parent.size)
            for (i in parent.indices) {
                graph.addSimpleEdge(parent[i], i + 1)
            }
            return graph
        }
    }
}
