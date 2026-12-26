package io.github.peredaniel.mathexpression.sample

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Formats a result for display: up to 6 decimal places, `.` as the decimal separator and no grouping, whatever the
 * user's locale, so that results look like the expressions they come from.
 */
fun formatResult(value: Double): String =
    when {
        value.isNaN() -> "NaN"
        value == Double.POSITIVE_INFINITY -> "∞"
        value == Double.NEGATIVE_INFINITY -> "-∞"
        else -> DecimalFormat("0.######", DecimalFormatSymbols(Locale.ROOT)).format(value)
    }
