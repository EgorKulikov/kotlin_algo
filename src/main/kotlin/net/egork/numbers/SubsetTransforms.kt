package net.egork.numbers

// Transforms over the subset lattice (arrays indexed by bitmask, length a power of two) and the divisibility
// lattice (arrays indexed by 1 until size, index 0 is ignored), with the convolutions they diagonalise.
// LongArray versions use plain (wrapping) Long arithmetic, ModIntArray versions the current modulus.

/** In place `a[mask] = sum of a[sub]` over all submasks `sub` of `mask`. O(n log n), n = a.size = 2^k. */
fun subsetZeta(a: LongArray) {
    val n = a.size
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                a[mask] += a[mask xor bit]
            }
        }
        bit = bit shl 1
    }
}

/** Inverse of [subsetZeta]. O(n log n). */
fun subsetMobius(a: LongArray) {
    val n = a.size
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                a[mask] -= a[mask xor bit]
            }
        }
        bit = bit shl 1
    }
}

/** In place `a[mask] = sum of a[sup]` over all supermasks `sup` of `mask`. O(n log n), n = a.size = 2^k. */
fun supersetZeta(a: LongArray) {
    val n = a.size
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                a[mask xor bit] += a[mask]
            }
        }
        bit = bit shl 1
    }
}

/** Inverse of [supersetZeta]. O(n log n). */
fun supersetMobius(a: LongArray) {
    val n = a.size
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                a[mask xor bit] -= a[mask]
            }
        }
        bit = bit shl 1
    }
}

/**
 * In place Walsh-Hadamard transform: `a[i] = sum over j of (-1)^popcount(i and j) * a[j]`. Applying it twice
 * multiplies everything by n. O(n log n), n = a.size = 2^k.
 */
fun walshHadamard(a: LongArray) {
    val n = a.size
    var len = 1
    while (len < n) {
        var i = 0
        while (i < n) {
            for (j in i until i + len) {
                val u = a[j]
                val v = a[j + len]
                a[j] = u + v
                a[j + len] = u - v
            }
            i += 2 * len
        }
        len = len shl 1
    }
}

/** `c[k] = sum of a[i] * b[j]` over `i or j == k`. Sizes equal, a power of two. O(n log n). */
fun orConvolution(a: LongArray, b: LongArray): LongArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    subsetZeta(fa)
    subsetZeta(fb)
    for (i in fa.indices) {
        fa[i] *= fb[i]
    }
    subsetMobius(fa)
    return fa
}

/** `c[k] = sum of a[i] * b[j]` over `i and j == k`. Sizes equal, a power of two. O(n log n). */
fun andConvolution(a: LongArray, b: LongArray): LongArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    supersetZeta(fa)
    supersetZeta(fb)
    for (i in fa.indices) {
        fa[i] *= fb[i]
    }
    supersetMobius(fa)
    return fa
}

/**
 * `c[k] = sum of a[i] * b[j]` over `i xor j == k`. Sizes equal, a power of two. O(n log n).
 * Exact as long as n times every true result fits in a Long.
 */
fun xorConvolution(a: LongArray, b: LongArray): LongArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    walshHadamard(fa)
    walshHadamard(fb)
    for (i in fa.indices) {
        fa[i] *= fb[i]
    }
    walshHadamard(fa)
    val n = fa.size
    for (i in fa.indices) {
        fa[i] /= n
    }
    return fa
}

/** In place `a[mask] = sum of a[sub]` over all submasks `sub` of `mask`. O(n log n), n = a.size = 2^k. */
fun subsetZeta(a: ModIntArray) {
    val data = a.data
    val n = data.size
    val mod = modulus
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                val r = data[mask] + data[mask xor bit] - mod
                data[mask] = r + ((r shr 31) and mod)
            }
        }
        bit = bit shl 1
    }
}

