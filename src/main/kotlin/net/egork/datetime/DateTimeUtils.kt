package net.egork.datetime

fun timePassed(from: Time, to: Time): Time {
    var hours = to.hours - from.hours
    var minutes = to.minutes - from.minutes
    var seconds = to.seconds - from.seconds
    if (seconds < 0) {
        seconds += 60
        minutes--
    }
    if (minutes < 0) {
        minutes += 60
        hours--
    }
    if (hours < 0) {
        hours += 24
    }
    return Time(hours, minutes, seconds)
}
