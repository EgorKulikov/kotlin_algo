package net.egork.misc

/**
 * Memoized recursive functions. The function body is a lambda with the memoization object as receiver, so it
 * recurses through [call] (or by invoking `this`); every distinct argument tuple is computed once.
 *
 * `MemoizationNd` keeps results in an array indexed by N arguments from `0 until dK`; `MemoizationN` keeps
 * them in a hash map and takes arguments of any type with proper `equals`/`hashCode`. Results are stored
 * boxed. Recursion depth is the depth of the dependency chain, so deep chains need a thread with a large
 * stack.
 *
 * ```
 * val ways = Memoization2d<Long>(n + 1, m + 1) { i, j ->
 *     if (i == 0 || j == 0) 1L else call(i - 1, j) + call(i, j - 1)
 * }
 * out.printLine(ways(n, m))
 * ```
 */
private object MemoizationUnset

/** Memoization over `1` Int arguments, argument k ranging over `0 until dk`. */
class Memoization1d<T>(d1: Int, private val function: Memoization1d<T>.(Int) -> T) {
    private val results = arrayOfNulls<Any?>(d1).also { it.fill(MemoizationUnset) }

    fun call(a: Int): T {
        val index = a
        val stored = results[index]
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a)
        results[index] = result
        return result
    }

    operator fun invoke(a: Int): T = call(a)
}

/** Memoization over `2` Int arguments, argument k ranging over `0 until dk`. */
class Memoization2d<T>(private val d1: Int, private val d2: Int, private val function: Memoization2d<T>.(Int, Int) -> T) {
    private val results = arrayOfNulls<Any?>(d1 * d2).also { it.fill(MemoizationUnset) }

    fun call(a: Int, b: Int): T {
        if (b < 0 || b >= d2) {
            throw IndexOutOfBoundsException("Memoization2d argument out of range")
        }
        val index = (a) * d2 + b
        val stored = results[index]
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b)
        results[index] = result
        return result
    }

    operator fun invoke(a: Int, b: Int): T = call(a, b)
}

/** Memoization over `3` Int arguments, argument k ranging over `0 until dk`. */
class Memoization3d<T>(private val d1: Int, private val d2: Int, private val d3: Int, private val function: Memoization3d<T>.(Int, Int, Int) -> T) {
    private val results = arrayOfNulls<Any?>(d1 * d2 * d3).also { it.fill(MemoizationUnset) }

    fun call(a: Int, b: Int, c: Int): T {
        if (b < 0 || b >= d2 || c < 0 || c >= d3) {
            throw IndexOutOfBoundsException("Memoization3d argument out of range")
        }
        val index = ((a) * d2 + b) * d3 + c
        val stored = results[index]
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b, c)
        results[index] = result
        return result
    }

    operator fun invoke(a: Int, b: Int, c: Int): T = call(a, b, c)
}

/** Memoization over `4` Int arguments, argument k ranging over `0 until dk`. */
class Memoization4d<T>(private val d1: Int, private val d2: Int, private val d3: Int, private val d4: Int, private val function: Memoization4d<T>.(Int, Int, Int, Int) -> T) {
    private val results = arrayOfNulls<Any?>(d1 * d2 * d3 * d4).also { it.fill(MemoizationUnset) }

    fun call(a: Int, b: Int, c: Int, d: Int): T {
        if (b < 0 || b >= d2 || c < 0 || c >= d3 || d < 0 || d >= d4) {
            throw IndexOutOfBoundsException("Memoization4d argument out of range")
        }
        val index = (((a) * d2 + b) * d3 + c) * d4 + d
        val stored = results[index]
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b, c, d)
        results[index] = result
        return result
    }

    operator fun invoke(a: Int, b: Int, c: Int, d: Int): T = call(a, b, c, d)
}

