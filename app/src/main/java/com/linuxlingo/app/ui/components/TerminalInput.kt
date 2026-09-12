package com.linuxlingo.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.ui.theme.GreenPrimary
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.theme.TerminalPrompt
import com.linuxlingo.app.ui.theme.TerminalText

@Composable
fun TerminalCommandInput(
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    showHint: Boolean = false,
    hint: String = "",
    prefix: String = "$ ",
    placeholder: String = "escribe el comando aquí...",
    output: String? = null,
    isCorrect: Boolean? = null
) {
    val borderColor = when (isCorrect) {
        true -> GreenSuccess
        false -> RedHeart
        null -> Color(0xFF2D2D2D)
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(TerminalBackground, RoundedCornerShape(12.dp))
                .border(2.dp, borderColor, RoundedCornerShape(12.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "usuario@linux:~$",
                        color = TerminalPrompt,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                    if (isCorrect != null) {
                        Text(
                            text = if (isCorrect) "✓ CORRECTO" else "✗ INCORRECTO",
                            color = if (isCorrect) GreenSuccess else RedHeart,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Text(
                        text = prefix,
                        color = LinuxAccent,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        textStyle = TextStyle(
                            color = TerminalText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 18.sp
                        ),
                        cursorBrush = SolidColor(GreenPrimary),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (enabled) onSubmit() }),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = Color(0xFF6B6B6B),
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 18.sp
                                )
                            }
                            inner()
                        }
                    )
                }
                if (!output.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                            .background(Color(0xFF14141E), RoundedCornerShape(8.dp))
                            .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = output,
                            color = when (isCorrect) {
                                true -> GreenSuccess
                                false -> RedHeart
                                else -> TerminalText
                            },
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        if (showHint && hint.isNotBlank()) {
            Text(
                text = "💡 $hint",
                modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6B6B6B)
            )
        }
    }
}

@Composable
fun QuestionTypeBadge(type: QuestionType) {
    val (label, bg, fg) = when (type) {
        QuestionType.TYPE_COMMAND -> Triple("⌨️ Escribe el comando", TerminalBackground, LinuxAccent)
        QuestionType.PREDICT_OUTPUT -> Triple("🔮 ¿Qué imprime?", Color(0xFF1A237E).copy(0.3f), Color(0xFF7986CB))
        QuestionType.MATCH_COMMAND -> Triple("🔗 Empareja comando", LinuxPurple.copy(0.2f), LinuxPurpleLight)
        QuestionType.FILL_FLAG -> Triple("🚩 Completa la bandera", Color(0xFF1B5E20).copy(0.2f), GreenPrimary)
        QuestionType.MULTIPLE_CHOICE -> Triple("📝 Opción múltiple", LinuxPurple.copy(0.2f), LinuxPurpleLight)
    }

    Text(
        text = label,
        modifier = Modifier
            .background(bg, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        color = fg,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold
    )
}
