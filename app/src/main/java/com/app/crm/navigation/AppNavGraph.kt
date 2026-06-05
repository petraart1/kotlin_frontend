package com.app.crm.navigation

import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.crm.presentation.auth.AuthViewModel
import com.app.crm.presentation.auth.LoginScreen
import com.app.crm.presentation.auth.RegisterScreen
import com.app.crm.presentation.clients.ClientDetailScreen
import com.app.crm.presentation.clients.ClientsScreen
import com.app.crm.presentation.clients.CreateClientScreen
import com.app.crm.presentation.profile.ProfileScreen
import com.app.crm.presentation.schedule.CreateAppointmentScreen
import com.app.crm.presentation.schedule.ScheduleScreen
import com.app.crm.ui.theme.LiquidGlassPanel
import com.app.crm.ui.theme.Primary
import com.app.crm.ui.theme.PrimaryVariant
import com.app.crm.ui.theme.SelectionCyan
import com.app.crm.ui.theme.rememberScreenBackdrop

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Clients : Screen("clients")
    object ClientDetail : Screen("client/{clientId}") {
        fun createRoute(clientId: String) = "client/$clientId"
    }
    object CreateClient : Screen("create_client")
    object Schedule : Screen("schedule")
    object Profile : Screen("profile")
    object CreateAppointment : Screen("create_appointment?clientId={clientId}") {
        fun createRoute(clientId: String? = null) =
            if (clientId != null) "create_appointment?clientId=$clientId"
            else "create_appointment"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val icon: ImageVector,
    val label: String
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Clients, Icons.Default.People, "Клиенты"),
    BottomNavItem(Screen.Schedule, Icons.Default.CalendarMonth, "Расписание"),
    BottomNavItem(Screen.Profile, Icons.Default.Person, "Профиль"),
)

val bottomNavRoutes = bottomNavItems.map { it.screen.route }.toSet()

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    var startDestination by remember { mutableStateOf(Screen.Login.route) }

    LaunchedEffect(Unit) {
        if (authViewModel.isLoggedIn()) {
            startDestination = Screen.Clients.route
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in bottomNavRoutes

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFEDE9FF),
                        0.45f to Color(0xFFE8F0FF),
                        1.0f to Color(0xFFFFFFFF)
                    ),
                    start = Offset.Zero,
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            )
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.fillMaxSize(),
            enterTransition = {
                val target = targetState.destination.route
                val initial = initialState.destination.route
                val targetIdx = bottomNavItems.indexOfFirst { it.screen.route == target }
                val initialIdx = bottomNavItems.indexOfFirst { it.screen.route == initial }

                if (targetIdx >= 0 && initialIdx >= 0) {
                    val dir = if (targetIdx > initialIdx)
                        AnimatedContentTransitionScope.SlideDirection.Start
                    else
                        AnimatedContentTransitionScope.SlideDirection.End
                    slideIntoContainer(dir, tween(300))
                } else {
                    fadeIn(tween(300)) + slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start, tween(350)
                    )
                }
            },
            exitTransition = {
                val target = targetState.destination.route
                val initial = initialState.destination.route
                val targetIdx = bottomNavItems.indexOfFirst { it.screen.route == target }
                val initialIdx = bottomNavItems.indexOfFirst { it.screen.route == initial }

                if (targetIdx >= 0 && initialIdx >= 0) {
                    val dir = if (targetIdx > initialIdx)
                        AnimatedContentTransitionScope.SlideDirection.Start
                    else
                        AnimatedContentTransitionScope.SlideDirection.End
                    slideOutOfContainer(dir, tween(300))
                } else {
                    fadeOut(tween(200))
                }
            },
            popEnterTransition = {
                val target = targetState.destination.route
                val initial = initialState.destination.route
                val targetIdx = bottomNavItems.indexOfFirst { it.screen.route == target }
                val initialIdx = bottomNavItems.indexOfFirst { it.screen.route == initial }

                if (targetIdx >= 0 && initialIdx >= 0) {
                    val dir = if (targetIdx < initialIdx)
                        AnimatedContentTransitionScope.SlideDirection.End
                    else
                        AnimatedContentTransitionScope.SlideDirection.Start
                    slideIntoContainer(dir, tween(300))
                } else {
                    fadeIn(tween(300)) + slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.End, tween(350)
                    )
                }
            },
            popExitTransition = {
                val target = targetState.destination.route
                val initial = initialState.destination.route
                val targetIdx = bottomNavItems.indexOfFirst { it.screen.route == target }
                val initialIdx = bottomNavItems.indexOfFirst { it.screen.route == initial }

                if (targetIdx >= 0 && initialIdx >= 0) {
                    val dir = if (targetIdx < initialIdx)
                        AnimatedContentTransitionScope.SlideDirection.End
                    else
                        AnimatedContentTransitionScope.SlideDirection.Start
                    slideOutOfContainer(dir, tween(300))
                } else {
                    fadeOut(tween(250)) + slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start, tween(350)
                    )
                }
            }
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onLoginSuccess = {
                        navController.navigate(Screen.Clients.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onNavigateToLogin = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(Screen.Clients.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Clients.route) {
                ClientsScreen(
                    onClientClick = { navController.navigate(Screen.ClientDetail.createRoute(it)) },
                    onCreateClient = { navController.navigate(Screen.CreateClient.route) },
                    onProfileClick = { navController.navigate(Screen.Profile.route) },
                    onScheduleClick = { navController.navigate(Screen.Schedule.route) }
                )
            }
            composable(Screen.ClientDetail.route) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
                ClientDetailScreen(
                    clientId = clientId,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate("edit_client/$it") },
                    onCreateAppointment = { navController.navigate(Screen.CreateAppointment.createRoute(it)) }
                )
            }
            composable(Screen.CreateClient.route) {
                CreateClientScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() }
                )
            }
            composable("edit_client/{clientId}") { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId") ?: return@composable
                CreateClientScreen(
                    clientId = clientId,
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() }
                )
            }
            composable(Screen.Schedule.route) {
                ScheduleScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Profile.route) {
                ProfileScreen(
                    onBack = { navController.popBackStack() },
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
            composable(
                route = Screen.CreateAppointment.route,
                arguments = listOf(
                    androidx.navigation.navArgument("clientId") {
                        type = androidx.navigation.NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val clientId = backStackEntry.arguments?.getString("clientId")
                CreateAppointmentScreen(
                    onBack = { navController.popBackStack() },
                    onSuccess = { navController.popBackStack() },
                    clientId = clientId
                )
            }
        }

        if (showBottomBar) {
            GlassBottomNav(
                currentRoute = currentRoute,
                onNavigate = { screen ->
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            )
        }
    }
}

@Composable
fun GlassBottomNav(
    currentRoute: String?,
    onNavigate: (Screen) -> Unit,
    modifier: Modifier = Modifier
) {
    val backdrop = rememberScreenBackdrop()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp, top = 8.dp)
    ) {
        LiquidGlassPanel(
            backdrop = backdrop,
            shape = RoundedCornerShape(36.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                bottomNavItems.forEach { item ->
                    val selected = currentRoute == item.screen.route

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onNavigate(item.screen) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            com.app.crm.ui.theme.LiquidGlassCard(
                                backdrop = backdrop,
                                shape = RoundedCornerShape(24.dp),
                                tintColor = SelectionCyan,
                                tintAlpha = 0.35f,
                                modifier = Modifier.fillMaxSize()
                            ) {}
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (selected) PrimaryVariant else Color(0xFF666666),
                                modifier = Modifier.size(20.dp)
                            )

                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally()
                            ) {
                                Row {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.label,
                                        color = PrimaryVariant,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
