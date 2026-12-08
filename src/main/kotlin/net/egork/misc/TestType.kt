package net.egork.misc

/**
 * How the input of a task is split into test cases; the `run` method of a task dispatches on it.
 * The "run twice" kinds are for tasks whose solution is started twice, the second time on the output of
 * the first: the input then starts with the word "first" or "second".
 */
enum class TestType {
    SINGLE,
    MULTI_NUMBER,
    MULTI_EOF,
    RUN_TWICE_SINGLE,
    RUN_TWICE_MULTI_NUMBER,
}
