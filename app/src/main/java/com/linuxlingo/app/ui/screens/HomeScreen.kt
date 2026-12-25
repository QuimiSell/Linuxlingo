package com.linuxlingo.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Troubleshoot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.linuxlingo.app.data.CourseData
import com.linuxlingo.app.data.CourseLevel
import com.linuxlingo.app.data.CourseUnit
import com.linuxlingo.app.data.Lesson
import com.linuxlingo.app.data.LessonType
import com.linuxlingo.app.data.ProgressRepository
import com.linuxlingo.app.data.SysAdminMissions
import com.linuxlingo.app.data.UserProgress
import com.linuxlingo.app.data.plural
import com.linuxlingo.app.ui.components.IconTile
import com.linuxlingo.app.ui.components.KeyButton
import com.linuxlingo.app.ui.components.KeyTone
import com.linuxlingo.app.ui.components.Panel
import com.linuxlingo.app.ui.components.ProgressTrack
import com.linuxlingo.app.ui.components.ResponsiveContainer
import com.linuxlingo.app.ui.components.Tux
import com.linuxlingo.app.ui.components.TuxMood
import com.linuxlingo.app.ui.components.levelIcon
import com.linuxlingo.app.ui.components.unitIcon
import com.linuxlingo.app.ui.theme.BlueXp
import com.linuxlingo.app.ui.theme.GreenSuccess
import com.linuxlingo.app.ui.theme.JetBrainsMono
import com.linuxlingo.app.ui.theme.LinuxAccent
import com.linuxlingo.app.ui.theme.LinuxBackground
import com.linuxlingo.app.ui.theme.LinuxBorder
import com.linuxlingo.app.ui.theme.LinuxCard
import com.linuxlingo.app.ui.theme.LinuxPurple
import com.linuxlingo.app.ui.theme.LinuxPurpleGlow
import com.linuxlingo.app.ui.theme.LinuxPurpleLight
import com.linuxlingo.app.ui.theme.LinuxSurface
import com.linuxlingo.app.ui.theme.LockedGray
import com.linuxlingo.app.ui.theme.OrangeStreak
import com.linuxlingo.app.ui.theme.RedHeart
import com.linuxlingo.app.ui.theme.TextOnAccent
import com.linuxlingo.app.ui.theme.TextPrimary
import com.linuxlingo.app.ui.theme.TextSecondary
import com.linuxlingo.app.ui.util.WindowInfo
import com.linuxlingo.app.ui.util.formatHeartCountdown
import kotlinx.coroutines.launch
import java.time.LocalDate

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
    onOpenMissions: () -> Unit = {},
    windowInfo: WindowInfo,
    lastActiveLessonId: String? = null,
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    // Nivel inicial: el de la última lección abierta o el primero desbloqueado con lecciones pendientes
    val defaultLevelId = remember(progress.completedLessons, progress.unlockedLevels, lastActiveLessonId) {
        lastActiveLessonId?.let { CourseData.getLevelForLesson(it)?.id }
            ?: CourseData.levels.firstOrNull {
                isLevelUnlocked(it.id) && it.id != CourseData.LEVEL_MASTER &&
                    !CourseData.isLevelComplete(it.id, progress.completedLessons)
            }?.id
            ?: CourseData.LEVEL_BASIC
    }
    var selectedLevelId by remember(defaultLevelId) { mutableStateOf(defaultLevelId) }
    val level = CourseData.getLevelById(selectedLevelId) ?: CourseData.levels.first()
    val levelUnlocked = isLevelUnlocked(level.id)

    val targetLesson = remember(level.id, lastActiveLessonId, progress) {
        val lessons = level.allLessons
        lessons.find { it.id == lastActiveLessonId && isLessonUnlocked(it.id) }
            ?: lessons.find { it.id !in progress.completedLessons && isLessonUnlocked(it.id) }
            ?: lessons.firstOrNull()
    }
    val targetUnitId = level.units.find { unit -> unit.lessons.any { it.id == targetLesson?.id } }?.id
    var expandedUnits by remember(level.id, targetUnitId) { mutableStateOf(setOfNotNull(targetUnitId)) }

    // Filas planas: la lista solo compone lo que se ve, aunque el nivel tenga 100 lecciones
    val rows = remember(level.id, expandedUnits, levelUnlocked) {
        if (!levelUnlocked) emptyList() else buildPathRows(level, expandedUnits)
    }
    val headerCount = 4
    val targetRow = rows.indexOfFirst { it is PathRow.Node && it.lesson.id == targetLesson?.id }
    val scope = rememberCoroutineScope()

    ResponsiveContainer(windowInfo = windowInfo, modifier = modifier) {
        Column(Modifier.fillMaxSize()) {
            StatsBar(progress, heartCountdownMs, windowInfo.horizontalPadding)

            Box(Modifier.weight(1f)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = windowInfo.horizontalPadding,
                        end = windowInfo.horizontalPadding,
                        top = 8.dp,
                        bottom = 88.dp
                    )
                ) {
                    item(key = "hero") {
                        ContinueCard(
                            lesson = targetLesson.takeIf { levelUnlocked },
                            isCompleted = targetLesson?.id in progress.completedLessons,
                            isFirstLesson = progress.completedLessons.isEmpty(),
                            todayXp = progress.todayXp,
                            onStart = { targetLesson?.let { onLessonClick(it.id) } }
                        )
                    }
                    item(key = "shortcuts") {
                        Column(
                            Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (reviewDueCount > 0) {
                                ShortcutRow(
                                    icon = Icons.Default.Replay,
                                    tint = OrangeStreak,
                                    title = "Repaso pendiente",
                                    subtitle = if (reviewDueCount == 1) "1 pregunta por afianzar" else "$reviewDueCount preguntas por afianzar",
                                    onClick = onStartReview
                                )
                            }
                            val incidentSolved = progress.lastIncidentDate == LocalDate.now().toString()
                            ShortcutRow(
                                icon = Icons.Default.NotificationsActive,
                                tint = if (incidentSolved) GreenSuccess else RedHeart,
                                title = "Incidente del día",
                                subtitle = if (incidentSolved) "Resuelto con rango ${progress.lastIncidentRank}" else "Un servidor ha caído y estás de guardia",
                                onClick = onOpenMissions
                            )
                            ShortcutRow(
                                icon = Icons.Default.Troubleshoot,
                                tint = GreenSuccess,
                                title = "Misiones SysAdmin",
                                subtitle = "${progress.completedMissions.size} de ${SysAdminMissions.allMissions.size} incidentes resueltos",
                                onClick = onOpenMissions
                            )
                        }
                    }
                    item(key = "levels") {
                        LevelSelector(
                            selectedId = level.id,
                            isLevelUnlocked = isLevelUnlocked,
                            onSelect = { selectedLevelId = it }
                        )
                    }
                    item(key = "summary_${level.id}") {
                        if (levelUnlocked) {
                            LevelSummary(
                                level = level,
                                progress = progress,
                                allExpanded = expandedUnits.size == level.units.size,
                                onToggleAll = {
                                    expandedUnits = if (expandedUnits.size == level.units.size) emptySet()
                                    else level.units.map { it.id }.toSet()
                                }
                            )
                        } else {
                            LockedLevelCard(level)
                        }
                    }
                    items(rows, key = { it.key }, contentType = { it::class }) { row ->
                        when (row) {
                            is PathRow.Header -> UnitHeader(
                                unit = row.unit,
                                progress = progress,
                                isUnlocked = row.unit.lessons.any { isLessonUnlocked(it.id) },
                                isExpanded = row.unit.id in expandedUnits,
                                onToggle = {
                                    expandedUnits = if (row.unit.id in expandedUnits) expandedUnits - row.unit.id
                                    else expandedUnits + row.unit.id
                                }
                            )
                            is PathRow.Node -> LessonNode(
                                row = row,
                                isCompleted = row.lesson.id in progress.completedLessons,
                                isUnlocked = isLessonUnlocked(row.lesson.id),
                                isTarget = row.lesson.id == targetLesson?.id,
                                crowns = getCrowns(row.lesson.id),
                                labelWidth = windowInfo.lessonNodeWidth,
                                onClick = { onLessonClick(row.lesson.id) }
                            )
                        }
                    }
                }

                // Atajo para volver a la lección en curso cuando queda fuera de pantalla
                val direction by remember(targetRow) {
                    derivedStateOf {
                        val visible = listState.layoutInfo.visibleItemsInfo
                        val target = headerCount + targetRow
                        when {
                            targetRow < 0 || visible.isEmpty() || listState.firstVisibleItemIndex < 2 -> 0
                            target < visible.first().index -> -1
                            target > visible.last().index -> 1
                            else -> 0
                        }
                    }
                }
                BackToLessonButton(
                    direction = direction,
                    onClick = { scope.launch { listState.animateScrollToItem(headerCount + targetRow, -300) } },
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp)
                )
            }
        }
    }
}

