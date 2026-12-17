package com.example.loanpredictionapp.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/** "5000000" -> "50,00,000". Input must be digits only. */
fun String.groupIndian(): String {
    if (length <= 3) return this
    val head = dropLast(3)
    val tail = takeLast(3)
    return head.reversed().chunked(2).joinToString(",").reversed() + "," + tail
}

/**
 * Displays digits with Indian grouping while the stored/sent value stays a plain number.
 */
object IndianGroupingTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val formatted = text.text.groupIndian()
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                var digitsSeen = 0
                var index = 0
                while (index < formatted.length && digitsSeen < offset) {
                    if (formatted[index] != ',') digitsSeen++
                    index++
                }
                return index
            }

            override fun transformedToOriginal(offset: Int): Int =
                formatted.take(offset).count { it != ',' }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }
}