/** Inverse of [subsetZeta]. O(n log n). */
fun subsetMobius(a: ModIntArray) {
    val data = a.data
    val n = data.size
    val mod = modulus
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                val r = data[mask] - data[mask xor bit]
                data[mask] = r + ((r shr 31) and mod)
            }
        }
        bit = bit shl 1
    }
}

/** In place `a[mask] = sum of a[sup]` over all supermasks `sup` of `mask`. O(n log n), n = a.size = 2^k. */
fun supersetZeta(a: ModIntArray) {
    val data = a.data
    val n = data.size
    val mod = modulus
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                val r = data[mask xor bit] + data[mask] - mod
                data[mask xor bit] = r + ((r shr 31) and mod)
            }
        }
        bit = bit shl 1
    }
}

/** Inverse of [supersetZeta]. O(n log n). */
fun supersetMobius(a: ModIntArray) {
    val data = a.data
    val n = data.size
    val mod = modulus
    var bit = 1
    while (bit < n) {
        for (mask in 0 until n) {
            if ((mask and bit) != 0) {
                val r = data[mask xor bit] - data[mask]
                data[mask xor bit] = r + ((r shr 31) and mod)
            }
        }
        bit = bit shl 1
    }
}

/**
 * In place Walsh-Hadamard transform: `a[i] = sum over j of (-1)^popcount(i and j) * a[j]`. Applying it twice
 * multiplies everything by n. O(n log n), n = a.size = 2^k.
 */
fun walshHadamard(a: ModIntArray) {
    val data = a.data
    val n = data.size
    val mod = modulus
    var len = 1
    while (len < n) {
        var i = 0
        while (i < n) {
            for (j in i until i + len) {
                val u = data[j]
                val v = data[j + len]
                val s = u + v - mod
                data[j] = s + ((s shr 31) and mod)
                val d = u - v
                data[j + len] = d + ((d shr 31) and mod)
            }
            i += 2 * len
        }
        len = len shl 1
    }
}

private fun modPointwiseProduct(a: ModIntArray, b: ModIntArray) {
    for (i in 0 until a.size) {
        a[i] = a[i] * b[i]
    }
}

/** `c[k] = sum of a[i] * b[j]` over `i or j == k`. Sizes equal, a power of two. O(n log n). */
fun orConvolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    subsetZeta(fa)
    subsetZeta(fb)
    modPointwiseProduct(fa, fb)
    subsetMobius(fa)
    return fa
}

/** `c[k] = sum of a[i] * b[j]` over `i and j == k`. Sizes equal, a power of two. O(n log n). */
fun andConvolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    supersetZeta(fa)
    supersetZeta(fb)
    modPointwiseProduct(fa, fb)
    supersetMobius(fa)
    return fa
}

/** `c[k] = sum of a[i] * b[j]` over `i xor j == k`. Sizes equal, a power of two; odd modulus. O(n log n). */
fun xorConvolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    walshHadamard(fa)
    walshHadamard(fb)
    modPointwiseProduct(fa, fb)
    walshHadamard(fa)
    val scale = fa.size.toModInt().inv()
    for (i in 0 until fa.size) {
        fa[i] = fa[i] * scale
    }
    return fa
}

/**
 * Subset convolution: `c[k] = sum of a[i] * b[j]` over `i or j == k, i and j == 0` (i.e. over the ways to split
 * the set k into two disjoint parts). Sizes equal, n = 2^k. O(n log^2 n) time, O(n log n) memory.
 */