private sealed interface PathRow {
    val key: String

    data class Header(val unit: CourseUnit) : PathRow {
        override val key get() = "unit_${unit.id}"
    }

    data class Node(val lesson: Lesson, val prevX: Float?, val x: Float, val nextX: Float?) : PathRow {
        override val key get() = "lesson_${lesson.id}"
    }
}

/** Desplazamiento horizontal de cada nodo (en dp): el camino serpentea en ciclos de ocho lecciones. */
private val PATH_WAVE = floatArrayOf(0f, 40f, 58f, 40f, 0f, -40f, -58f, -40f)

private fun buildPathRows(level: CourseLevel, expanded: Set<String>): List<PathRow> = buildList {
    level.units.forEach { unit ->
        add(PathRow.Header(unit))
        if (unit.id in expanded) {
            unit.lessons.forEachIndexed { i, lesson ->
                add(
                    PathRow.Node(
                        lesson = lesson,
                        prevX = if (i > 0) PATH_WAVE[(i - 1) % 8] else null,
                        x = PATH_WAVE[i % 8],
                        nextX = if (i < unit.lessons.lastIndex) PATH_WAVE[(i + 1) % 8] else null
                    )
                )
            }
        }
    }
}

@Composable
private fun StatsBar(progress: UserProgress, heartCountdownMs: Long, horizontalPadding: Dp) {
    val isOwner = progress.isOwnerTokenActive
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = horizontalPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Stat(Icons.Default.Star, "Nv ${progress.level}", LinuxPurpleLight, "Nivel ${progress.level}")
        Stat(
            Icons.Default.LocalFireDepartment, "${progress.activeStreak}",
            if (progress.activeStreak > 0) OrangeStreak else LockedGray,
            "Racha de ${plural(progress.activeStreak, "día", "días")}"
        )
        Stat(Icons.Default.Bolt, "${progress.xp}", BlueXp, "${progress.xp} puntos de experiencia")
        Stat(
            icon = Icons.Default.Favorite,
            value = when {
                isOwner -> "∞"
                heartCountdownMs > 0L -> "${progress.hearts} · ${formatHeartCountdown(heartCountdownMs)}"
                else -> "${progress.hearts}"
            },
            color = RedHeart,
            description = if (isOwner) "Vidas infinitas" else "${progress.hearts} de ${ProgressRepository.MAX_HEARTS} vidas"
        )
    }
}

