package com.Xehnopo2.Ponzuw.core.config

fun groupedNumber(value: Int): String {
    val negative = value < 0
    val digits = kotlin.math.abs(value).toString()
    val builder = StringBuilder()
    for (index in digits.indices) {
        if (index > 0 && (digits.length - index) % 3 == 0) builder.append(',')
        builder.append(digits[index])
    }
    return if (negative) "-$builder" else builder.toString()
}

fun ratioText(current: Int, target: Int): String = "$current / $target"
