package com.edwinkapkei.formula1.views.schedule

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.edwinkapkei.formula1.data.model.schedule.Circuit
import com.edwinkapkei.formula1.data.model.schedule.FirstPractice
import com.edwinkapkei.formula1.data.model.schedule.Location
import com.edwinkapkei.formula1.data.model.schedule.Qualifying
import com.edwinkapkei.formula1.data.model.schedule.Race
import com.edwinkapkei.formula1.data.model.schedule.SecondPractice
import com.edwinkapkei.formula1.data.model.schedule.Sprint
import com.edwinkapkei.formula1.data.model.schedule.ThirdPractice
import com.edwinkapkei.formula1.utilities.CustomDateFormatter
import com.edwinkapkei.formula1.utilities.CustomDateFormatter.getCurrentYear
import com.edwinkapkei.formula1.views.common.ErrorDialog
import com.edwinkapkei.formula1.views.common.LoadingScreen
import com.edwinkapkei.formula1.views.common.OfflineBanner
import com.edwinkapkei.formula1.views.theme.Formula1Theme
import com.edwinkapkei.formula1.views.viewmodel.ScheduleViewModel
import org.koin.compose.viewmodel.koinViewModel

private val DoubleHeaderColor = Color(0xFF8B5CF6)
private val TripleHeaderColor = Color(0xFFFF6B35)

enum class BackToBackType {
    DOUBLE_HEADER,
    TRIPLE_HEADER,
}

data class BackToBackInfo(
    val type: BackToBackType,
    val positionInChain: Int,
    val chainSize: Int,
    val daysSincePrevious: Long?,
)

/**
 * Groups consecutive races (already date-ordered) whose gap is 1-7 days into a back-to-back chain.
 * A chain of 2 is a double header, 3+ is a triple header.
 */
private fun computeBackToBackChain(races: List<Race>): List<BackToBackInfo?> {
    val dates = races.map { CustomDateFormatter.parseDate(it.date) }
    val result = arrayOfNulls<BackToBackInfo>(races.size)

    var chainStart = 0
    while (chainStart < races.size) {
        var chainEnd = chainStart
        while (chainEnd + 1 < races.size) {
            val current = dates[chainEnd]
            val next = dates[chainEnd + 1]
            val gap =
                if (current != null && next != null) {
                    CustomDateFormatter.daysBetween(current, next)
                } else {
                    null
                }
            if (gap != null && gap in 1..7) {
                chainEnd++
            } else {
                break
            }
        }

        val chainSize = chainEnd - chainStart + 1
        if (chainSize >= 2) {
            val type =
                if (chainSize == 2) BackToBackType.DOUBLE_HEADER else BackToBackType.TRIPLE_HEADER
            for (position in chainStart..chainEnd) {
                val daysSincePrevious =
                    if (position == chainStart) {
                        null
                    } else {
                        val previous = dates[position - 1]
                        val current = dates[position]
                        if (previous != null && current != null) {
                            CustomDateFormatter.daysBetween(previous, current)
                        } else {
                            null
                        }
                    }
                result[position] =
                    BackToBackInfo(
                        type = type,
                        positionInChain = position - chainStart + 1,
                        chainSize = chainSize,
                        daysSincePrevious = daysSincePrevious,
                    )
            }
        }

        chainStart = chainEnd + 1
    }

    return result.toList()
}

private sealed class ScheduleEntry {
    abstract val key: String

    data class RaceEntry(val race: Race, val backToBack: BackToBackInfo?) : ScheduleEntry() {
        override val key = "race-${race.season}-${race.round}"
    }

    data class ConnectorEntry(
        val type: BackToBackType?,
        val daysGap: Long,
        val beforeRound: String,
    ) : ScheduleEntry() {
        override val key = "connector-$beforeRound"
    }
}

/**
 * Interleaves a [ScheduleEntry.ConnectorEntry] between every consecutive pair of races showing the
 * gap until the next one. When that gap is also part of a back-to-back chain (see
 * [computeBackToBackChain]), the connector carries the chain's [BackToBackType] so it renders as
 * the colored "double/triple header" pill instead of the plain gap label.
 */