@Composable
private fun Stat(icon: ImageVector, value: String, color: Color, description: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = description }
    ) {
        Icon(icon, null, tint = color, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(5.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontFamily = JetBrainsMono, color = color, maxLines = 1)
    }
}

@Composable
private fun ContinueCard(
    lesson: Lesson?,
    isCompleted: Boolean,
    isFirstLesson: Boolean,
    todayXp: Int,
    onStart: () -> Unit
) {
    val goal = ProgressRepository.DAILY_XP_GOAL
    val goalReached = todayXp >= goal

    Panel(color = LinuxPurpleGlow, padding = 20.dp) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        lesson == null -> "Nivel bloqueado"
                        isCompleted -> "Repasa esta lección"
                        isFirstLesson -> "Tu primera lección"
                        else -> "Sigue donde lo dejaste"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = LinuxPurpleLight
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    lesson?.title ?: "Termina el nivel anterior",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    lesson?.description ?: "Elige un nivel desbloqueado para continuar.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary.copy(alpha = 0.75f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            Tux(width = 84.dp, mood = if (goalReached) TuxMood.Happy else TuxMood.Neutral)
        }
        if (lesson != null) {
            Spacer(Modifier.height(16.dp))
            KeyButton(
                text = if (isCompleted) "Repasar lección" else if (isFirstLesson) "Empezar" else "Continuar",
                icon = Icons.Default.PlayArrow,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                if (goalReached) "Meta de hoy cumplida" else "Meta de hoy",
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary.copy(alpha = 0.85f)
            )
            Text(
                "$todayXp / $goal XP",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = JetBrainsMono,
                color = if (goalReached) GreenSuccess else LinuxAccent
            )
        }
        Spacer(Modifier.height(8.dp))
        ProgressTrack(
            fraction = todayXp.toFloat() / goal,
            color = if (goalReached) GreenSuccess else LinuxAccent,
            track = Color(0xFF3C3268)
        )
    }
}

