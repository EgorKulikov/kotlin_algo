package net.egork.string

/**
 * Palindromic tree (eertree) built online: one node per distinct nonempty palindromic substring.
 *
 * Node 0 is the root of odd palindromes (length -1, reported as 0), node 1 is the empty palindrome; real nodes
 * are numbered from 2 in order of first appearance, so a suffix link always points to a smaller index.
 * [push] is amortized O(alphabet) (children are stored as edge lists), memory O(n).
 */
class PalindromicTree(capacity: Int) {
    private var text = CharArray(maxOf(capacity, 1))
    private var textLength = 0
    private var len = IntArray(capacity + 2)
    private var link = IntArray(capacity + 2)
    private var count = IntArray(capacity + 2)
    private var firstEdge = IntArray(capacity + 2)
    // the edge leading to node v has index v - 2
    private var edgeChar = CharArray(capacity + 2)
    private var edgeNext = IntArray(capacity + 2)
    private var nodes = 2

    /** Node of the longest palindromic suffix of the current text (1 if the text is empty). */
    var last = 1
        private set

    constructor() : this(16)

    /** Builds the tree of the whole string. */
    constructor(s: CharSequence) : this(s.length) {
        for (i in 0 until s.length) {
            push(s[i])
        }
    }

    init {
        len[0] = -1
        firstEdge[0] = -1
        firstEdge[1] = -1
    }

    private fun child(node: Int, c: Char): Int {
        var e = firstEdge[node]
        while (e != -1) {
            if (edgeChar[e] == c) {
                return e + 2
            }
            e = edgeNext[e]
        }
        return -1
    }

    private fun extendable(start: Int, at: Int): Int {
        var node = start
        while (true) {
            val before = at - len[node] - 1
            if (before >= 0 && text[before] == text[at]) {
                return node
            }
            node = link[node]
        }
    }

    /** Appends a character; returns the node of the longest palindromic suffix of the new text. */
    fun push(c: Char): Int {
        val at = textLength
        if (at == text.size) {
            text = text.copyOf(at * 2)
        }
        text[textLength++] = c
        val parent = extendable(last, at)
        var node = child(parent, c)
        if (node == -1) {
            if (nodes == len.size) {
                val capacity = nodes * 2
                len = len.copyOf(capacity)
                link = link.copyOf(capacity)
                count = count.copyOf(capacity)
                firstEdge = firstEdge.copyOf(capacity)
                edgeChar = edgeChar.copyOf(capacity)
                edgeNext = edgeNext.copyOf(capacity)
            }
            node = nodes++
            link[node] = if (len[parent] == -1) 1 else child(extendable(link[parent], at), c)
            len[node] = len[parent] + 2
            count[node] = 0
            firstEdge[node] = -1
            edgeChar[node - 2] = c
            edgeNext[node - 2] = firstEdge[parent]
            firstEdge[parent] = node - 2
        }
        count[node]++
        last = node
        return node
    }

    /** Number of nodes including the two roots (nodes 0 and 1). */
    val nodeCount: Int get() = nodes

    /** Number of distinct nonempty palindromic substrings. */
    val distinctPalindromes: Int get() = nodes - 2

    /** Length of the palindrome of [node] (0 for both roots). */
    fun length(node: Int): Int = maxOf(len[node], 0)

    /** Suffix link: node of the longest proper palindromic suffix of [node]. */
    fun link(node: Int): Int = link[node]

    /** Node reached from [node] by adding [c] on both sides, or -1. From node 0 this is the single letter [c]. */
    fun next(node: Int, c: Char): Int = child(node, c)

    /** Number of occurrences in the text of the palindrome of every node (entries 0 and 1 are meaningless). O(n). */
    fun occurrences(): LongArray {
        val occ = LongArray(nodes)
        for (i in 0 until nodes) {
            occ[i] = count[i].toLong()
        }
        for (node in nodes - 1 downTo 2) {
            occ[link[node]] += occ[node]
        }
        return occ
    }
}
