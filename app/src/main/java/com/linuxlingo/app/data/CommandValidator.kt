package com.linuxlingo.app.data

object CommandValidator {

    fun normalize(command: String): String =
        command.trim().lowercase().replace(Regex("\\s+"), " ")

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

    private fun commandsEquivalent(a: String, b: String): Boolean {
        if (a == b) return true
        val partsA = a.split(" ")
        val partsB = b.split(" ")
        if (partsA.isEmpty() || partsB.isEmpty()) return false
        if (partsA[0] != partsB[0]) return false
        if (partsA.size == 1 && partsB.size == 1) return true
        val flagsA = partsA.drop(1).sorted()
        val flagsB = partsB.drop(1).sorted()
        return flagsA == flagsB
    }

    private fun flagsEquivalent(a: String, b: String): Boolean {
        if (a == b) return true
        if (a.startsWith("-") && b.startsWith("-")) {
            val charsA = a.removePrefix("-").toCharArray().sorted()
            val charsB = b.removePrefix("-").toCharArray().sorted()
            return charsA == charsB
        }
        return false
    }
}
