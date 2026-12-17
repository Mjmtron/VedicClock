package com.vedic.clock.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.vedic.clock.ui.theme.AccentCyan
import com.vedic.clock.ui.theme.BackgroundNavy
import com.vedic.clock.ui.theme.SurfaceNavy
import com.vedic.clock.ui.theme.TextMuted
import com.vedic.clock.viewmodel.VedicClockViewModel

private sealed class Destination(val route: String, val label: String) {
    data object Time : Destination("time", "TIME")
    data object Calendar : Destination("calendar", "CALENDAR")
    data object Converter : Destination("converter", "CONVERTER")
}

private val destinations = listOf(Destination.Time, Destination.Calendar, Destination.Converter)

@Composable
fun VedicClockNavHost(viewModel: VedicClockViewModel = viewModel()) {
    val navController: NavHostController = rememberNavController()

    val vedicTimeState by viewModel.vedicTimeState.collectAsState()
    val panchangState by viewModel.panchangState.collectAsState()
    val selectedLoka by viewModel.selectedLoka.collectAsState()
    val event by viewModel.events.collectAsState()

    Scaffold(
        containerColor = BackgroundNavy,
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route

            NavigationBar(containerColor = SurfaceNavy) {
                destinations.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(imageVector = iconFor(destination), contentDescription = destination.label) },
                        label = { Text(destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = BackgroundNavy,
                            selectedTextColor = AccentCyan,
                            indicatorColor = AccentCyan,
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Time.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Destination.Time.route) {
                TimeScreen(
                    vedicTimeState = vedicTimeState,
                    selectedLoka = selectedLoka,
                    event = event,
                    onLokaSelected = viewModel::selectLoka,
                    onEventConsumed = viewModel::consumeEvent
                )
            }
            composable(Destination.Calendar.route) {
                CalendarScreen(panchang = panchangState)
            }
            composable(Destination.Converter.route) {
                ConverterScreen()
            }
        }
    }
}

private fun iconFor(destination: Destination) = when (destination) {
    Destination.Time -> Icons.Default.Schedule
    Destination.Calendar -> Icons.Default.CalendarMonth
    Destination.Converter -> Icons.Default.History
}