/** Memoization over `5` Int arguments, argument k ranging over `0 until dk`. */
class Memoization5d<T>(private val d1: Int, private val d2: Int, private val d3: Int, private val d4: Int, private val d5: Int, private val function: Memoization5d<T>.(Int, Int, Int, Int, Int) -> T) {
    private val results = arrayOfNulls<Any?>(d1 * d2 * d3 * d4 * d5).also { it.fill(MemoizationUnset) }

    fun call(a: Int, b: Int, c: Int, d: Int, e: Int): T {
        if (b < 0 || b >= d2 || c < 0 || c >= d3 || d < 0 || d >= d4 || e < 0 || e >= d5) {
            throw IndexOutOfBoundsException("Memoization5d argument out of range")
        }
        val index = ((((a) * d2 + b) * d3 + c) * d4 + d) * d5 + e
        val stored = results[index]
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b, c, d, e)
        results[index] = result
        return result
    }

    operator fun invoke(a: Int, b: Int, c: Int, d: Int, e: Int): T = call(a, b, c, d, e)
}

/** Memoization over 1 argument of any hashable type. */
class Memoization<A, T>(private val function: Memoization<A, T>.(A) -> T) {
    private val results = HashMap<Any?, Any?>()

    fun call(a: A): T {
        val key: Any? = a
        val stored = results.getOrDefault(key, MemoizationUnset)
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a)
        results[key] = result
        return result
    }

    operator fun invoke(a: A): T = call(a)
}

/** Memoization over 2 arguments of any hashable type. */
class Memoization2<A1, A2, T>(private val function: Memoization2<A1, A2, T>.(A1, A2) -> T) {
    private val results = HashMap<Any?, Any?>()

    fun call(a: A1, b: A2): T {
        val key: Any? = Pair(a, b)
        val stored = results.getOrDefault(key, MemoizationUnset)
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b)
        results[key] = result
        return result
    }

    operator fun invoke(a: A1, b: A2): T = call(a, b)
}

/** Memoization over 3 arguments of any hashable type. */
class Memoization3<A1, A2, A3, T>(private val function: Memoization3<A1, A2, A3, T>.(A1, A2, A3) -> T) {
    private val results = HashMap<Any?, Any?>()

    fun call(a: A1, b: A2, c: A3): T {
        val key: Any? = Triple(a, b, c)
        val stored = results.getOrDefault(key, MemoizationUnset)
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b, c)
        results[key] = result
        return result
    }

    operator fun invoke(a: A1, b: A2, c: A3): T = call(a, b, c)
}

/** Memoization over 4 arguments of any hashable type. */
class Memoization4<A1, A2, A3, A4, T>(private val function: Memoization4<A1, A2, A3, A4, T>.(A1, A2, A3, A4) -> T) {
    private val results = HashMap<Any?, Any?>()

    fun call(a: A1, b: A2, c: A3, d: A4): T {
        val key: Any? = listOf(a, b, c, d)
        val stored = results.getOrDefault(key, MemoizationUnset)
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b, c, d)
        results[key] = result
        return result
    }

    operator fun invoke(a: A1, b: A2, c: A3, d: A4): T = call(a, b, c, d)
}

/** Memoization over 5 arguments of any hashable type. */
class Memoization5<A1, A2, A3, A4, A5, T>(private val function: Memoization5<A1, A2, A3, A4, A5, T>.(A1, A2, A3, A4, A5) -> T) {
    private val results = HashMap<Any?, Any?>()

    fun call(a: A1, b: A2, c: A3, d: A4, e: A5): T {
        val key: Any? = listOf(a, b, c, d, e)
        val stored = results.getOrDefault(key, MemoizationUnset)
        if (stored !== MemoizationUnset) {
            @Suppress("UNCHECKED_CAST")
            return stored as T
        }
        val result = function(a, b, c, d, e)
        results[key] = result
        return result
    }

    operator fun invoke(a: A1, b: A2, c: A3, d: A4, e: A5): T = call(a, b, c, d, e)
}
