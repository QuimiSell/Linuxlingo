package com.linuxlingo.app.data

import kotlin.random.Random

/** Ritmo al que se teclean los comandos en una toma. */
enum class TypingSpeed(val label: String, val charMs: Long) {
    SLOW("Lenta", 95),
    NORMAL("Normal", 55),
    FAST("Rápida", 28);

    /** Pausa tras teclear [char]: varía un poco y se alarga entre palabras, como al escribir a mano. */
    fun delayAfter(char: Char, random: Random = Random.Default): Long {
        val variation = random.nextDouble(0.7, 1.3)
        val pause = if (char == ' ' || char == '|') 1.6 else 1.0
        return (charMs * variation * pause).toLong()
    }

    /** Pausa antes de pulsar Intro. */
    val beforeEnterMs: Long get() = charMs * 6

    companion object {
        fun fromName(name: String?): TypingSpeed = entries.find { it.name == name } ?: NORMAL
    }
}
