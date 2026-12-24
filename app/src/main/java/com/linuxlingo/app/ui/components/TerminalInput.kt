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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.ui.components.Tag
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TerminalBackground
import com.linuxlingo.app.ui.theme.TerminalPanel
import com.linuxlingo.app.ui.theme.TerminalPrompt
import com.linuxlingo.app.ui.theme.TerminalText
import com.linuxlingo.app.ui.theme.TextSecondary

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
        null -> LinuxBorder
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
                        fontFamily = JetBrainsMono,
                        fontSize = 13.sp
                    )
                    if (isCorrect != null) {
                        Text(
                            text = if (isCorrect) "Correcto" else "Incorrecto",
                            color = if (isCorrect) GreenSuccess else RedHeart,
                            fontFamily = JetBrainsMono,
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
                        fontFamily = JetBrainsMono,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        enabled = enabled,
                        textStyle = TextStyle(
                            color = TerminalText,
                            fontFamily = JetBrainsMono,
                            fontSize = 18.sp
                        ),
                        cursorBrush = SolidColor(LinuxAccent),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (enabled) onSubmit() }),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    color = TextSecondary,
                                    fontFamily = JetBrainsMono,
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
                            .background(TerminalPanel, RoundedCornerShape(8.dp))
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
                            fontFamily = JetBrainsMono,
                            fontSize = 13.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        if (showHint && hint.isNotBlank()) {
            Text(
                text = "Pista: $hint",
                modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun QuestionTypeBadge(type: QuestionType) {
    val (label, icon, color) = when (type) {
        QuestionType.THEORY -> Triple("Concepto", Icons.Default.Lightbulb, LinuxAccent)
        QuestionType.ASSEMBLE_COMMAND -> Triple("Arma el comando", Icons.Default.Extension, LinuxPurpleLight)
        QuestionType.TYPE_COMMAND -> Triple("Escribe el comando", Icons.Default.Keyboard, LinuxPurpleLight)
        QuestionType.PREDICT_OUTPUT -> Triple("Predice la salida", Icons.Default.Terminal, LinuxPurpleLight)
        QuestionType.MATCH_COMMAND -> Triple("Elige el comando", Icons.Default.Link, LinuxPurpleLight)
        QuestionType.FILL_FLAG -> Triple("Completa la opción", Icons.Default.EditNote, LinuxPurpleLight)
        QuestionType.MULTIPLE_CHOICE -> Triple("Elige una respuesta", Icons.Default.Checklist, LinuxPurpleLight)
    }
    Tag(label, color, icon = icon)
}
