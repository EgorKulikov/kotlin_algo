package net.egork.datetime

import net.egork.numbers.trueDivide
import net.egork.numbers.trueMod

class Time(val hours: Int, val minutes: Int, val seconds: Int) : Comparable<Time> {
    val isValid: Boolean get() = hours >= 0 && hours < 24 && minutes >= 0 && minutes < 60 && seconds >= 0 && seconds < 60

    override fun toString(): String = toString("HH:MM:SS")

    fun toString(pattern: String): String {
        var copyHours = hours
        var copyMinutes = minutes
        var copySeconds = seconds
        val result = StringBuilder()
        for (i in pattern.length - 1 downTo 0) {
            val character = pattern[i]
            when (character) {
                'S', 's' -> {
                    result.append(copySeconds % 10)
                    copySeconds /= 10
                }
                'M', 'm' -> {
                    result.append(copyMinutes % 10)
                    copyMinutes /= 10
                }
                'H', 'h' -> {
                    result.append(copyHours % 10)
                    copyHours /= 10
                }
                else -> result.append(character)
            }
        }
        return result.reverse().toString()
    }

    val totalMinutes: Int get() = hours * 60 + minutes

    fun normalize(): Time {
        if (isValid) {
            return this
        }
        var copySeconds = seconds
        var copyMinutes = minutes
        var copyHours = hours
        copyMinutes += trueDivide(copySeconds, 60)
        copySeconds = trueMod(copySeconds, 60)
        copyHours += trueDivide(copyMinutes, 60)
        copyMinutes = trueMod(copyMinutes, 60)
        copyHours = trueMod(copyHours, 24)
        return Time(copyHours, copyMinutes, copySeconds)
    }

    val totalSeconds: Int get() = totalMinutes * 60 + seconds

    override fun compareTo(other: Time): Int = totalSeconds - other.totalSeconds

    fun advance(seconds: Int): Time {
        val total = totalSeconds + seconds
        return Time(total / (60 * 60), total / 60 % 60, total % 60)
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Time) {
            return false
        }
        return hours == other.hours && minutes == other.minutes && seconds == other.seconds
    }

    override fun hashCode(): Int {
        var result = hours
        result = 31 * result + minutes
        result = 31 * result + seconds
        return result
    }

    companion object {
        fun parse(time: String, pattern: String): Time {
            val length = time.length
            if (length != pattern.length) {
                throw IllegalArgumentException()
            }
            var hours = 0
            var minutes = 0
            var seconds = 0
            for (i in 0 until length) {
                when (Character.toUpperCase(pattern[i])) {
                    'H' -> {
                        hours *= 10
                        hours += time[i] - '0'
                    }
                    'M' -> {
                        minutes *= 10
                        minutes += time[i] - '0'
                    }
                    'S' -> {
                        seconds *= 10
                        seconds += time[i] - '0'
                    }
                }
            }
            return Time(hours, minutes, seconds)
        }
    }
}
