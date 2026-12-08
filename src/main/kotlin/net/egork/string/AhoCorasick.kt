package net.egork.string

import java.util.Arrays

/**
 * Aho–Corasick automaton over the alphabet `[base, base + alphabetSize)`.
 *
 * Usage: [add] every word, call [build] once, then walk a text with [advance] starting from node 0 (the root).
 * Nodes are numbered from 0 in order of creation. After [build] the transition table is total (missing trie
 * edges are replaced by the automaton transitions).
 * Memory O(nodes * alphabetSize), [add] is O(|word|), [build] is O(nodes * alphabetSize).
 */
class AhoCorasick(private val alphabetSize: Int, private val base: Char) {
    private var next = IntArray(alphabetSize * 16)
    private var link = IntArray(16)
    private var terminalLink = IntArray(16)
    private var length = IntArray(16)
    private var ownWords = IntArray(16)
    private var matches = IntArray(16)
    private var wordNodes = IntArray(16)
    /**
     * Nodes in BFS order (root first); the suffix link of a node always precedes it. Iterate backwards to push
     * values accumulated during a text walk up the suffix links. The returned array must not be modified.
     */
    var order = IntArray(0)
        private set
    private var nodeCount = 1

    /** Lowercase Latin letters. */
    constructor() : this(26, 'a')

    init {
        Arrays.fill(next, -1)
    }

    /** Adds a word (may be empty, may repeat) and returns its id: 0, 1, ... in order of addition. Only before [build]. */
    fun add(word: CharSequence): Int {
        var node = 0
        for (i in 0 until word.length) {
            val at = node * alphabetSize + (word[i] - base)
            if (next[at] == -1) {
                if (nodeCount == link.size) {
                    val capacity = nodeCount * 2
                    val oldSize = next.size
                    next = next.copyOf(capacity * alphabetSize)
                    Arrays.fill(next, oldSize, next.size, -1)
                    link = link.copyOf(capacity)
                    terminalLink = terminalLink.copyOf(capacity)
                    length = length.copyOf(capacity)
                    ownWords = ownWords.copyOf(capacity)
                    matches = matches.copyOf(capacity)
                }
                length[nodeCount] = length[node] + 1
                next[at] = nodeCount++
            }
            node = next[at]
        }
        ownWords[node]++
        if (wordCount == wordNodes.size) {
            wordNodes = wordNodes.copyOf(wordCount * 2)
        }
        wordNodes[wordCount] = node
        return wordCount++
    }

    /** Computes suffix links, terminal links, match counts and completes the transition table. */
    fun build() {
        val k = alphabetSize
        order = IntArray(nodeCount)
        var tail = 1
        link[0] = 0
        terminalLink[0] = -1
        matches[0] = ownWords[0]
        for (c in 0 until k) {
            val to = next[c]
            if (to == -1) {
                next[c] = 0
            } else {
                link[to] = 0
                order[tail++] = to
            }
        }
        var head = 1
        while (head < tail) {
            val node = order[head++]
            val suffix = link[node]
            terminalLink[node] = if (ownWords[suffix] > 0) suffix else terminalLink[suffix]
            matches[node] = ownWords[node] + matches[suffix]
            val nodeBase = node * k
            val suffixBase = suffix * k
            for (c in 0 until k) {
                val to = next[nodeBase + c]
                if (to == -1) {
                    next[nodeBase + c] = next[suffixBase + c]
                } else {
                    link[to] = next[suffixBase + c]
                    order[tail++] = to
                }
            }
        }
    }

    /** Number of nodes including the root. */
    val size: Int get() = nodeCount

    /** Number of added words. */
    var wordCount = 0
        private set

    /** Transition from [node] by character [c]. Before [build]: the trie edge or -1. */
    fun advance(node: Int, c: Char): Int = next[node * alphabetSize + (c - base)]

    /** Transition from [node] by the letter with 0-based index [letter]. Before [build]: the trie edge or -1. */
    fun next(node: Int, letter: Int): Int = next[node * alphabetSize + letter]

    /** Suffix link: node of the longest proper suffix of [node]'s string that is in the trie (root for the root). */
    fun link(node: Int): Int = link[node]

    /** Nearest node on the suffix link path of [node] (excluding [node]) where a word ends, or -1. */
    fun terminalLink(node: Int): Int = terminalLink[node]

    /** Whether some word ends exactly at [node]. */
    fun isTerminal(node: Int): Boolean = ownWords[node] > 0

    /** Number of words (with multiplicity) that are suffixes of [node]'s string, i.e. occurrences ending here. */
    fun matchCount(node: Int): Int = matches[node]

    /** Length of [node]'s string (depth in the trie). */
    fun length(node: Int): Int = length[node]

    /** Node at which the word with the given id ends. */
    fun wordNode(id: Int): Int = wordNodes[id]
}
