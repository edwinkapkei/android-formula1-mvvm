package com.edwinkapkei.formula1.views

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.edwinkapkei.formula1.resources.Res
import com.edwinkapkei.formula1.resources.account_group
import com.edwinkapkei.formula1.resources.app_name
import com.edwinkapkei.formula1.resources.baseline_today_24
import com.edwinkapkei.formula1.resources.drivers
import com.edwinkapkei.formula1.resources.racing_helmet
import com.edwinkapkei.formula1.resources.schedule
import com.edwinkapkei.formula1.resources.teams
import com.edwinkapkei.formula1.views.constructors.TeamsScreen
import com.edwinkapkei.formula1.views.drivers.DriversScreen
import com.edwinkapkei.formula1.views.schedule.ScheduleScreen
import com.edwinkapkei.formula1.views.theme.Formula1Theme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun App() {
    val systemTheme = isSystemInDarkTheme()
    var isDarkMode by rememberSaveable { mutableStateOf(systemTheme) }

    Formula1Theme(darkTheme = isDarkMode) {
        DashboardNavigationBar(
            isDarkMode = isDarkMode,
            onThemeToggle = { isDarkMode = !isDarkMode },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardNavigationBar(
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit,
) {
    val navController = rememberNavController()
    val startDestination = DashboardRoutes.Schedule
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    Scaffold(
        modifier = Modifier,
        topBar = {
            TopAppBar(
                modifier = Modifier.shadow(elevation = 4.dp),
                title = {
                    Text(
                        text = stringResource(Res.string.app_name),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                },
                actions = {
                    IconButton(onClick = onThemeToggle) {
                        Crossfade(
                            targetState = isDarkMode,
                            animationSpec = tween(durationMillis = 500),
                            label = "ThemeToggleAnimation",
                        ) { dark ->
                            Icon(
                                imageVector =
                                    if (dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription =
                                    if (dark) "Switch to Light Mode" else "Switch to Dark Mode",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.shadow(8.dp),
                windowInsets = NavigationBarDefaults.windowInsets,
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp,
            ) {
                DashboardRoutes.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(route = destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(destination.icon),
                                contentDescription = destination.contentDescription,
                            )
                        },
                        label = { Text(stringResource(destination.label)) },
                    )
                }
            }
        },
    ) { contentPadding ->
        DashboardNavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(contentPadding),
        )
    }
}

@Composable
fun DashboardNavHost(
    navController: NavHostController,
    startDestination: DashboardRoutes,
    modifier: Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = startDestination.route,
        modifier = modifier,
    ) {
        DashboardRoutes.entries.forEach { destination ->
            composable(destination.route) {
                when (destination) {
                    DashboardRoutes.Schedule -> ScheduleScreen()
                    DashboardRoutes.Drivers -> DriversScreen()
                    DashboardRoutes.Teams -> TeamsScreen()
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewDashboardNavigationBar() {
    DashboardNavigationBar(isDarkMode = false, onThemeToggle = {})
}

enum class DashboardRoutes(
    val route: String,
    val label: StringResource,
    val icon: DrawableResource,
    val contentDescription: String,
) {
    Schedule(
        route = "schedule",
        label = Res.string.schedule,
        icon = Res.drawable.baseline_today_24,
        contentDescription = "Schedule",
    ),
    Drivers(
        route = "drivers",
        label = Res.string.drivers,
        icon = Res.drawable.racing_helmet,
        contentDescription = "Schedule",
    ),
    Teams(
        route = "teams",
        label = Res.string.teams,
        icon = Res.drawable.account_group,
        contentDescription = "Schedule",
    ),
}
