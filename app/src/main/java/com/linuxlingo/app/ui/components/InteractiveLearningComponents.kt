package com.linuxlingo.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.CommandAnatomyParser
import com.linuxlingo.app.data.CommandTokenInfo
import com.linuxlingo.app.data.TokenRole
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxCardHigh
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary

/**
 * Parses lightweight inline markdown (**bold** and `code`) into a styled AnnotatedString
 * so micro-theory and feedback cards look crisp and never show raw asterisks or backticks.
 */
fun parseRichLinuxText(
    raw: String,
    boldColor: Color = TextPrimary,
    codeColor: Color = LinuxAccent,
    codeBackground: Color = LinuxCardHigh
): AnnotatedString = buildAnnotatedString {
    var i = 0
    val n = raw.length
    while (i < n) {
        when {
            i + 1 < n && raw[i] == '*' && raw[i + 1] == '*' -> {
                val end = raw.indexOf("**", startIndex = i + 2)
                if (end != -1) {
                    withStyle(SpanStyle(color = boldColor, fontWeight = FontWeight.Bold)) {
                        append(raw.substring(i + 2, end))
                    }
                    i = end + 2
                } else {
                    append(raw[i])
                    i++
                }
            }
            raw[i] == '`' -> {
                val end = raw.indexOf('`', startIndex = i + 1)
                if (end != -1) {
                    withStyle(
                        SpanStyle(
                            color = codeColor,
                            background = codeBackground,
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(" ${raw.substring(i + 1, end)} ")
                    }
                    i = end + 1
                } else {
                    append(raw[i])
                    i++
                }
            }
            else -> {
                append(raw[i])
                i++
            }
        }
    }
}

@Composable
fun RichLinuxText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 15.5.sp,
    lineHeight: TextUnit = 23.sp,
    color: Color = TextSecondary,
    boldColor: Color = TextPrimary
) {
    val styled = remember(text, boldColor) {
        parseRichLinuxText(raw = text, boldColor = boldColor)
    }
    Text(
        text = styled,
        fontSize = fontSize,
        lineHeight = lineHeight,
        color = color,
        modifier = modifier
    )
}

private fun roleColors(role: TokenRole): Pair<Color, Color> = when (role) {
    TokenRole.PRIVILEGE -> Pair(RedHeart, RedHeart.copy(alpha = 0.16f))
    TokenRole.COMMAND -> Pair(LinuxPurpleLight, LinuxPurple.copy(alpha = 0.22f))
    TokenRole.FLAG -> Pair(LinuxAccent, LinuxAccent.copy(alpha = 0.16f))
    TokenRole.OPERATOR -> Pair(GreenSuccess, GreenSuccess.copy(alpha = 0.16f))
    TokenRole.PATH_OR_ARG -> Pair(OrangeStreak, OrangeStreak.copy(alpha = 0.16f))
}

/**
 * Hackfy-style interactive command breakdown: splits a command into color-coded
 * clickable parts so learners can tap any token and inspect its role immediately.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InteractiveCommandAnatomy(
    commandSnippet: String,
    modifier: Modifier = Modifier
) {
    val tokens = remember(commandSnippet) { CommandAnatomyParser.parse(commandSnippet) }
    if (tokens.size < 2) return

    val haptic = LocalHapticFeedback.current
    var selectedIndex by remember(commandSnippet) { mutableIntStateOf(0) }
    val activeToken: CommandTokenInfo? = tokens.getOrNull(selectedIndex)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(LinuxCard, RoundedCornerShape(14.dp))
            .border(1.dp, LinuxBorder, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.TouchApp,
                contentDescription = null,
                tint = LinuxAccent,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Toca cada parte para ver qué hace",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = LinuxAccent,
                letterSpacing = 0.sp
            )
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            tokens.forEachIndexed { idx, info ->
                val (fg, bg) = roleColors(info.role)
                val isSelected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) bg else TerminalBackground)
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) fg else LinuxBorder,
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedIndex = idx
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = info.token,
                        color = if (isSelected) fg else TextPrimary,
                        fontFamily = JetBrainsMono,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 13.5.sp
                    )
                }
            }
        }

        activeToken?.let { info ->
            val (fg, bg) = roleColors(info.role)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bg.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .border(1.dp, fg.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .background(fg.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = info.role.label,
                        color = fg,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = info.explanation,
                    color = TextPrimary,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Interactive on-demand Hint button that expands smoothly when tapped.
 */
@Composable
fun InteractiveHintReveal(
    hint: String,
    resetKey: Any,
    modifier: Modifier = Modifier
) {
    if (hint.isBlank()) return
    val haptic = LocalHapticFeedback.current
    var revealed by remember(resetKey) { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (revealed) OrangeStreak.copy(alpha = 0.18f) else LinuxCard)
                .border(
                    1.dp,
                    if (revealed) OrangeStreak.copy(alpha = 0.6f) else LinuxBorder,
                    RoundedCornerShape(10.dp)
                )
                .clickable {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    revealed = !revealed
                }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Lightbulb,
                contentDescription = null,
                tint = OrangeStreak,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (revealed) "Ocultar pista" else "¿Necesitas una pista?",
                color = if (revealed) OrangeStreak else TextSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        AnimatedVisibility(
            visible = revealed,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF2A2115)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, OrangeStreak.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    RichLinuxText(
                        text = hint,
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFFFE0B2),
                        boldColor = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
