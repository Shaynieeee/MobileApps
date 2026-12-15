package com.example.nutritrack.ui

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nutritrack.R
import com.example.nutritrack.ui.history.HistoryScreen
import com.example.nutritrack.ui.home.HomeScreen
import com.example.nutritrack.ui.navigation.HistoryRoute
import com.example.nutritrack.ui.navigation.HomeRoute
import com.example.nutritrack.ui.navigation.SearchRoute
import com.example.nutritrack.ui.search.SearchScreen

@Composable
fun NutriTrackApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val showBottomBar = currentDestination?.isTopLevelDestination() == true

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                NutriTrackBottomBar(
                    navController = navController,
                    currentDestination = currentDestination,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<HomeRoute> {
                HomeScreen(
                    onAddFood = { navController.navigate(SearchRoute) },
                )
            }
            composable<HistoryRoute> {
                HistoryScreen()
            }
            composable<SearchRoute> {
                SearchScreen(
                    onBack = { navController.popBackStack() },
                    onFoodLogged = { navController.popBackStack() },
                )
            }
        }
    }
}

private fun NavDestination.isTopLevelDestination(): Boolean =
    hierarchy.any { it.hasRoute<HomeRoute>() || it.hasRoute<HistoryRoute>() }

@Composable
private fun NutriTrackBottomBar(
    navController: NavHostController,
    currentDestination: NavDestination?,
) {
    val onHome = currentDestination?.hierarchy?.any { it.hasRoute<HomeRoute>() } == true
    val onHistory = currentDestination?.hierarchy?.any { it.hasRoute<HistoryRoute>() } == true

    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.primary,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        shadowElevation = 12.dp,
    ) {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
            tonalElevation = 0.dp,
        ) {
            NavigationBarItem(
                selected = onHome,
                onClick = {
                    navController.navigate(HomeRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_today)) },
                colors = itemColors,
            )
            NavigationBarItem(
                selected = onHistory,
                onClick = {
                    navController.navigate(HistoryRoute) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                label = { Text(stringResource(R.string.nav_history)) },
                colors = itemColors,
            )
        }
    }
}
