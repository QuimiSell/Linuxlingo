package com.linuxlingo.app.data

object CommandValidator {

    private val WHITESPACE_REGEX = Regex("\\s+")

    fun normalize(command: String): String {
        val trimmed = command.trim()
        if (trimmed.isEmpty()) return ""
        return trimmed.lowercase().replace(WHITESPACE_REGEX, " ")
    }

    fun isCorrect(input: String, acceptedCommands: List<String>): Boolean {
        val normalized = normalize(input)
        if (normalized.isEmpty()) return false
        return acceptedCommands.any { commandsEquivalent(normalized, normalize(it)) }
    }

    fun isFlagCorrect(input: String, acceptedFlags: List<String>): Boolean {
        val normalized = normalize(input)
        if (normalized.isEmpty()) return false
        return acceptedFlags.any { flagsEquivalent(normalized, normalize(it)) }
    }

    /**
     * Big O Optimization:
     * - O(1) equality check
     * - O(1) length difference check to reject non-matching commands before allocating or sorting
     * - O(F log F) sorting only when token lengths match
     */
    private fun commandsEquivalent(a: String, b: String): Boolean {
        if (a == b) return true
        val partsA = a.split(" ")
        val partsB = b.split(" ")
        if (partsA.size != partsB.size || partsA.isEmpty()) return false
        if (partsA[0] != partsB[0]) return false
        if (partsA.size == 1) return true
        val flagsA = partsA.drop(1).sorted()
        val flagsB = partsB.drop(1).sorted()
        return flagsA == flagsB
    }

    /**
     * Big O Optimization:
     * - O(1) string length check before allocating char arrays and sorting
     */
    private fun flagsEquivalent(a: String, b: String): Boolean {
        if (a == b) return true
        if (a.length != b.length) return false
        if (a.startsWith("-") && b.startsWith("-")) {
            val charsA = a.removePrefix("-").toCharArray().sorted()
            val charsB = b.removePrefix("-").toCharArray().sorted()
            return charsA == charsB
        }
        return false
    }
}
