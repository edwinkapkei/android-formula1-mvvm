package com.edwinkapkei.formula1.views.drivers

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.edwinkapkei.formula1.data.model.driver.Driver
import com.edwinkapkei.formula1.data.model.driver.DriverAndImage
import com.edwinkapkei.formula1.data.model.driver.DriverStanding
import com.edwinkapkei.formula1.resources.Res
import com.edwinkapkei.formula1.resources.points
import com.edwinkapkei.formula1.resources.racing_helmet_blue
import com.edwinkapkei.formula1.utilities.CustomDateFormatter.getCurrentYear
import com.edwinkapkei.formula1.views.common.ErrorDialog
import com.edwinkapkei.formula1.views.common.LoadingScreen
import com.edwinkapkei.formula1.views.common.OfflineBanner
import com.edwinkapkei.formula1.views.theme.Formula1Theme
import com.edwinkapkei.formula1.views.viewmodel.DriversViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriversScreen(viewModel: DriversViewModel = koinViewModel<DriversViewModel>()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getCurrentDrivers(getCurrentYear())
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (uiState.isOffline && uiState.drivers.isNotEmpty()) {
            OfflineBanner(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }

        PullToRefreshBox(
            isRefreshing = uiState.isLoading && uiState.drivers.isNotEmpty(),
            onRefresh = { viewModel.getCurrentDrivers(getCurrentYear()) },
            modifier = Modifier.fillMaxSize().weight(1f),
        ) {
            if (uiState.isLoading && uiState.drivers.isEmpty()) {
                LoadingScreen()
            } else {
                DriversList(uiState.drivers)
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

@Composable
fun DriversList(drivers: List<DriverAndImage>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(drivers) { index, driver ->
            DriverItem(index + 1, driver)
        }
    }
}

@Composable
fun DriverItem(rank: Int, driverAndImage: DriverAndImage) {
    val driver = driverAndImage.driverStanding.driver
    val points = driverAndImage.driverStanding.points

    val rankBgColor =
        when (rank) {
            1 -> Color(0xFFFFD700) // Gold
            2 -> Color(0xFFC0C0C0) // Silver
            3 -> Color(0xFFCD7F32) // Bronze
            else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        }

    val rankTextColor =
        when (rank) {
            1 -> Color(0xFF3E2723) // Dark brown for contrast on Gold
            2 -> Color(0xFF212121) // Dark grey for contrast on Silver
            3 -> Color.White // White for contrast on Bronze
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Rank Circle
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(rankBgColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rank.toString(),
                    style =
                        MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = rankTextColor,
                            fontSize = 14.sp,
                        ),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Driver Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${driver.givenName} ${driver.familyName}",
                    style =
                        MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Points Badge - High Impact "Pop"
                Box(
                    modifier =
                        Modifier.clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.points, points).uppercase(),
                        style =
                            MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            // Driver Image
            Box(
                modifier =
                    Modifier.size(70.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            brush =
                                Brush.verticalGradient(
                                    colors =
                                        listOf(
                                            Color.Transparent,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                        )
                                )
                        )
            ) {
                AsyncImage(
                    model = driverAndImage.driverImageUrl,
                    contentDescription = "driver image",
                    placeholder = painterResource(Res.drawable.racing_helmet_blue),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewDriversList() {
    Formula1Theme {
        DriversList(drivers = getSampleDrivers())
    }
}

fun getSampleDrivers(): List<DriverAndImage> {
    return listOf(
        DriverAndImage(
            driverStanding =
                DriverStanding(
                    driver =
                        Driver(
                            driverId = "max_verstappen",
                            familyName = "Verstappen",
                            givenName = "Max",
                        ),
                    points = "454",
                    position = "1",
                    positionText = "1",
                ),
            driverImageUrl = "https://example.com/verstappen.png",
        ),
        DriverAndImage(
            driverStanding =
                DriverStanding(
                    driver =
                        Driver(
                            driverId = "hamilton",
                            familyName = "Hamilton",
                            givenName = "Lewis",
                        ),
                    points = "240",
                    position = "2",
                    positionText = "2",
                ),
            driverImageUrl = "https://example.com/hamilton.png",
        ),
        DriverAndImage(
            driverStanding =
                DriverStanding(
                    driver =
                        Driver(
                            driverId = "norris",
                            familyName = "Norris",
                            givenName = "Lando",
                        ),
                    points = "200",
                    position = "3",
                    positionText = "3",
                ),
            driverImageUrl = "https://example.com/norris.png",
        ),
        DriverAndImage(
            driverStanding =
                DriverStanding(
                    driver =
                        Driver(
                            driverId = "leclerc",
                            familyName = "Leclerc",
                            givenName = "Charles",
                        ),
                    points = "180",
                    position = "4",
                    positionText = "4",
                ),
            driverImageUrl = "https://example.com/leclerc.png",
        ),
    )
}