private fun buildScheduleEntries(races: List<Race>): List<ScheduleEntry> {
    val chain = computeBackToBackChain(races)
    val dates = races.map { CustomDateFormatter.parseDate(it.date) }
    val entries = mutableListOf<ScheduleEntry>()

    races.forEachIndexed { index, race ->
        val info = chain[index]
        if (index > 0) {
            val previous = dates[index - 1]
            val current = dates[index]
            val daysGap =
                if (previous != null && current != null) {
                    CustomDateFormatter.daysBetween(previous, current)
                } else {
                    null
                }
            if (daysGap != null) {
                val chainType = if (info != null && info.positionInChain > 1) info.type else null
                entries.add(ScheduleEntry.ConnectorEntry(chainType, daysGap, race.round))
            }
        }
        entries.add(ScheduleEntry.RaceEntry(race, info))
    }

    return entries
}

private fun formatGapLabel(daysGap: Long): String {
    return when {
        daysGap == 1L -> "1 DAY LATER"
        daysGap % 7 == 0L && daysGap / 7 == 1L -> "1 WEEK LATER"
        daysGap % 7 == 0L -> "${daysGap / 7} WEEKS LATER"
        else -> "$daysGap DAYS LATER"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(viewModel: ScheduleViewModel = koinViewModel<ScheduleViewModel>()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getCurrentSchedule(getCurrentYear())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (uiState.isOffline && uiState.races.isNotEmpty()) {
            OfflineBanner(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }

        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.races.isNotEmpty(),
            onRefresh = { viewModel.getCurrentSchedule(getCurrentYear()) },
            modifier = Modifier.fillMaxSize().weight(1f),
        ) {
            if (uiState.isLoading && uiState.races.isEmpty()) {
                LoadingScreen()
            } else {
                ScheduleList(uiState.races)
            }
        }
    }

    uiState.error?.let { message ->
        ErrorDialog(
            errorMessage = message,
            onDismiss = { viewModel.clearError() },
        )
    }
}

/**
 * [LazyListState.animateScrollToItem] only genuinely animates the last short stretch of a long
 * scroll — for distant targets it snaps most of the way there first (Compose avoids measuring every
 * skipped item) and the jump reads as a snap rather than a scroll. Chaining several
 * [LazyListState.animateScrollToItem] hops avoids the snap but each hop decelerates to a full stop
 * before the next starts, which reads as stutter rather than one motion.
 *
 * [animateScrollBy] is pixel-based rather than item-based, so it animates every frame of the scroll
 * continuously regardless of distance (the same primitive a real fling uses). It needs a target
 * distance in pixels up front, which [entries] doesn't give directly — item heights vary (race
 * cards vs. connector rows) — so the distance is estimated from the actual measured height of
 * whichever race/connector rows are currently on screen, applied per entry type across the whole
 * hop.
 */
private suspend fun LazyListState.smoothScrollToItem(
    targetIndex: Int,
    entries: List<ScheduleEntry>,
    density: Density,
) {
    val from = firstVisibleItemIndex
    if (from == targetIndex) return

    val visible = layoutInfo.visibleItemsInfo
    val raceHeightPx =
        visible
            .firstOrNull { entries.getOrNull(it.index) is ScheduleEntry.RaceEntry }
            ?.size
            ?.toFloat() ?: with(density) { 150.dp.toPx() }
    val connectorHeightPx =
        visible
            .firstOrNull { entries.getOrNull(it.index) is ScheduleEntry.ConnectorEntry }
            ?.size
            ?.toFloat() ?: with(density) { 32.dp.toPx() }
    val spacingPx = with(density) { 16.dp.toPx() }

    val ascending = targetIndex > from
    val range = if (ascending) from until targetIndex else targetIndex until from
    val distancePx =
        range
            .sumOf { index ->
                val itemHeight =
                    if (entries.getOrNull(index) is ScheduleEntry.ConnectorEntry) connectorHeightPx
                    else raceHeightPx
                (itemHeight + spacingPx).toDouble()
            }
            .toFloat() - firstVisibleItemScrollOffset

    val durationMillis = (distancePx / 3f).toInt().coerceIn(400, 1600)
    animateScrollBy(
        value = if (ascending) distancePx else -distancePx,
        animationSpec = tween(durationMillis = durationMillis, easing = FastOutSlowInEasing),
    )
}

@Composable
fun ScheduleList(races: List<Race>) {
    val entries = remember(races) { buildScheduleEntries(races) }
    val listState = rememberLazyListState()
    var hasScrolledToNextRace by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    LaunchedEffect(entries) {
        if (!hasScrolledToNextRace && entries.isNotEmpty()) {
            val nextRaceIndex = entries.indexOfFirst {
                it is ScheduleEntry.RaceEntry &&
                    !CustomDateFormatter.isRaceCompleted(it.race.date, it.race.time)
            }
            if (nextRaceIndex >= 0) {
                listState.smoothScrollToItem(nextRaceIndex, entries, density)
            }
            hasScrolledToNextRace = true
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp),
    ) {
        items(entries, key = { it.key }) { entry ->
            when (entry) {
                is ScheduleEntry.RaceEntry -> RaceItem(entry.race, entry.backToBack)
                is ScheduleEntry.ConnectorEntry -> BackToBackConnector(entry.type, entry.daysGap)
            }
        }
    }
}

@Composable
private fun BackToBackConnector(type: BackToBackType?, daysGap: Long) {
    val label = formatGapLabel(daysGap)
    val color =
        when (type) {
            BackToBackType.DOUBLE_HEADER -> DoubleHeaderColor
            BackToBackType.TRIPLE_HEADER -> TripleHeaderColor
            null -> MaterialTheme.colorScheme.onSurfaceVariant
        }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.width(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier =
                    Modifier.width(2.dp)
                        .height(20.dp)
                        .background(color.copy(alpha = if (type != null) 0.4f else 0.25f))
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        if (type != null) {
            Box(
                modifier =
                    Modifier.clip(RoundedCornerShape(8.dp))
                        .background(color.copy(alpha = 0.12f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(12.dp),
                        tint = color,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = color,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Default.Schedule,
                contentDescription = null,
                modifier = Modifier.size(11.dp),
                tint = color.copy(alpha = 0.7f),
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = color.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun ScheduleBadge(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    contentColor: Color,
) {
    Box(
        modifier =
            Modifier.clip(RoundedCornerShape(4.dp))
                .background(backgroundColor)
                .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(10.dp),
                tint = contentColor,
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                color = contentColor,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun RaceItem(race: Race, backToBack: BackToBackInfo? = null) {
    val date = CustomDateFormatter.parseDate(race.date)
    val day = date?.let { CustomDateFormatter.formatDay(it) } ?: "--"
    val month = date?.let { CustomDateFormatter.formatMonth(it) } ?: "???"
    val localTime = race.time?.let { CustomDateFormatter.formatLocalTime(it) } ?: ""
    val isCompleted = CustomDateFormatter.isRaceCompleted(race.date, race.time)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (isCompleted) {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    }
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Date Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier =
                    Modifier.clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCompleted) {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 10.dp)
                        .width(48.dp),
            ) {
                Text(
                    text = month,
                    style = MaterialTheme.typography.labelSmall,
                    color =
                        if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = day,
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                        ),
                    color =
                        if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.onPrimary,
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info Section
            Column(modifier = Modifier.weight(1f)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "ROUND ${race.round}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color =
                            if (isCompleted) MaterialTheme.colorScheme.outline
                            else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )

                    if (race.sprint != null) {
                        ScheduleBadge(
                            text = "SPRINT",
                            icon = Icons.Default.Timer,
                            backgroundColor = Color(0xFFFFEB3B).copy(alpha = 0.25f),
                            contentColor = Color(0xFFD4A017),
                        )
                    }

                    if (backToBack != null) {
                        val color =
                            if (backToBack.type == BackToBackType.DOUBLE_HEADER) {
                                DoubleHeaderColor
                            } else {
                                TripleHeaderColor
                            }
                        val label =
                            if (backToBack.type == BackToBackType.DOUBLE_HEADER) {
                                "DOUBLE HEADER"
                            } else {
                                "TRIPLE HEADER"
                            }
                        ScheduleBadge(
                            text = label,
                            icon = Icons.Default.Bolt,
                            backgroundColor = color.copy(alpha = 0.18f),
                            contentColor = color,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = race.raceName,
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color =
                                if (isCompleted)
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                else MaterialTheme.colorScheme.onSurface,
                        ),
                    maxLines = 1,
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Location
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = race.circuit.location.country,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Time
                    if (localTime.isNotEmpty() && !isCompleted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = localTime,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            if (isCompleted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                    modifier = Modifier.size(24.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = "Upcoming",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewScheduleList() {
    Formula1Theme {
        ScheduleList(races = getSchedule())
    }
}

fun getSchedule(): List<Race> {
    return listOf(
        Race(
            circuit =
                Circuit(
                    circuitId = "albert_park",
                    circuitName = "Albert Park Grand Prix Circuit",
                    location =
                        Location(
                            lat = "-37.8497",
                            long = "144.968",
                            locality = "Melbourne",
                            country = "Australia",
                        ),
                    url = "https://en.wikipedia.org/wiki/Melbourne_Grand_Prix_Circuit",
                ),
            date = "2025-03-16",
            firstPractice =
                FirstPractice(
                    date = "2025-03-14",
                    time = "02:30:00Z",
                ),
            qualifying =
                Qualifying(
                    date = "2025-03-15",
                    time = "06:00:00Z",
                ),
            raceName = "Australian Grand Prix",
            round = "1",
            season = "2025",
            secondPractice =
                SecondPractice(
                    date = "2025-03-14",
                    time = "06:00:00Z",
                ),
            sprint = null,
            thirdPractice =
                ThirdPractice(
                    date = "2025-03-15",
                    time = "02:30:00Z",
                ),
            time = "05:00:00Z",
            url = "https://en.wikipedia.org/wiki/2025_Australian_Grand_Prix",
        ),
        Race(
            circuit =
                Circuit(
                    circuitId = "suzuka",
                    circuitName = "Suzuka International Racing Course",
                    location =
                        Location(
                            lat = "34.8431",
                            long = "136.541",
                            locality = "Suzuka",
                            country = "Japan",
                        ),
                    url = "https://en.wikipedia.org/wiki/Suzuka_International_Racing_Course",
                ),
            date = "2025-03-23",
            raceName = "Japanese Grand Prix",
            round = "2",
            season = "2025",
            sprint = null,
            time = "05:00:00Z",
            url = "https://en.wikipedia.org/wiki/2025_Japanese_Grand_Prix",
        ),
        Race(
            circuit =
                Circuit(
                    circuitId = "bahrain",
                    circuitName = "Bahrain International Circuit",
                    location =
                        Location(
                            lat = "26.0325",
                            long = "50.5106",
                            locality = "Sakhir",
                            country = "Bahrain",
                        ),
                    url = "https://en.wikipedia.org/wiki/Bahrain_International_Circuit",
                ),
            date = "2025-03-30",
            raceName = "Bahrain Grand Prix",
            round = "3",
            season = "2025",
            sprint =
                Sprint(
                    date = "2025-03-29",
                    time = "15:00:00Z",
                ),
            time = "15:00:00Z",
            url = "https://en.wikipedia.org/wiki/2025_Bahrain_Grand_Prix",
        ),
        Race(
            circuit =
                Circuit(
                    circuitId = "silverstone",
                    circuitName = "Silverstone Circuit",
                    location =
                        Location(
                            lat = "52.0786",
                            long = "-1.0169",
                            locality = "Silverstone",
                            country = "UK",
                        ),
                    url = "https://en.wikipedia.org/wiki/Silverstone_Circuit",
                ),
            date = "2025-07-06",
            firstPractice =
                FirstPractice(
                    date = "2025-07-04",
                    time = "11:30:00Z",
                ),
            qualifying =
                Qualifying(
                    date = "2025-07-05",
                    time = "14:00:00Z",
                ),
            raceName = "British Grand Prix",
            round = "12",
            season = "2025",
            secondPractice =
                SecondPractice(
                    date = "2025-07-04",
                    time = "15:00:00Z",
                ),
            sprint =
                Sprint(
                    date = "2025-07-05",
                    time = "11:00:00Z",
                ),
            thirdPractice = null,
            time = "14:00:00Z",
            url = "https://en.wikipedia.org/wiki/2025_British_Grand_Prix",
        ),
    )
}