@Composable
private fun ShortcutRow(icon: ImageVector, tint: Color, title: String, subtitle: String, onClick: () -> Unit) {
    Panel(padding = 14.dp, onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(icon, tint)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(
                Icons.Default.KeyboardArrowDown, null, tint = TextSecondary,
                modifier = Modifier.rotate(-90f)
            )
        }
    }
}

@Composable
private fun LevelSelector(selectedId: String, isLevelUnlocked: (String) -> Boolean, onSelect: (String) -> Unit) {
    val state = rememberLazyListState(CourseData.levels.indexOfFirst { it.id == selectedId }.coerceAtLeast(0))
    LazyRow(
        state = state,
        modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(CourseData.levels, key = { _, l -> l.id }) { _, level ->
            val selected = level.id == selectedId
            val unlocked = isLevelUnlocked(level.id)
            val content = when {
                selected -> Color.White
                unlocked -> TextPrimary
                else -> LockedGray
            }
            Surface(
                selected = selected,
                onClick = { onSelect(level.id) },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) LinuxPurple else LinuxCard
            ) {
                Row(
                    Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        if (unlocked) levelIcon(level.id) else Icons.Default.Lock,
                        null, tint = content, modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(level.title, style = MaterialTheme.typography.titleSmall, color = content)
                }
            }
        }
    }
}

@Composable
private fun LevelSummary(level: CourseLevel, progress: UserProgress, allExpanded: Boolean, onToggleAll: () -> Unit) {
    val total = level.allLessons.size
    val done = level.allLessons.count { it.id in progress.completedLessons }
    Column(Modifier.padding(top = 18.dp, bottom = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "$done de $total lecciones",
                style = MaterialTheme.typography.titleSmall,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                if (allExpanded) "Contraer todo" else "Ver todo",
                style = MaterialTheme.typography.labelMedium,
                color = LinuxPurpleLight,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onToggleAll)
                    .padding(horizontal = 8.dp, vertical = 12.dp)
            )
        }
        ProgressTrack(done.toFloat() / total.coerceAtLeast(1), color = GreenSuccess, track = LinuxCard)
    }
}

