package net.egork.datetime

class Date(val year: Int, val month: Int, val day: Int) : Comparable<Date> {
    private var cachedWeekday = -1

    val weekday: Int
        get() {
            if (cachedWeekday == -1) {
                cachedWeekday = asInt()
                cachedWeekday += 6
                cachedWeekday %= 7
            }
            return cachedWeekday
        }

    fun asInt(): Int {
        var day = (year - 1) * 365
        day += (year - 1) / 4
        day -= (year - 1) / 100
        day += (year - 1) / 400
        for (i in 1 until month) {
            day += DAYS_IN_MONTH[i]
        }
        day += this.day
        if (isLeapYear(year) && month > 2) {
            day++
        }
        return day
    }

    val isValid: Boolean get() = !(month > 12 || month < 1) &&
        !(day > DAYS_IN_MONTH[month] && (day != 29 || month != 2 || !isLeapYear(year))) && day >= 1

    fun next(): Date {
        var next = Date(year, month, day + 1)
        if (!next.isValid) {
            next = Date(year, month + 1, 1)
        }
        if (!next.isValid) {
            next = Date(year + 1, 1, 1)
        }
        if (cachedWeekday != -1) {
            next.cachedWeekday = (cachedWeekday + 1) % 7
        }
        return next
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }
        if (other !is Date) {
            return false
        }
        return day == other.day && month == other.month && year == other.year
    }

    override fun hashCode(): Int {
        var result = year
        result = 31 * result + month
        result = 31 * result + day
        return result
    }

    override fun compareTo(other: Date): Int = asInt() - other.asInt()

    override fun toString(): String = toString("DD.MM.YYYY")

    fun toString(pattern: String): String {
        var copyYear = year
        var copyMonth = month
        var copyDay = day
        val result = StringBuilder()
        for (i in pattern.length - 1 downTo 0) {
            val character = pattern[i]
            when (character) {
                'D', 'd' -> {
                    result.append(copyDay % 10)
                    copyDay /= 10
                }
                'M', 'm' -> {
                    result.append(copyMonth % 10)
                    copyMonth /= 10
                }
                'Y', 'y' -> {
                    result.append(copyYear % 10)
                    copyYear /= 10
                }
                else -> result.append(character)
            }
        }
        return result.reverse().toString()
    }

    companion object {
        private val DAYS_IN_MONTH = intArrayOf(0, 31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        val WEEKDAYS = arrayOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

        fun parse(date: String, pattern: String): Date {
            val length = date.length
            if (length != pattern.length) {
                throw IllegalArgumentException()
            }
            var year = 0
            var month = 0
            var day = 0
            for (i in 0 until length) {
                when (Character.toUpperCase(pattern[i])) {
                    'Y' -> {
                        year *= 10
                        year += date[i] - '0'
                    }
                    'M' -> {
                        month *= 10
                        month += date[i] - '0'
                    }
                    'D' -> {
                        day *= 10
                        day += date[i] - '0'
                    }
                }
            }
            return Date(year, month, day)
        }

        fun isLeapYear(year: Int): Boolean = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    }
}
