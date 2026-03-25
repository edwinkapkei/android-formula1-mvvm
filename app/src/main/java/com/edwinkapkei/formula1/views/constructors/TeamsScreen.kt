package com.edwinkapkei.formula1.views.constructors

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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.edwinkapkei.formula1.R
import com.edwinkapkei.formula1.data.model.constructor.Constructor
import com.edwinkapkei.formula1.data.model.constructor.ConstructorAndTeamCarImage
import com.edwinkapkei.formula1.data.model.constructor.ConstructorStanding
import com.edwinkapkei.formula1.utilities.CustomDateFormatter.getCurrentYear
import com.edwinkapkei.formula1.views.common.ErrorDialog
import com.edwinkapkei.formula1.views.common.LoadingScreen
import com.edwinkapkei.formula1.views.theme.Formula1Theme
import com.edwinkapkei.formula1.views.viewmodel.TeamsViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamsScreen(
    viewModel: TeamsViewModel = koinViewModel<TeamsViewModel>()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.getCurrentTeams(getCurrentYear())
    }

    PullToRefreshBox(
        isRefreshing = uiState.isLoading && uiState.teams.isNotEmpty(),
        onRefresh = { viewModel.getCurrentTeams(getCurrentYear()) },
        modifier = Modifier.fillMaxSize()
    ) {
        if (uiState.isLoading && uiState.teams.isEmpty()) {
            LoadingScreen()
        } else {
            TeamsList(uiState.teams)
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
fun TeamsList(teams: List<ConstructorAndTeamCarImage>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        itemsIndexed(teams) { index, team ->
            TeamItem(index + 1, team)
        }
    }
}

@Composable
fun TeamItem(rank: Int, teamAndImage: ConstructorAndTeamCarImage) {
    val team = teamAndImage.constructorStanding.constructor
    val points = teamAndImage.constructorStanding.points

    val rankBgColor = when (rank) {
        1 -> Color(0xFFFFD700) // Gold
        2 -> Color(0xFFC0C0C0) // Silver
        3 -> Color(0xFFCD7F32) // Bronze
        else -> MaterialTheme.colorScheme.primaryContainer
    }

    val rankTextColor = when (rank) {
        1 -> Color(0xFF3E2723)
        2 -> Color(0xFF212121)
        3 -> Color.White
        else -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Distinct Top-Left Rank Badge
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(bottomEnd = 24.dp, topStart = 28.dp))
                    .background(rankBgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = rankTextColor,
                        fontSize = 18.sp
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                // Team Information Row (Pushed right to clear the badge)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 64.dp, top = 12.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = team.name,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp,
                                letterSpacing = (-0.5).sp
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 26.sp
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp, 4.dp)
                                    .background(MaterialTheme.colorScheme.primary, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.points, points).uppercase(),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // High-Impact Team Car Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = teamAndImage.teamCarImageUrl,
                        contentDescription = "team car image",
                        placeholder = painterResource(R.drawable.steering_blue),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewTeamsList() {
    Formula1Theme {
        TeamsList(teams = getSampleTeams())
    }
}

fun getSampleTeams(): List<ConstructorAndTeamCarImage> {
    return listOf(
        ConstructorAndTeamCarImage(
            constructorStanding = ConstructorStanding(
                constructor = Constructor(
                    constructorId = "red_bull",
                    name = "Red Bull Racing"
                ),
                points = "860",
                position = "1",
                positionText = "1"
            ),
            teamCarImageUrl = "https://example.com/redbull.png"
        ),
        ConstructorAndTeamCarImage(
            constructorStanding = ConstructorStanding(
                constructor = Constructor(
                    constructorId = "mercedes",
                    name = "Mercedes"
                ),
                points = "409",
                position = "2",
                positionText = "2"
            ),
            teamCarImageUrl = "https://example.com/mercedes.png"
        ),
        ConstructorAndTeamCarImage(
            constructorStanding = ConstructorStanding(
                constructor = Constructor(
                    constructorId = "ferrari",
                    name = "Ferrari"
                ),
                points = "406",
                position = "3",
                positionText = "3"
            ),
            teamCarImageUrl = "https://example.com/ferrari.png"
        )
    )
}
