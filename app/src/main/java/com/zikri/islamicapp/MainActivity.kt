package com.zikri.islamicapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.zikri.islamicapp.data.ContentState
import com.zikri.islamicapp.ui.LocalLang
import com.zikri.islamicapp.ui.NavLabels
import com.zikri.islamicapp.ui.bi
import com.zikri.islamicapp.ui.components.ErrorScreen
import com.zikri.islamicapp.ui.components.LoadingScreen
import com.zikri.islamicapp.ui.screens.AchievementsScreen
import com.zikri.islamicapp.ui.screens.AdhkarDetailScreen
import com.zikri.islamicapp.ui.screens.AdminScreen
import com.zikri.islamicapp.ui.screens.AuthScreen
import com.zikri.islamicapp.ui.screens.BookReaderScreen
import com.zikri.islamicapp.ui.screens.FavoritesScreen
import com.zikri.islamicapp.ui.screens.HeartScreen
import com.zikri.islamicapp.ui.screens.LibraryScreen
import com.zikri.islamicapp.ui.screens.NotificationsScreen
import com.zikri.islamicapp.ui.screens.SearchScreen
import com.zikri.islamicapp.ui.screens.StatsScreen
import com.zikri.islamicapp.ui.screens.FeelingDetailScreen
import com.zikri.islamicapp.ui.screens.FeelingsScreen
import com.zikri.islamicapp.ui.screens.NameDetailScreen
import com.zikri.islamicapp.ui.screens.NamesScreen
import com.zikri.islamicapp.ui.screens.PrayerScreen
import com.zikri.islamicapp.ui.screens.QiblaScreen
import com.zikri.islamicapp.ui.screens.AdhkarScreen
import com.zikri.islamicapp.ui.screens.CommunityScreen
import com.zikri.islamicapp.ui.screens.HadithDetailScreen
import com.zikri.islamicapp.ui.screens.HadithScreen
import com.zikri.islamicapp.ui.screens.HomeScreen
import com.zikri.islamicapp.ui.screens.IstighfarScreen
import com.zikri.islamicapp.ui.screens.KhatmaScreen
import com.zikri.islamicapp.ui.screens.MoreScreen
import com.zikri.islamicapp.ui.screens.QuranScreen
import com.zikri.islamicapp.ui.screens.SettingsScreen
import com.zikri.islamicapp.ui.screens.SurahScreen
import com.zikri.islamicapp.ui.screens.TasbihScreen
import com.zikri.islamicapp.ui.theme.ZikriTheme
import com.zikri.islamicapp.viewmodel.AppViewModel
import com.zikri.islamicapp.viewmodel.UiEvent

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ZikriRoot()
        }
    }
}

