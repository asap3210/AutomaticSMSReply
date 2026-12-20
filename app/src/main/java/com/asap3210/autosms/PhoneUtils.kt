package com.asap3210.autosms

object PhoneUtils {
    /** Número de dígitos finales que se comparan para decidir si dos números son el mismo. */
    private const val MATCH_DIGITS = 9

    private fun digits(number: String) = number.filter { it.isDigit() }

    fun sameNumber(a: String, b: String): Boolean {
        val da = digits(a)
        val db = digits(b)
        if (da.isEmpty() || db.isEmpty()) return false
        return da.takeLast(MATCH_DIGITS) == db.takeLast(MATCH_DIGITS)
    }
}
