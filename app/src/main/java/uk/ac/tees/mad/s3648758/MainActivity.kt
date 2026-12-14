package uk.ac.tees.mad.s3648758

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import uk.ac.tees.mad.s3648758.screens.LandingScreen
import uk.ac.tees.mad.s3648758.screens.LoginScreen
import uk.ac.tees.mad.s3648758.screens.TitleDetailsScreen
import uk.ac.tees.mad.s3648758.ui.theme.CineQueueTheme
import uk.ac.tees.mad.s3648758.view_models.MovieViewModel
import uk.ac.tees.mad.s3648758.view_models.TitleDetailsViewModel
import uk.ac.tees.mad.s3648758.view_models.UserViewModel
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import uk.ac.tees.mad.s3648758.navigation.BottonNavItem
import uk.ac.tees.mad.s3648758.screens.MoviesScreen
import uk.ac.tees.mad.s3648758.screens.ProfileScreen
//import uk.ac.tees.mad.s3648758.screens.
import uk.ac.tees.mad.s3648758.screens.SeriesScreen
import uk.ac.tees.mad.s3648758.view_models.WatchlistViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CineQueueTheme {
//                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
//                    App(
//                        modifier = Modifier.padding(innerPadding)
//                    )
//                }
                App()
            }
        }
    }
}

@Composable
fun App(modifier: Modifier = Modifier) {

    Column(modifier = modifier) {
        val navController = rememberNavController()
        val userViewModel: UserViewModel = viewModel()
        val movieViewModel: MovieViewModel = viewModel()
        val detailsViewModel: TitleDetailsViewModel = viewModel()
        val watchlistViewModel: WatchlistViewModel = viewModel()

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        val currentRoute = currentDestination?.route

        val showBottomBar = BottonNavItem.items.any() { it.route == currentRoute }

        LaunchedEffect(userViewModel.isLoggedIn) {
            watchlistViewModel.syncCurrentUser()
        }

//        NavHost(
//            navController = navController,
//
//            startDestination = if (userViewModel.isLoggedIn) "landing" else "login"
//        ) {
//
//            composable(route = "login") {
//                LoginScreen(navController, userViewModel)
//            }
//
//            composable(route = "landing") {
//                LandingScreen(navController, userViewModel, movieViewModel)
//            }
//
//            composable(
//                route = "details/{titleId}/{mediaType}",
//                arguments = listOf(
//                    navArgument("titleId") { type = NavType.IntType },
//                    navArgument("mediaType") { type = NavType.StringType }
//                )
//            ) { backStackEntry ->
//                val titleId = backStackEntry.arguments?.getInt("titleId") ?: 0
//                val mediaType = backStackEntry.arguments?.getString("mediaType")
//
//                TitleDetailsScreen(
//                    navHostController = navController,
//                    detailsViewModel = detailsViewModel,
//                    titleId = titleId,
//                    mediaType = mediaType
//                )
//            }
//        }

        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        BottonNavItem.items.forEach { item ->
                            val selected = currentDestination?.hierarchy?.any {
                                it.route == item.route
                            } == true

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }

                                        launchSingleTop = true

                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = item.icon,
                                        contentDescription = item.label
                                    )
                                },
                                label = {
                                    Text(text = item.label)
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = if (userViewModel.isLoggedIn) "landing" else "login",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(route = "login") {
                    LoginScreen(navController, userViewModel)
                }

                composable(route = "landing") {
                    LandingScreen(navController, userViewModel, movieViewModel)
                }

                composable(route = "movies") {
                    MoviesScreen(navController, movieViewModel)
                }

                composable("series") {
                    SeriesScreen(navController, movieViewModel)
                }

                composable(route = "profile") {
                    ProfileScreen(navController, userViewModel, watchlistViewModel)
                }

                composable(
                    route = "details/{titleId}/{mediaType}",
                    arguments = listOf(
                        navArgument("titleId") { type = NavType.IntType },
                        navArgument("mediaType") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    val titleId = backStackEntry.arguments?.getInt("titleId") ?: 0
                    val mediaType = backStackEntry.arguments?.getString("mediaType")

                    TitleDetailsScreen(
                        navHostController = navController,
                        detailsViewModel = detailsViewModel,
                        watchlistViewModel = watchlistViewModel,
                        titleId = titleId,
                        mediaType = mediaType
                    )
                }
            }
        }
    }
}
