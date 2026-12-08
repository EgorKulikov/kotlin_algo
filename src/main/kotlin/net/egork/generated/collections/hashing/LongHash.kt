package net.egork.generated.collections.hashing

fun hash(c: Long): Int = ((c ushr 32) xor c).toInt()
