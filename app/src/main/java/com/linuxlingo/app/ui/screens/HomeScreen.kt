package com.linuxlingo.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.linuxlingo.app.data.CourseData
import com.linuxlingo.app.data.CourseLevel
import com.linuxlingo.app.data.CourseUnit
import com.linuxlingo.app.data.Lesson
import com.linuxlingo.app.data.LessonType
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.QuestionType
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.GreenDark
import com.linuxlingo.app.ui.theme.GreenLight
import com.linuxlingo.app.ui.theme.GreenPrimary
import com.linuxlingo.app.ui.theme.GreenSurface
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxSurface
import com.linuxlingo.app.ui.theme.LockedGray
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.PathLine
import com.linuxlingo.app.ui.theme.PurpleLevel
import com.linuxlingo.app.ui.util.formatHeartCountdown
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo

@Composable
fun HomeScreen(
    progress: UserProgress,
    heartCountdownMs: Long = 0L,
    isLessonUnlocked: (String) -> Boolean,
    isLevelUnlocked: (String) -> Boolean,
    getCrowns: (String) -> Int,
    onLessonClick: (String) -> Unit,
    reviewDueCount: Int = 0,
    onStartReview: () -> Unit = {},
    windowInfo: WindowInfo,
    modifier: Modifier = Modifier
) {
    val unlockedLevels = CourseData.levels.filter { isLevelUnlocked(it.id) }
    var selectedLevelId by remember(unlockedLevels) {
        mutableStateOf(unlockedLevels.lastOrNull()?.id ?: CourseData.LEVEL_BASIC)
    }
    val selectedLevel = CourseData.getLevelById(selectedLevelId) ?: CourseData.levels.first()

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            StatsBar(progress, heartCountdownMs, windowInfo)
            DailyGoalBar(progress)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 12.dp)
            ) {
                WelcomeHeader(windowInfo, progress)

                if (reviewDueCount > 0) {
                    ReviewCard(reviewDueCount, onStartReview)
                    Spacer(modifier = Modifier.height(16.dp))
                }

                LevelSelector(
                    levels = CourseData.levels,
                    selectedId = selectedLevelId,
                    isLevelUnlocked = isLevelUnlocked,
                    progress = progress,
                    onSelect = { selectedLevelId = it }
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (!isLevelUnlocked(selectedLevel.id)) {
                    LockedLevelCard(selectedLevel)
                } else {
                    LevelProgressCard(selectedLevel, progress)
                    Spacer(modifier = Modifier.height(12.dp))

                    selectedLevel.units.forEachIndexed { index, unit ->
                        UnitSection(
                            unit = unit,
                            unitIndex = index,
                            progress = progress,
                            isLessonUnlocked = isLessonUnlocked,
                            getCrowns = getCrowns,
                            onLessonClick = onLessonClick,
                            windowInfo = windowInfo
                        )
                        if (index < selectedLevel.units.size - 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun ReviewCard(dueCount: Int, onStartReview: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("🔄 Repasar", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = GreenDark)
                Text(
                    "$dueCount preguntas pendientes de repaso",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            Button(
                onClick = onStartReview,
                colors = ButtonDefaults.buttonColors(containerColor = OrangeStreak),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("REPASAR", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun DailyGoalBar(progress: UserProgress) {
    val goal = ProgressRepository.DAILY_XP_GOAL
    val todayXp = if (progress.dailyXpDate == progress.lastActivityDate || progress.dailyXp > 0) {
        progress.dailyXp
    } else progress.dailyXp
    val fraction = (todayXp.toFloat() / goal).coerceIn(0f, 1f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LinuxSurface)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("🎯", fontSize = 16.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text("Meta diaria: $todayXp / $goal XP", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .height(8.dp),
                color = GreenPrimary,
                trackColor = GreenSurface
            )
        }
    }
}

@Composable
private fun LevelSelector(
    levels: List<CourseLevel>,
    selectedId: String,
    isLevelUnlocked: (String) -> Boolean,
    progress: UserProgress,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        levels.forEach { level ->
            val unlocked = isLevelUnlocked(level.id)
            val completed = CourseData.isLevelComplete(level.id, progress.completedLessons)
            val selected = level.id == selectedId

            Card(
                modifier = Modifier
                    .clickable(enabled = unlocked) { onSelect(level.id) },
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        selected -> GreenPrimary
                        unlocked -> LinuxCard
                        else -> LockedGray.copy(alpha = 0.3f)
                    }
                ),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(if (selected) 4.dp else 1.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (unlocked) level.emoji else "🔒",
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = level.title,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else if (unlocked) GreenDark else LockedGray,
                            fontSize = 14.sp
                        )
                        Text(
                            text = when {
                                completed -> "✅ Completado"
                                unlocked -> level.subtitle
                                else -> "Bloqueado"
                            },
                            fontSize = 10.sp,
                            color = if (selected) Color.White.copy(0.8f) else TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LockedLevelCard(level: CourseLevel) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🔒", fontSize = 48.sp)
            Text("Nivel ${level.title} bloqueado", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text(
                "Completa el examen del nivel anterior para desbloquearlo",
                color = TextSecondary,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun LevelProgressCard(level: CourseLevel, progress: UserProgress) {
    val total = level.allLessons.size
    val done = level.allLessons.count { it.id in progress.completedLessons }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = GreenSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("${level.emoji} ${level.title}: $done/$total lecciones", fontWeight = FontWeight.SemiBold, color = GreenDark)
            LinearProgressIndicator(
                progress = { done.toFloat() / total.coerceAtLeast(1) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .height(8.dp),
                color = GreenPrimary,
                trackColor = LinuxBorder
            )
        }
    }
}

@Composable
private fun WelcomeHeader(windowInfo: WindowInfo, progress: UserProgress) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        colors = CardDefaults.cardColors(containerColor = GreenPrimary),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(if (windowInfo.isTablet) 28.dp else 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("🐧", fontSize = if (windowInfo.isTablet) 48.sp else 36.sp)
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text("LinuxLingo", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text(
                    "${CourseData.getAllLessons().size} lecciones · ${progress.completedLessons.size} completadas",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun StatsBar(progress: UserProgress, heartCountdownMs: Long, windowInfo: WindowInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(GreenPrimary)
            .padding(horizontal = windowInfo.horizontalPadding, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        StatItem("🔥", "${progress.streak}", "Racha")
        StatItem("⚡", "${progress.xp}", "XP")
        StatItem(
            icon = "❤️",
            value = "${progress.hearts}/${ProgressRepository.MAX_HEARTS}",
            label = if (heartCountdownMs > 0L) formatHeartCountdown(heartCountdownMs) else "Vidas"
        )
        StatItem("⭐", "Nv.${progress.level}", "Nivel")
    }
}

@Composable
private fun StatItem(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 18.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(label, color = Color.White.copy(0.8f), fontSize = 10.sp)
    }
}

@Composable
private fun UnitSection(
    unit: CourseUnit,
    unitIndex: Int,
    progress: UserProgress,
    isLessonUnlocked: (String) -> Boolean,
    getCrowns: (String) -> Int,
    onLessonClick: (String) -> Unit,
    windowInfo: WindowInfo
) {
    UnitHeader(unit, windowInfo)
    unit.lessons.forEachIndexed { lessonIndex, lesson ->
        val isLeft = (lessonIndex + unitIndex) % 2 == 0
        LessonNode(
            lesson = lesson,
            isCompleted = lesson.id in progress.completedLessons,
            isUnlocked = isLessonUnlocked(lesson.id),
            crowns = getCrowns(lesson.id),
            isLeft = isLeft,
            hasCommands = lesson.questions.any { it.type == QuestionType.TYPE_COMMAND },
            nodeWidth = windowInfo.lessonNodeWidth,
            onClick = { if (isLessonUnlocked(lesson.id)) onLessonClick(lesson.id) }
        )
        if (lessonIndex < unit.lessons.size - 1) {
            PathConnector(isLeft = isLeft, nodeWidth = windowInfo.lessonNodeWidth)
        }
    }
}

@Composable
private fun UnitHeader(unit: CourseUnit, windowInfo: WindowInfo) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = LinuxCard),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(if (windowInfo.isTablet) 18.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(unit.emoji, fontSize = 28.sp)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(unit.title, fontWeight = FontWeight.Bold, color = GreenDark, fontSize = 16.sp)
                if (unit.description.isNotBlank()) {
                    Text(unit.description, fontSize = 12.sp, color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun LessonNode(
    lesson: Lesson,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    crowns: Int,
    isLeft: Boolean,
    hasCommands: Boolean,
    nodeWidth: androidx.compose.ui.unit.Dp,
    onClick: () -> Unit
) {
    val isCheckpoint = lesson.type == LessonType.CHECKPOINT

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = if (isLeft) Arrangement.Start else Arrangement.End
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(nodeWidth)
        ) {
            Box(
                modifier = Modifier
                    .size(if (isCheckpoint) 72.dp else 64.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            isCheckpoint && isCompleted -> Color(0xFFFFD700)
                            isCheckpoint && isUnlocked -> Color(0xFFFF9600)
                            isCompleted -> GreenPrimary
                            isUnlocked -> GreenLight
                            else -> LockedGray
                        }
                    )
                    .border(3.dp, if (isCheckpoint) Color(0xFFE65100) else GreenDark, CircleShape)
                    .clickable(enabled = isUnlocked, onClick = onClick),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isCheckpoint -> Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    isCompleted -> Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    !isUnlocked -> Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(22.dp))
                    else -> Icon(Icons.Default.Star, null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
            }

            if (crowns > 0) {
                Text("👑".repeat(crowns.coerceAtMost(3)), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                lesson.title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (isUnlocked) MaterialTheme.colorScheme.onBackground else LockedGray
            )
            Text(lesson.description, fontSize = 10.sp, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 2.dp)) {
                Text("+${lesson.xpReward} XP", fontSize = 11.sp, color = BlueXp)
                if (hasCommands) Icon(Icons.Default.Terminal, null, tint = GreenDark, modifier = Modifier.size(12.dp))
                if (isCheckpoint) Text("🎓 Examen", fontSize = 10.sp, color = OrangeStreak)
            }
        }
    }
}

@Composable
private fun PathConnector(isLeft: Boolean, nodeWidth: androidx.compose.ui.unit.Dp) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isLeft) Arrangement.Start else Arrangement.End
    ) {
        Box(
            modifier = Modifier
                .width(nodeWidth)
                .height(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .background(PathLine, RoundedCornerShape(2.dp))
            )
        }
    }
}
