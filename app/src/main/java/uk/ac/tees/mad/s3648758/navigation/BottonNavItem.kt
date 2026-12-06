package uk.ac.tees.mad.s3648758.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tv
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottonNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home: BottonNavItem("landing", "Home", Icons.Default.Home)
    data object Movies: BottonNavItem("movies", "Movies", Icons.Default.Movie)
    data object Tv: BottonNavItem("series", "TV", Icons.Default.Tv)
    data object Profile: BottonNavItem("profile", "Profile", Icons.Default.Person)

    companion object {
        val items = listOf(Home, Movies, Tv, Profile)
    }
}