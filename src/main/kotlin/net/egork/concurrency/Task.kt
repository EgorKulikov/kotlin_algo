package net.egork.concurrency

import net.egork.io.InputReader
import net.egork.io.OutputWriter

interface Task {
    fun read(inp: InputReader)

    fun solve()

    fun write(out: OutputWriter, testNumber: Int)
}
