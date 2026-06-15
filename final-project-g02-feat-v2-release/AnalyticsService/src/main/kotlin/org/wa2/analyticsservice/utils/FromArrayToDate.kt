package org.wa2.analyticsservice.utils

import java.time.Instant
import java.time.LocalDate;
import java.time.ZoneId

fun fromArrayToDate(arr:Array<Int>) = LocalDate.of(arr[0], arr[1], arr[2])

fun fromLongToDate(epochMillis: Long): LocalDate {
    return Instant.ofEpochMilli(epochMillis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
}