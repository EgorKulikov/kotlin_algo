package net.egork.concurrency

import net.egork.io.InputReader
import net.egork.io.OutputWriter
import java.util.concurrent.atomic.AtomicInteger

class Scheduler(inp: InputReader, out: OutputWriter, factory: TaskFactory, numParallel: Int) {
    private val testsRemaining: AtomicInteger
    private val threadsRemaining: AtomicInteger

    init {
        try {
            @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
            val monitor = this as java.lang.Object
            testsRemaining = AtomicInteger(inp.readInt())
            threadsRemaining = AtomicInteger(numParallel)
            val tasks = Array(testsRemaining.get()) { factory.newTask() }
            for (task in tasks) {
                task.read(inp)
                Thread {
                    var freeThread = false
                    synchronized(monitor) {
                        do {
                            try {
                                monitor.wait(10)
                            } catch (ignored: InterruptedException) {
                            }
                            if (threadsRemaining.get() != 0) {
                                synchronized(threadsRemaining) {
                                    if (threadsRemaining.get() != 0) {
                                        threadsRemaining.decrementAndGet()
                                        freeThread = true
                                    }
                                }
                            }
                        } while (!freeThread)
                    }
                    task.solve()
                    System.err.println(testsRemaining.decrementAndGet())
                    threadsRemaining.incrementAndGet()
                }.start()
            }
            synchronized(monitor) {
                while (testsRemaining.get() > 0) {
                    monitor.wait(10)
                }
            }
            for (i in tasks.indices) {
                tasks[i].write(out, i + 1)
            }
        } catch (e: InterruptedException) {
            throw RuntimeException(e)
        }
    }
}