fun subsetConvolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    val size = a.size
    val n = Integer.numberOfTrailingZeros(size)
    val width = n + 1
    val mod = modulus
    // ranked transforms: row `mask` holds one value per popcount
    val fa = IntArray(size * width)
    val fb = IntArray(size * width)
    for (mask in 0 until size) {
        val rank = Integer.bitCount(mask)
        fa[mask * width + rank] = a.data[mask]
        fb[mask * width + rank] = b.data[mask]
    }
    for (f in arrayOf(fa, fb)) {
        var bit = 1
        while (bit < size) {
            for (mask in 0 until size) {
                if ((mask and bit) != 0) {
                    val to = mask * width
                    val from = (mask xor bit) * width
                    for (r in 0 until Integer.bitCount(mask)) {
                        val s = f[to + r] + f[from + r] - mod
                        f[to + r] = s + ((s shr 31) and mod)
                    }
                }
            }
            bit = bit shl 1
        }
    }
    val fc = IntArray(size * width)
    for (mask in 0 until size) {
        val top = Integer.bitCount(mask)
        val base = mask * width
        // a row only feeds supermasks, so after the Moebius step just the ranks top..n are ever read
        for (i in 0..top) {
            val x = ModInt(fa[base + i])
            if (x.value == 0) {
                continue
            }
            for (j in top - i..minOf(n - i, top)) {
                fc[base + i + j] = (ModInt(fc[base + i + j]) + x * ModInt(fb[base + j])).value
            }
        }
    }
    var bit = 1
    while (bit < size) {
        for (mask in 0 until size) {
            if ((mask and bit) != 0) {
                val to = mask * width
                val from = (mask xor bit) * width
                for (r in Integer.bitCount(mask) until width) {
                    val s = fc[to + r] - fc[from + r]
                    fc[to + r] = s + ((s shr 31) and mod)
                }
            }
        }
        bit = bit shl 1
    }
    val result = IntArray(size)
    for (mask in 0 until size) {
        result[mask] = fc[mask * width + Integer.bitCount(mask)]
    }
    return ModIntArray(result)
}

/** In place `a[n] = sum of a[d]` over the divisors d of n, for n in 1 until a.size. O(n log n). */
fun divisorZeta(a: ModIntArray) {
    val n = a.size
    for (i in n - 1 downTo 1) {
        val x = a[i]
        var j = 2 * i
        while (j < n) {
            a[j] = a[j] + x
            j += i
        }
    }
}

/** Inverse of [divisorZeta]. O(n log n). */
fun divisorMobius(a: ModIntArray) {
    val n = a.size
    for (i in 1 until n) {
        val x = a[i]
        var j = 2 * i
        while (j < n) {
            a[j] = a[j] - x
            j += i
        }
    }
}

/** In place `a[n] = sum of a[m]` over the multiples m < a.size of n, for n in 1 until a.size. O(n log n). */
fun multipleZeta(a: ModIntArray) {
    val n = a.size
    for (i in 1 until n) {
        var sum = a[i]
        var j = 2 * i
        while (j < n) {
            sum += a[j]
            j += i
        }
        a[i] = sum
    }
}

/** Inverse of [multipleZeta]. O(n log n). */
fun multipleMobius(a: ModIntArray) {
    val n = a.size
    for (i in n - 1 downTo 1) {
        var sum = a[i]
        var j = 2 * i
        while (j < n) {
            sum -= a[j]
            j += i
        }
        a[i] = sum
    }
}

/**
 * `c[k] = sum of a[i] * b[j]` over `gcd(i, j) == k`, indices 1 until size (index 0 ignored, `c[0] = 0`).
 * Sizes equal. O(n log n).
 */
fun gcdConvolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    multipleZeta(fa)
    multipleZeta(fb)
    modPointwiseProduct(fa, fb)
    multipleMobius(fa)
    if (fa.size > 0) {
        fa[0] = ModInt(0)
    }
    return fa
}

/**
 * `c[k] = sum of a[i] * b[j]` over `lcm(i, j) == k`, indices 1 until size (index 0 ignored, `c[0] = 0`); pairs
 * whose lcm is not below the size are dropped. Sizes equal. O(n log n).
 */
fun lcmConvolution(a: ModIntArray, b: ModIntArray): ModIntArray {
    val fa = a.copyOf()
    val fb = b.copyOf()
    divisorZeta(fa)
    divisorZeta(fb)
    modPointwiseProduct(fa, fb)
    divisorMobius(fa)
    if (fa.size > 0) {
        fa[0] = ModInt(0)
    }
    return fa
}
