package com.edwinkapkei.formula1.views.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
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
import com.edwinkapkei.formula1.views.theme.Formula1Theme
import com.edwinkapkei.formula1.views.viewmodel.ScheduleViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = koinViewModel<ScheduleViewModel>()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getCurrentSchedule(getCurrentYear())
    }

    PullToRefreshBox(
        isRefreshing = uiState.isLoading && uiState.races.isNotEmpty(),
        onRefresh = { viewModel.getCurrentSchedule(getCurrentYear()) },
        modifier = Modifier.fillMaxSize()
    ) {
        if (uiState.isLoading && uiState.races.isEmpty()) {
            LoadingScreen()
        } else {
            ScheduleList(uiState.races)
        }
    }

    uiState.error?.let { message ->
        ErrorDialog(
            errorMessage = message,
            onDismiss = { viewModel.clearError() }
        )
    }
}

@Composable
fun ScheduleList(races: List<Race>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(races) { race ->
            RaceItem(race)
        }
    }
}

@Composable
fun RaceItem(race: Race) {
    val date = CustomDateFormatter.parseDate(race.date)
    val day = date?.let { CustomDateFormatter.formatDay(it) } ?: "--"
    val month = date?.let { CustomDateFormatter.formatMonth(it) } ?: "???"
    val localTime = race.time?.let { CustomDateFormatter.formatLocalTime(it) } ?: ""
    val isCompleted = CustomDateFormatter.isRaceCompleted(race.date, race.time)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCompleted) {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Date Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isCompleted) {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .width(48.dp)
            ) {
                Text(
                    text = month,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = day,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    ),
                    color = if (isCompleted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info Section
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ROUND ${race.round}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = if (isCompleted) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    if (race.sprint != null) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFFFEB3B).copy(alpha = 0.25f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(10.dp),
                                    tint = Color(0xFFD4A017)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "SPRINT",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color(0xFFD4A017),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = race.raceName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f) else MaterialTheme.colorScheme.onSurface
                    ),
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Location
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = race.circuit.location.country,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Time
                    if (localTime.isNotEmpty() && !isCompleted) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(12.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = localTime,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                    modifier = Modifier.size(24.dp)
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Flag,
                    contentDescription = "Upcoming",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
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
            circuit = Circuit(
                circuitId = "albert_park",
                circuitName = "Albert Park Grand Prix Circuit",
                location = Location(
                    lat = "-37.8497",
                    long = "144.968",
                    locality = "Melbourne",
                    country = "Australia"
                ),
                url = "https://en.wikipedia.org/wiki/Melbourne_Grand_Prix_Circuit"
            ),
            date = "2025-03-16",
            firstPractice = FirstPractice(
                date = "2025-03-14",
                time = "02:30:00Z"
            ),
            qualifying = Qualifying(
                date = "2025-03-15",
                time = "06:00:00Z"
            ),
            raceName = "Australian Grand Prix",
            round = "1",
            season = "2025",
            secondPractice = SecondPractice(
                date = "2025-03-14",
                time = "06:00:00Z"
            ),
            sprint = null,
            thirdPractice = ThirdPractice(
                date = "2025-03-15",
                time = "02:30:00Z"
            ),
            time = "05:00:00Z",
            url = "https://en.wikipedia.org/wiki/2025_Australian_Grand_Prix"
        ),
        Race(
            circuit = Circuit(
                circuitId = "silverstone",
                circuitName = "Silverstone Circuit",
                location = Location(
                    lat = "52.0786",
                    long = "-1.0169",
                    locality = "Silverstone",
                    country = "UK"
                ),
                url = "https://en.wikipedia.org/wiki/Silverstone_Circuit"
            ),
            date = "2025-07-06",
            firstPractice = FirstPractice(
                date = "2025-07-04",
                time = "11:30:00Z"
            ),
            qualifying = Qualifying(
                date = "2025-07-05",
                time = "14:00:00Z"
            ),
            raceName = "British Grand Prix",
            round = "12",
            season = "2025",
            secondPractice = SecondPractice(
                date = "2025-07-04",
                time = "15:00:00Z"
            ),
            sprint = Sprint(
                date = "2025-07-05",
                time = "11:00:00Z"
            ),
            thirdPractice = null,
            time = "14:00:00Z",
            url = "https://en.wikipedia.org/wiki/2025_British_Grand_Prix"
        )
    )
}
