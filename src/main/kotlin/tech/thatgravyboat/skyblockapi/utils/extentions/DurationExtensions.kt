package tech.thatgravyboat.skyblockapi.utils.extentions

import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

private val unitNames = mapOf(
    DurationUnit.DAYS to "d",
    DurationUnit.HOURS to "h",
    DurationUnit.MINUTES to "min",
    DurationUnit.SECONDS to "s",
    (DurationUnit.MILLISECONDS to "ms"),
)

public fun Duration.toReadableTime(biggestUnit: DurationUnit = DurationUnit.DAYS, maxUnits: Int = 2, allowMs: Boolean = false): String {
    val smallestUnit = if (allowMs) DurationUnit.MILLISECONDS else DurationUnit.SECONDS
    val allowedRange = smallestUnit..biggestUnit

    var remaining = absoluteValue

    val parts = buildList {
        for ([unit, name] in unitNames) {
            if (this@buildList.size >= maxUnits) break
            if (unit !in allowedRange) continue

            val value = remaining.toLong(unit)
            remaining -= value.toDuration(unit)
            if (value > 0) add("$value$name")
        }
    }

    return if (parts.isEmpty()) "0s"
    else parts.joinToString()
}
