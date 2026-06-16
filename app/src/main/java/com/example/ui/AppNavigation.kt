package com.example.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.example.ui.theme.LimeGreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Courses : Screen("courses", "Courses", Icons.Filled.MenuBook)
    object Questions : Screen("questions", "Q&A", Icons.Filled.QuestionAnswer)
    object Mentor : Screen("mentor", "Mentor", Icons.Filled.Person)
    object Profile : Screen("profile", "Reflect", Icons.Filled.Face)
}

@Composable
fun AppNavigation(viewModel: AppViewModel) {
    val currentUserEmail by viewModel.currentUserEmail.collectAsState()

    if (currentUserEmail == null) {
        GoogleSignInScreen(viewModel)
    } else {
        val isLoading by viewModel.isLoading.collectAsState()
        if (isLoading) {
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = LimeGreen)
                    Spacer(modifier = Modifier.padding(16.dp))
                    Text("Syncing Data...", color = LimeGreen, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                }
            }
            return
        }

        val navController = rememberNavController()
        val isMentorMode by viewModel.isMentorMode.collectAsState()
        
        val items = listOf(
            Screen.Home,
            Screen.Courses,
            Screen.Questions,
            Screen.Mentor,
            Screen.Profile
        )

        Scaffold(
            bottomBar = {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route
                if (currentRoute != "add_task") {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        items.forEach { screen ->
                            NavigationBarItem(
                                icon = { Icon(screen.icon, contentDescription = screen.title) },
                                label = { Text(screen.title) },
                                selected = currentRoute == screen.route,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.background,
                                    selectedTextColor = LimeGreen,
                                    indicatorColor = LimeGreen,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) { HomeScreen(viewModel, navController, isMentorMode) }
                composable("add_task") { AddTaskScreen(viewModel, navController, isMentorMode) }
                composable(Screen.Courses.route) { CoursesScreen(viewModel, isMentorMode) }
                composable(Screen.Questions.route) { QuestionsScreen(viewModel, isMentorMode) }
                composable(Screen.Mentor.route) { MentorScreen(viewModel, isMentorMode) }
                composable(Screen.Profile.route) { ProfileScreen(viewModel, isMentorMode) }
            }
        }
    }
}
