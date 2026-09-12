package com.linuxlingo.app.ui.theme

import androidx.compose.ui.graphics.Color

enum class TerminalThemeType(
    val displayName: String,
    val background: Color,
    val promptColor: Color,
    val textColor: Color,
    val accentColor: Color,
    val errorColor: Color,
    val cardBackground: Color
) {
    CYBERPUNK(
        displayName = "Cyberpunk Neon",
        background = Color(0xFF09090E),
        promptColor = Color(0xFF22D3EE),
        textColor = Color(0xFFE2E8F0),
        accentColor = Color(0xFFA78BFA),
        errorColor = Color(0xFFFF4B4B),
        cardBackground = Color(0xFF13131F)
    ),
    MATRIX(
        displayName = "Matrix Hacker",
        background = Color(0xFF040B05),
        promptColor = Color(0xFF00FF66),
        textColor = Color(0xFF33FF77),
        accentColor = Color(0xFF00DD55),
        errorColor = Color(0xFFFF3333),
        cardBackground = Color(0xFF09190D)
    ),
    DRACULA(
        displayName = "Dracula Dark",
        background = Color(0xFF282A36),
        promptColor = Color(0xFFFF79C6),
        textColor = Color(0xFFF8F8F2),
        accentColor = Color(0xFF50FA7B),
        errorColor = Color(0xFFFF5555),
        cardBackground = Color(0xFF383A4A)
    ),
    AMBER_CRT(
        displayName = "Retro Amber",
        background = Color(0xFF120D04),
        promptColor = Color(0xFFFFB000),
        textColor = Color(0xFFFFC033),
        accentColor = Color(0xFFFFA000),
        errorColor = Color(0xFFFF4400),
        cardBackground = Color(0xFF221706)
    ),
    UBUNTU(
        displayName = "Ubuntu Terminal",
        background = Color(0xFF300A24),
        promptColor = Color(0xFFE95420),
        textColor = Color(0xFFFFFFFF),
        accentColor = Color(0xFF77216F),
        errorColor = Color(0xFFFF3333),
        cardBackground = Color(0xFF431333)
    )
}
