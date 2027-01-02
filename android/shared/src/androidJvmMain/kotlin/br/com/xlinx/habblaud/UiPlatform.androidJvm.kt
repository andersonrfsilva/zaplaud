package br.com.xlinx.habblaud

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val FMT_TIME = DateTimeFormatter.ofPattern("HH:mm")
private val FMT_DAY_TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm")
private val FMT_FULL_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
private val FMT_DEADLINE = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(Locale.forLanguageTag("pt-BR"))

actual fun uiNowMillis(): Long = System.currentTimeMillis()

actual fun platformEntryTime(at: Long, now: Long): String {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(at).atZone(zone)
    val fmt = if (time.toLocalDate() == Instant.ofEpochMilli(now).atZone(zone).toLocalDate()) FMT_TIME else FMT_DAY_TIME
    return time.format(fmt)
}

actual fun platformRecentTime(at: Long, now: Long): String {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(at).atZone(zone)
    val fmt = if (time.year == Instant.ofEpochMilli(now).atZone(zone).year) FMT_DAY_TIME else FMT_FULL_TIME
    return time.format(fmt)
}

actual fun platformDeadline(at: Long): String =
    Instant.ofEpochMilli(at).atZone(ZoneId.systemDefault()).format(FMT_DEADLINE)

actual fun retryAfterDeadline(value: String?, now: Long): Long {
    val maximum = now + 86_400_000L
    val seconds = value?.toLongOrNull()?.coerceIn(0, 86_400)
    return if (seconds != null) now + seconds * 1000
    else runCatching { ZonedDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli().coerceIn(now, maximum) }.getOrDefault(now + 60_000)
}
