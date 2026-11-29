package com.ridecrew.app.util

import java.security.MessageDigest

object PhoneUtils {
    const val DEFAULT_PREFIX = "+212"

    /**
     * Turns what a person typed into an international number.
     *  "+212 6 12-34-56-78" -> "+212612345678"
     *  "0612345678"         -> "+212612345678"  (national format, leading 0 dropped)
     *  "00212612345678"     -> "+212612345678"
     *  "612345678"          -> "+212612345678"
     */
    fun normalize(raw: String, defaultPrefix: String = DEFAULT_PREFIX): String {
        val cleaned = raw.trim().filter { it.isDigit() || it == '+' }
        if (cleaned.isEmpty()) return ""
        return when {
            cleaned.startsWith("+") -> "+" + cleaned.drop(1).filter { it.isDigit() }
            cleaned.startsWith("00") -> "+" + cleaned.drop(2)
            cleaned.startsWith("0") -> defaultPrefix + cleaned.drop(1)
            else -> defaultPrefix + cleaned
        }
    }

    /** A plausible phone number: + and 8 to 15 digits (E.164 allows up to 15). */
    fun isValid(normalized: String): Boolean = Regex("^\\+[1-9][0-9]{7,14}$").matches(normalized)

    /**
     * SHA-256 of the normalised number. The public profile stores this instead of the number,
     * so riders can be found by exact phone without anyone being able to read phone numbers.
     */
    fun hash(normalized: String): String =
        MessageDigest.getInstance("SHA-256").digest(normalized.toByteArray()).joinToString("") { "%02x".format(it) }

    fun looksLikePhone(query: String): Boolean {
        val q = query.trim()
        return q.startsWith("+") || (q.count { it.isDigit() } >= 6 && q.none { it.isLetter() })
    }
}

object UsernameRules {
    private val pattern = Regex("^[a-z0-9_]{3,20}$")
    fun normalize(raw: String) = raw.trim().removePrefix("@").lowercase()
    fun isValid(normalized: String) = pattern.matches(normalized)
}
