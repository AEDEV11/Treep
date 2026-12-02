package com.aedev.treep.core.identity.model

object PhilippinePhoneNumber {
    /** Accepts common Philippine mobile input formats and returns canonical E.164. */
    fun normalize(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.any { !it.isDigit() && it !in "+ ()-" }) return null

        val digits = trimmed.filter(Char::isDigit)
        val national = when {
            trimmed.startsWith("+") && digits.startsWith("63") -> digits.removePrefix("63")
            digits.startsWith("63") -> digits.removePrefix("63")
            digits.startsWith("0") -> digits.removePrefix("0")
            else -> digits
        }

        if (national.length != 10 || national.firstOrNull() != '9') return null
        return "+63$national"
    }
}
