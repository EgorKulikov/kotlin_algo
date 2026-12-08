package net.egork.string

class Trie {
    val root = Node()

    fun add(word: CharSequence) {
        var current = root
        val length = word.length
        for (i in 0 until length) {
            val letter = word[i].code
            var next = current.links[letter]
            if (next == null) {
                next = Node()
                current.links[letter] = next
            }
            current = next
        }
        current.leaf = true
    }

    fun getVisitor(): Visitor {
        return Visitor()
    }

    inner class Visitor internal constructor() {
        private var node: Node? = root

        fun accept(letter: Char): Boolean {
            val current = node ?: return false
            val next = current.links[letter.code]
            node = next
            if (next == null) {
                return false
            }
            if (next.leaf) {
                node = root
            }
            return true
        }

        val isAtRoot: Boolean get() {
            return node === root
        }
    }

    class Node {
        val links: Array<Node?> = arrayOfNulls(128)
        var leaf = false
    }
}
