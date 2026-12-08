package net.egork.concurrency

fun interface TaskFactory {
    fun newTask(): Task
}