@Composable
private fun LockedLevelCard(level: CourseLevel) {
    val isMastery = level.id == CourseData.LEVEL_MASTER
    Panel(modifier = Modifier.fillMaxWidth().padding(top = 18.dp), padding = 22.dp) {
        IconTile(Icons.Default.Lock, if (isMastery) LinuxAccent else LockedGray)
        Spacer(Modifier.height(14.dp))
        Text("Nivel ${level.title}", style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
        Spacer(Modifier.height(4.dp))
        Text(
            if (isMastery) "Este nivel está en preparación. Esto es lo que incluirá:"
            else "Aprueba el examen del nivel anterior para desbloquearlo. Esto es lo que aprenderás:",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
        level.units.forEach { unit ->
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(unitIcon(unit.id), null, tint = LinuxPurpleLight, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Text(unit.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
        }
    }
}

@Composable
private fun UnitHeader(
    unit: CourseUnit,
    progress: UserProgress,
    isUnlocked: Boolean,
    isExpanded: Boolean,
    onToggle: () -> Unit
) {
    val total = unit.lessons.size
    val done = unit.lessons.count { it.id in progress.completedLessons }
    val isComplete = total > 0 && done == total
    val rotation by animateFloatAsState(if (isExpanded) 180f else 0f, label = "chevron")
    val tint = when {
        isComplete -> GreenSuccess
        isUnlocked -> LinuxPurpleLight
        else -> LockedGray
    }

    Panel(
        modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
        color = if (isExpanded) LinuxCard else LinuxSurface,
        padding = 14.dp,
        onClick = onToggle
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(if (isComplete) Icons.Default.Check else unitIcon(unit.id), tint)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    unit.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isUnlocked) TextPrimary else TextSecondary
                )
                Text(
                    when {
                        total == 0 -> "Próximamente"
                        done == 0 -> if (total == 1) "1 lección" else "$total lecciones"
                        else -> "$done de $total lecciones"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isComplete) GreenSuccess else TextSecondary
                )
            }
            Icon(
                Icons.Default.KeyboardArrowDown,
                if (isExpanded) "Contraer" else "Expandir",
                tint = TextSecondary,
                modifier = Modifier.rotate(rotation)
            )
        }
        if (isExpanded && unit.description.isNotBlank()) {
            Text(
                unit.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    }
}

@Composable
private fun LessonNode(
    row: PathRow.Node,
    isCompleted: Boolean,
    isUnlocked: Boolean,
    isTarget: Boolean,
    crowns: Int,
    labelWidth: Dp,
    onClick: () -> Unit
) {
    val lesson = row.lesson
    val isCheckpoint = lesson.type == LessonType.CHECKPOINT
    val tone = when {
        !isUnlocked -> KeyTone.Neutral
        isCheckpoint -> KeyTone.Accent
        isCompleted -> KeyTone.Success
        else -> KeyTone.Primary
    }
    val icon = when {
        !isUnlocked -> Icons.Default.Lock
        isCheckpoint -> Icons.Default.EmojiEvents
        isCompleted -> Icons.Default.Check
        else -> Icons.Default.PlayArrow
    }
    val nodeSize = if (isTarget || isCheckpoint) 76.dp else 64.dp
    val trailColor = if (isCompleted) GreenSuccess.copy(alpha = 0.55f) else LinuxBorder

    Box(
        Modifier
            .fillMaxWidth()
            .drawBehind {
                // Tramo del camino que pasa por este nodo, de borde a borde de la fila
                val cx = size.width / 2
                val stroke = Stroke(6.dp.toPx(), cap = StrokeCap.Round)
                val nodeX = cx + row.x.dp.toPx()
                val nodeY = 66.dp.toPx()
                row.prevX?.let {
                    val x = cx + ((it + row.x) / 2).dp.toPx()
                    drawPath(
                        Path().apply { moveTo(x, 0f); quadraticBezierTo(nodeX, nodeY / 3, nodeX, nodeY) },
                        if (isUnlocked) GreenSuccess.copy(alpha = 0.55f) else LinuxBorder, style = stroke
                    )
                }
                row.nextX?.let {
                    val x = cx + ((it + row.x) / 2).dp.toPx()
                    drawPath(
                        Path().apply { moveTo(nodeX, nodeY); quadraticBezierTo(nodeX, size.height * 0.8f, x, size.height) },
                        trailColor, style = stroke
                    )
                }
            }
            .padding(top = 22.dp, bottom = 18.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.offset(x = row.x.dp).widthIn(max = labelWidth)
        ) {
            Box(Modifier.height(88.dp), contentAlignment = Alignment.Center) {
                if (isTarget) TargetHalo(nodeSize)
                NodeKey(icon, tone, nodeSize, isUnlocked, lesson.title, onClick)
            }
            Spacer(Modifier.height(8.dp))
            // Fondo opaco: el camino pasa por detrás del texto sin cruzarlo
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.background(LinuxBackground, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    lesson.title,
                    style = MaterialTheme.typography.titleSmall,
                    textAlign = TextAlign.Center,
                    color = if (isUnlocked) TextPrimary else LockedGray
                )
                if (crowns > 0) {
                    Row(
                        Modifier.padding(top = 3.dp).semantics(mergeDescendants = true) {
                            contentDescription = "$crowns de ${ProgressRepository.MAX_CROWNS} coronas"
                        }
                    ) {
                        repeat(ProgressRepository.MAX_CROWNS) { i ->
                            Icon(
                                Icons.Default.Star, null,
                                tint = if (i < crowns) LinuxAccent else LinuxBorder,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else if (isUnlocked) {
                    Text(
                        if (isCheckpoint) "Examen · +${lesson.xpReward} XP" else "+${lesson.xpReward} XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun NodeKey(
    icon: ImageVector,
    tone: KeyTone,
    size: Dp,
    enabled: Boolean,
    label: String,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val sink by animateDpAsState(if (pressed) 6.dp else 0.dp, tween(70), label = "node")
    Box(
        Modifier
            .size(size)
            .drawBehind {
                drawCircle(tone.edge, center = center + Offset(0f, 6.dp.toPx()))
            }
            .offset(y = sink)
            .clip(CircleShape)
            .background(tone.face)
            .clickable(interaction, null, enabled, label, Role.Button, onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            contentDescription = if (enabled) label else "$label, bloqueada",
            tint = if (enabled) tone.content else LockedGray,
            modifier = Modifier.size(size * if (enabled) 0.48f else 0.34f)
        )
    }
}

/** Anillo que respira alrededor de la lección en curso; solo existe uno en pantalla. */
@Composable
private fun TargetHalo(nodeSize: Dp) {
    val pulse by rememberInfiniteTransition(label = "halo").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "halo"
    )
    Box(
        Modifier.size(nodeSize).drawBehind {
            drawCircle(
                LinuxAccent.copy(alpha = 0.9f - 0.5f * pulse),
                radius = size.minDimension / 2 + (7 + 4 * pulse).dp.toPx(),
                center = center + Offset(0f, 3.dp.toPx()),
                style = Stroke(4.dp.toPx())
            )
        }
    )
}

@Composable
private fun BackToLessonButton(direction: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    AnimatedVisibility(
        visible = direction != 0,
        enter = fadeIn() + slideInVertically { it },
        exit = fadeOut() + slideOutVertically { it },
        modifier = modifier
    ) {
        Surface(onClick = onClick, shape = CircleShape, color = LinuxAccent, shadowElevation = 8.dp) {
            Row(
                Modifier.padding(horizontal = 18.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    if (direction < 0) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                    null, tint = TextOnAccent, modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Ir a mi lección", style = MaterialTheme.typography.labelLarge, color = TextOnAccent)
            }
        }
    }
}