@Composable
fun ZikriRoot(vm: AppViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val contentState by vm.content.collectAsStateWithLifecycle()
    val lang = state.settings.lang

    ZikriTheme(state.settings.theme) {
        CompositionLocalProvider(
            LocalLang provides lang,
            LocalLayoutDirection provides if (lang == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
        ) {
            val navController = rememberNavController()
            val snackbar = remember { SnackbarHostState() }
            var dialog by remember { mutableStateOf<Pair<String, String>?>(null) }

            LaunchedEffect(Unit) {
                vm.events.collect { e ->
                    when (e) {
                        is UiEvent.Message -> {
                            snackbar.currentSnackbarData?.dismiss()
                            snackbar.showSnackbar(e.text)
                        }
                        is UiEvent.KhatmaJuzDone -> dialog =
                            bi(lang, "أتممت الجزء ${e.juz} من الختمة", "Juz ${e.juz} of the khatma completed") to
                                bi(lang, "بارك الله في تلاوتك. واصل إلى الجزء التالي.", "May Allah bless your recitation. Continue to the next juz.")
                        is UiEvent.KhatmaComplete -> dialog =
                            bi(lang, "تمت الختمة بحمد الله 🎉", "Khatma completed, praise be to Allah 🎉") to
                                bi(lang, "أتممت «${e.name}» في ${e.days} يومًا. تقبل الله منك.", "You completed “${e.name}” in ${e.days} days. May Allah accept it from you.")
                    }
                }
            }

            when (val cs = contentState) {
                is ContentState.Loading -> LoadingScreen(lang)
                is ContentState.Error -> ErrorScreen(lang, cs.message) { vm.reloadContent() }
                is ContentState.Ready -> {
                    val content = cs.content
                    val backStack by navController.currentBackStackEntryAsState()
                    val route = backStack?.destination?.route ?: "home"
                    val showBottom = route in listOf("home", "quran", "adhkar", "community", "more")

                    Scaffold(
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbar) },
                        bottomBar = {
                            if (showBottom) {
                                ZikriBottomBar(route = route, lang = lang) { target ->
                                    navController.navigate(target) {
                                        popUpTo("home") { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        }
                    ) { padding ->
                        NavHost(
                            navController = navController,
                            startDestination = "home",
                            modifier = Modifier.padding(padding)
                        ) {
                            composable("home") {
                                HomeScreen(vm, content, state, lang) { navController.navigate(it) }
                            }
                            composable("more") {
                                MoreScreen(vm, state, lang) { navController.navigate(it) }
                            }
                            composable("settings") {
                                SettingsScreen(vm, state, lang) { navController.popBackStack() }
                            }
                            composable("quran") {
                                QuranScreen(vm, content, state, lang) { navController.navigate(it) }
                            }
                            composable(
                                route = "surah/{surah}?ayah={ayah}&juz={juz}",
                                arguments = listOf(
                                    navArgument("surah") { type = NavType.IntType },
                                    navArgument("ayah") { type = NavType.IntType; defaultValue = 0 },
                                    navArgument("juz") { type = NavType.IntType; defaultValue = -1 }
                                )
                            ) { entry ->
                                val s = entry.arguments?.getInt("surah") ?: 1
                                val a = entry.arguments?.getInt("ayah") ?: 0
                                val j = entry.arguments?.getInt("juz") ?: -1
                                SurahScreen(
                                    vm = vm, content = content, state = state,
                                    surahNo = s, ayahNo = a, juzNo = j, lang = lang,
                                    onBack = { navController.popBackStack() },
                                    onOpen = { route ->
                                        navController.navigate(route) {
                                            popUpTo(entry.destination.id) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("adhkar") {
                                AdhkarScreen(vm, content, state, lang) { navController.navigate("adhkar/$it") }
                            }
                            composable("adhkar/{id}") { entry ->
                                AdhkarDetailScreen(vm, content, state, entry.arguments?.getString("id") ?: "", lang) { navController.popBackStack() }
                            }
                            composable("hadith") {
                                HadithScreen(vm, content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate("hadith/$it") })
                            }
                            composable("hadith/{id}") { entry ->
                                HadithDetailScreen(vm, content, state, entry.arguments?.getString("id") ?: "", lang) { navController.popBackStack() }
                            }
                            composable("tasbih") { TasbihScreen(vm, state, lang) { navController.popBackStack() } }
                            composable("istighfar") { IstighfarScreen(vm, state, lang) { navController.popBackStack() } }
                            composable("khatma") {
                                KhatmaScreen(vm, content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate(it) })
                            }
                            composable("feelings") {
                                FeelingsScreen(content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate("feeling/$it") })
                            }
                            composable("feeling/{id}") { entry ->
                                FeelingDetailScreen(vm, content, state, entry.arguments?.getString("id") ?: "", lang) { navController.popBackStack() }
                            }
                            composable("names") {
                                NamesScreen(vm, content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate("name/$it") })
                            }
                            composable("name/{n}") { entry ->
                                NameDetailScreen(vm, content, state, entry.arguments?.getString("n")?.toIntOrNull() ?: 1, lang) { navController.popBackStack() }
                            }
                            composable("prayer") {
                                PrayerScreen(vm, state, lang, onBack = { navController.popBackStack() }, onOpenQibla = { navController.navigate("qibla") })
                            }
                            composable("qibla") {
                                QiblaScreen(vm, state, lang) { navController.popBackStack() }
                            }
                            composable("community") {
                                CommunityScreen(vm, content, state, lang) { navController.navigate(it) }
                            }
                            composable("library") {
                                LibraryScreen(vm, content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate("book/$it") })
                            }
                            composable("book/{id}") { entry ->
                                BookReaderScreen(vm, content, state, entry.arguments?.getString("id") ?: "", lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate(it) })
                            }
                            composable("stats") { StatsScreen(vm, state, lang) { navController.popBackStack() } }
                            composable("achievements") { AchievementsScreen(vm, state, lang) { navController.popBackStack() } }
                            composable("favorites") {
                                FavoritesScreen(vm, content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate(it) })
                            }
                            composable("search") {
                                SearchScreen(vm, content, state, lang, onBack = { navController.popBackStack() }, onOpen = { navController.navigate(it) })
                            }
                            composable("heart") {
                                HeartScreen(vm, state, lang, onBack = { navController.popBackStack() }, onNavigate = { navController.navigate(it) })
                            }
                            composable("notifications") { NotificationsScreen(vm, state, lang) { navController.popBackStack() } }
                            composable("auth") { AuthScreen(vm, state, lang) { navController.popBackStack() } }
                            composable("admin") { AdminScreen(vm, content, state, lang) { navController.popBackStack() } }
                        }
                    }

                    val d = dialog
                    if (d != null) {
                        AlertDialog(
                            onDismissRequest = { dialog = null },
                            title = { Text(d.first) },
                            text = { Text(d.second) },
                            confirmButton = {
                                TextButton(onClick = { dialog = null }) { Text(bi(lang, "تم", "Done")) }
                            }
                        )
                    }
                }
            }
        }
    }
}

data class BottomItem(val route: String, val label: String, val icon: ImageVector)

@Composable
private fun ZikriBottomBar(route: String, lang: String, onSelect: (String) -> Unit) {
    val items = listOf(
        BottomItem("home", NavLabels.home(lang), Icons.Rounded.Home),
        BottomItem("quran", NavLabels.quran(lang), Icons.Rounded.MenuBook),
        BottomItem("adhkar", NavLabels.adhkar(lang), Icons.Rounded.Spa),
        BottomItem("community", NavLabels.community(lang), Icons.Rounded.Groups),
        BottomItem("more", NavLabels.more(lang), Icons.Rounded.GridView)
    )
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        items.forEach { item ->
            val selected = route == item.route
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onSelect(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
