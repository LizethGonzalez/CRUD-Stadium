package edu.itvo.roompersistence.presentation.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Stadium
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import edu.itvo.roompersistence.presentation.player.screen.AddPlayerScreen
import edu.itvo.roompersistence.presentation.player.screen.PlayerListScreen
import edu.itvo.roompersistence.presentation.stadium.screen.AddStadiumScreen
import edu.itvo.roompersistence.presentation.stadium.screen.StadiumListScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavGraph() {

    val navController = rememberNavController()
    val currentBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStack?.destination?.route

    val topLevelRoutes = listOf(
        PlayerRoutes.PlayerList.route,
        StadiumRoutes.StadiumList.route
    )

    Scaffold(

        /*
        =========================================
        BOTTOM NAVIGATION BAR
        Solo visible en las pantallas de lista
        =========================================
         */

        bottomBar = {
            if (currentRoute in topLevelRoutes) {
                NavigationBar {

                    NavigationBarItem(
                        selected = currentRoute == PlayerRoutes.PlayerList.route,
                        onClick = {
                            navController.navigate(PlayerRoutes.PlayerList.route) {
                                popUpTo(PlayerRoutes.PlayerList.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Jugadores"
                            )
                        },
                        label = { Text("Jugadores") }
                    )

                    NavigationBarItem(
                        selected = currentRoute == StadiumRoutes.StadiumList.route,
                        onClick = {
                            navController.navigate(StadiumRoutes.StadiumList.route) {
                                popUpTo(PlayerRoutes.PlayerList.route) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Stadium,
                                contentDescription = "Estadios"
                            )
                        },
                        label = { Text("Estadios") }
                    )
                }
            }
        },

        /*
        =========================================
        FAB CENTRALIZADO
        Un solo botón + para ambas secciones
        =========================================
         */

        floatingActionButton = {
            if (currentRoute in topLevelRoutes) {
                FloatingActionButton(
                    onClick = {
                        when (currentRoute) {
                            PlayerRoutes.PlayerList.route ->
                                navController.navigate(PlayerRoutes.AddPlayer.route)
                            StadiumRoutes.StadiumList.route ->
                                navController.navigate(StadiumRoutes.AddStadium.route)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Agregar"
                    )
                }
            }
        }

    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = PlayerRoutes.PlayerList.route,
            modifier = Modifier.padding(innerPadding)  // ✅ fix del warning
        ) {

            // ── PLAYERS ──────────────────────────────────────────

            composable(PlayerRoutes.PlayerList.route) {
                PlayerListScreen(
                    onNavigateToEditPlayer = { playerId ->
                        navController.navigate(PlayerRoutes.EditPlayer.createRoute(playerId))
                    }

                )
            }

            composable(PlayerRoutes.AddPlayer.route) {
                AddPlayerScreen(
                    playerId = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = PlayerRoutes.EditPlayer.route,
                arguments = listOf(
                    navArgument("playerId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                AddPlayerScreen(
                    playerId = backStackEntry.arguments?.getLong("playerId"),
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // ── STADIUMS ─────────────────────────────────────────

            composable(StadiumRoutes.StadiumList.route) {
                StadiumListScreen(
                    onNavigateToEditStadium = { stadiumId ->
                        navController.navigate(StadiumRoutes.EditStadium.createRoute(stadiumId))
                    }
                )
            }
            composable(StadiumRoutes.AddStadium.route) {
                AddStadiumScreen(
                    stadiumId = null,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = StadiumRoutes.EditStadium.route,
                arguments = listOf(
                    navArgument("stadiumId") { type = NavType.LongType }
                )
            ) { backStackEntry ->
                AddStadiumScreen(
                    stadiumId = backStackEntry.arguments?.getLong("stadiumId"),
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}