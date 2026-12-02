package com.deapm.pasoavoz.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deapm.pasoavoz.PasoAVozViewModel
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.collectAsState
import androidx.navigation.NavBackStackEntry

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val baseTabs = listOf(
    Tab("home", "Teclado", Icons.Filled.Keyboard),
    Tab("emergency", "Emergencia", Icons.Filled.Warning),
    Tab("categories", "Categorías", Icons.Filled.Category),
    Tab("practice", "Práctica", Icons.Filled.Flag),
    Tab("settings", "Ajustes", Icons.Filled.Settings)
)

private val therapistTab = Tab("therapist", "Terapeuta", Icons.Filled.RecordVoiceOver)

private fun goTo(nav: NavHostController, route: String) {
    nav.navigate(route) { launchSingleTop = true; popUpTo("home") }
}

@Composable
fun PasoAVozApp(vm: PasoAVozViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val start = remember {
        val acc = vm.account.value
        if (!acc.loggedIn) "welcome" else if (acc.role == "terapeuta") "therapist" else "home"
    }
    val route = entry?.destination?.route ?: start
    val landscape = isLandscape()
    val animMode by vm.animMode.collectAsState()
    val account by vm.account.collectAsState()
    val isTherapist = account.loggedIn && account.role == "terapeuta"
    val tabs = if (isTherapist) baseTabs.map { if (it.route == "practice") therapistTab else it } else baseTabs
    val ms = when (animMode) { 0 -> 900; 1 -> 400; else -> 350 }
    val enter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
        if (animMode == 2) slideInHorizontally(tween(ms)) { it / 4 } + fadeIn(tween(ms))
        else fadeIn(tween(ms))
    }
    val exit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
        if (animMode == 2) slideOutHorizontally(tween(ms)) { -it / 4 } + fadeOut(tween(ms))
        else fadeOut(tween(ms))
    }
    val showNav = route != "welcome" && !route.startsWith("account")

    fun goByRole() {
        val acc = vm.account.value
        val dest = if (acc.loggedIn && acc.role == "terapeuta") "therapist" else "home"
        nav.navigate(dest) { popUpTo("welcome") { inclusive = true } }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            // Vertical: barra abajo. Horizontal: barra lateral (más espacio para las tarjetas)
            if (showNav && !landscape) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = route == tab.route,
                            onClick = { goTo(nav, tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.padding(padding)) {
            if (showNav && landscape) {
                NavigationRail(windowInsets = WindowInsets(0.dp)) {
                    tabs.forEach { tab ->
                        NavigationRailItem(
                            selected = route == tab.route,
                            onClick = { goTo(nav, tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label, maxLines = 1) },
                            alwaysShowLabel = false
                        )
                    }
                }
            }
            NavHost(
                nav, startDestination = start, modifier = Modifier.weight(1f),
                enterTransition = enter, exitTransition = exit,
                popEnterTransition = enter, popExitTransition = exit
            ) {
                composable("welcome") {
                    WelcomeScreen(
                        onPatient = { vm.chosenRole = "paciente"; nav.navigate("account") },
                        onTherapist = { vm.chosenRole = "terapeuta"; nav.navigate("account?required=true") }
                    )
                }
                composable(
                    "account?required={required}",
                    arguments = listOf(navArgument("required") { type = NavType.BoolType; defaultValue = false })
                ) { backStack ->
                    AccountScreen(
                        vm,
                        requireLogin = backStack.arguments?.getBoolean("required") ?: false,
                        onBack = { nav.popBackStack() },
                        onDone = {
                            if (nav.previousBackStackEntry?.destination?.route == "welcome") goByRole()
                            else nav.popBackStack()
                        }
                    )
                }
                composable("home") { HomeScreen(vm, onMore = { nav.navigate("categories") }) }
                composable("emergency") { EmergencyScreen(vm) }
                composable("categories") { CategoriesScreen(vm) }
                composable("practice") { PracticeScreen(vm) }
                composable("settings") {
                    SettingsScreen(vm, onEdit = { nav.navigate("edit") }, onAccount = { nav.navigate("account") })
                }
                composable("therapist") {
                    // El panel del terapeuta exige una sesión de terapeuta iniciada
                    if (isTherapist) TherapistScreen(vm, onEdit = { nav.navigate("edit") })
                    else LaunchedEffect(Unit) { goTo(nav, "home") }
                }
                composable("edit") { EditCardsScreen(vm, onBack = { nav.popBackStack() }) }
            }
        }
    }
}
