package net.egork.misc

/**
 * Recursive descent evaluator of infix expressions with parentheses, left-associative binary operators with
 * priorities and prefix unary operators; every operator is a single ASCII character.
 *
 * [parseAtom] converts an operand (trimmed text between operators/parentheses, e.g. a number) to a value.
 * A higher priority binds tighter; unary operators bind tighter than any binary one. A character may be both
 * unary and binary (`-`). Spaces are skipped. The expression must be well formed. O(length * priorities).
 */
class ExpressionParser<T>(private val parseAtom: (CharSequence) -> T) {
    private var maxPriority = 0
    private val binaryPriority = IntArray(128) { -1 }
    private val binaryOps = arrayOfNulls<(T, T) -> T>(128)
    private val unaryOps = arrayOfNulls<(T) -> T>(128)
    private var pos = 0

    /** Registers binary operator [op] with the given priority (0 is the loosest). */
    fun addBinaryOp(priority: Int, op: Char, f: (T, T) -> T) {
        maxPriority = maxOf(maxPriority, priority + 1)
        binaryPriority[op.code] = priority
        binaryOps[op.code] = f
    }

    /** Registers prefix unary operator [op]. */
    fun addUnaryOp(op: Char, f: (T) -> T) {
        unaryOps[op.code] = f
    }

    /** Evaluates the expression. */
    fun parse(s: CharSequence): T {
        pos = 0
        return parseExpression(0, s)
    }

    private fun parseExpression(priority: Int, s: CharSequence): T {
        if (priority == maxPriority) {
            return parseUnary(s)
        }
        var result = parseExpression(priority + 1, s)
        while (true) {
            while (pos < s.length && s[pos] == ' ') {
                pos++
            }
            if (pos == s.length) {
                return result
            }
            val c = s[pos].code
            if (c >= 128 || binaryPriority[c] != priority) {
                return result
            }
            pos++
            val other = parseExpression(priority + 1, s)
            result = binaryOps[c]!!(result, other)
        }
    }

    private fun parseUnary(s: CharSequence): T {
        while (s[pos] == ' ') {
            pos++
        }
        val c = s[pos].code
        if (c < 128) {
            val op = unaryOps[c]
            if (op != null) {
                pos++
                return op(parseUnary(s))
            }
        }
        if (s[pos] == '(') {
            pos++
            val result = parseExpression(0, s)
            pos++
            return result
        }
        val start = pos
        while (pos < s.length && s[pos] != ')' && (s[pos].code >= 128 || binaryPriority[s[pos].code] == -1)) {
            pos++
        }
        var end = pos
        while (end > start && s[end - 1] == ' ') {
            end--
        }
        return parseAtom(s.subSequence(start, end))
    }
}
