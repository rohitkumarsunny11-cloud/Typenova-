package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SpaceBar
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.model.NavDestination
import com.example.model.ThemeMode
import com.example.python.ui.PythonAcademyScreen
import com.example.python.viewmodel.PythonAcademyUiState
import com.example.ui.screens.ArcadeScreen
import com.example.ui.screens.CertificatesScreen
import com.example.ui.screens.CodeTypingScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SpeedTestScreen
import com.example.ui.screens.WordTestScreen
import com.example.ui.theme.LocalTypeNovaColors
import com.example.ui.theme.TypeNovaLogo
import com.example.ui.theme.TypeNovaTheme
import com.example.viewmodel.TypeNovaViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TypeNovaRoot()
        }
    }
}

private fun iconForDestination(dest: NavDestination): ImageVector = when (dest) {
    NavDestination.HOME -> Icons.Rounded.Home
    NavDestination.GAME -> Icons.Rounded.RocketLaunch
    NavDestination.WORD_TEST -> Icons.Rounded.SpaceBar
    NavDestination.SPEED_TEST -> Icons.Rounded.Speed
    NavDestination.CODE_TYPING -> Icons.Rounded.Code
    NavDestination.PYTHON_ACADEMY -> Icons.Rounded.Terminal
    NavDestination.LEARN -> Icons.Rounded.School
    NavDestination.CERTIFICATES -> Icons.Rounded.Verified
    NavDestination.LEADERBOARD -> Icons.Rounded.EmojiEvents
    NavDestination.PROFILE -> Icons.Rounded.Person
    NavDestination.SETTINGS -> Icons.Rounded.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TypeNovaRoot(
    viewModel: TypeNovaViewModel = viewModel()
) {
    val dashboard by viewModel.dashboardState.collectAsStateWithLifecycle()
    val speedState by viewModel.speedTest.collectAsStateWithLifecycle()
    val wordState by viewModel.wordTest.collectAsStateWithLifecycle()
    val codeState by viewModel.codeTyping.collectAsStateWithLifecycle()
    val learnState by viewModel.learnState.collectAsStateWithLifecycle()
    val pythonState by viewModel.pythonAcademy.uiState.collectAsStateWithLifecycle()
    val arcadeState by viewModel.arcadeState.collectAsStateWithLifecycle()
    val lastPressedKey by viewModel.lastPressedKey.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()

    val isDark = when (dashboard.settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    TypeNovaTheme(darkTheme = isDark) {
        val nova = LocalTypeNovaColors.current
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: NavDestination.HOME.route
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(statusBanner) {
            statusBanner?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                viewModel.clearBanner()
            }
        }

        fun navigateTo(dest: NavDestination) {
            navController.navigate(dest.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val bottomBarDestinations = listOf(
            NavDestination.HOME,
            NavDestination.SPEED_TEST,
            NavDestination.WORD_TEST,
            NavDestination.GAME,
            NavDestination.LEARN
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpandedLayout = maxWidth >= 840.dp

            if (isExpandedLayout) {
                // Desktop / Tablet persistent sidebar + content
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    Surface(
                        modifier = Modifier
                            .width(248.dp)
                            .fillMaxHeight(),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .verticalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            TypeNovaLogo(compact = true, modifier = Modifier.padding(8.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            NavDestination.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationDrawerItem(
                                    icon = { Icon(iconForDestination(dest), contentDescription = dest.label) },
                                    label = { Text(dest.label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) },
                                    selected = selected,
                                    onClick = { navigateTo(dest) },
                                    colors = NavigationDrawerItemDefaults.colors(
                                        selectedContainerColor = nova.neonCyan.copy(alpha = 0.16f),
                                        selectedIconColor = nova.neonCyan,
                                        selectedTextColor = nova.neonCyan
                                    ),
                                    modifier = Modifier.testTag("nav_sidebar_${dest.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0)
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .statusBarsPadding()
                                .navigationBarsPadding()
                        ) {
                            TypeNovaNavHost(
                                navController = navController,
                                viewModel = viewModel,
                                dashboard = dashboard,
                                speedState = speedState,
                                wordState = wordState,
                                codeState = codeState,
                                learnState = learnState,
                                pythonState = pythonState,
                                arcadeState = arcadeState,
                                lastPressedKey = lastPressedKey,
                                onNavigate = ::navigateTo
                            )
                        }
                    }
                }
            } else {
                // Mobile / Compact Layout: Modal Drawer + TopAppBar + Bottom NavigationBar
                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet(
                            modifier = Modifier.width(276.dp),
                            drawerContainerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp)
                            ) {
                                TypeNovaLogo(showTagline = true, compact = true, modifier = Modifier.padding(8.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                HorizontalDivider(color = nova.cardBorder)
                                Spacer(modifier = Modifier.height(8.dp))
                                NavDestination.entries.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationDrawerItem(
                                        icon = { Icon(iconForDestination(dest), contentDescription = dest.label) },
                                        label = { Text(dest.label) },
                                        selected = selected,
                                        onClick = {
                                            scope.launch { drawerState.close() }
                                            navigateTo(dest)
                                        },
                                        colors = NavigationDrawerItemDefaults.colors(
                                            selectedContainerColor = nova.neonCyan.copy(alpha = 0.16f),
                                            selectedIconColor = nova.neonCyan,
                                            selectedTextColor = nova.neonCyan
                                        ),
                                        modifier = Modifier.testTag("nav_drawer_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) {
                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                title = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        TypeNovaLogo(compact = true)
                                    }
                                },
                                navigationIcon = {
                                    IconButton(
                                        onClick = { scope.launch { drawerState.open() } },
                                        modifier = Modifier.testTag("open_drawer_btn")
                                    ) {
                                        Icon(Icons.Rounded.Menu, contentDescription = "Open navigation menu")
                                    }
                                },
                                actions = {
                                    IconButton(
                                        onClick = { navigateTo(NavDestination.PROFILE) },
                                        modifier = Modifier.testTag("topbar_profile_btn")
                                    ) {
                                        Icon(Icons.Rounded.Person, contentDescription = "Profile")
                                    }
                                    IconButton(
                                        onClick = { navigateTo(NavDestination.SETTINGS) },
                                        modifier = Modifier.testTag("topbar_settings_btn")
                                    ) {
                                        Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                                    }
                                },
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface
                                )
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                bottomBarDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = iconForDestination(dest),
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = nova.neonCyan,
                                            selectedTextColor = nova.neonCyan,
                                            indicatorColor = nova.neonCyan.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        TypeNovaNavHost(
                            navController = navController,
                            viewModel = viewModel,
                            dashboard = dashboard,
                            speedState = speedState,
                            wordState = wordState,
                            codeState = codeState,
                            learnState = learnState,
                            pythonState = pythonState,
                            arcadeState = arcadeState,
                            lastPressedKey = lastPressedKey,
                            onNavigate = ::navigateTo,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeNovaNavHost(
    navController: NavHostController,
    viewModel: TypeNovaViewModel,
    dashboard: com.example.viewmodel.AppDashboardState,
    speedState: com.example.viewmodel.SpeedTestUiState,
    wordState: com.example.viewmodel.WordTestUiState,
    codeState: com.example.viewmodel.CodeTypingUiState,
    learnState: com.example.viewmodel.LearnUiState,
    pythonState: PythonAcademyUiState,
    arcadeState: com.example.engine.ArcadeGameState,
    lastPressedKey: Char?,
    onNavigate: (NavDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = NavDestination.HOME.route,
        modifier = modifier
    ) {
        composable(NavDestination.HOME.route) {
            HomeScreen(state = dashboard, onNavigate = onNavigate)
        }
        composable(NavDestination.GAME.route) {
            ArcadeScreen(
                arcadeState = arcadeState,
                arcadeScores = dashboard.arcadeScores,
                settings = dashboard.settings,
                lastPressedKey = lastPressedKey,
                viewModel = viewModel
            )
        }
        composable(NavDestination.WORD_TEST.route) {
            WordTestScreen(
                uiState = wordState,
                settings = dashboard.settings,
                lastPressedKey = lastPressedKey,
                viewModel = viewModel
            )
        }
        composable(NavDestination.SPEED_TEST.route) {
            SpeedTestScreen(
                uiState = speedState,
                settings = dashboard.settings,
                lastPressedKey = lastPressedKey,
                viewModel = viewModel,
                onOpenCertificates = { onNavigate(NavDestination.CERTIFICATES) }
            )
        }
        composable(NavDestination.CODE_TYPING.route) {
            CodeTypingScreen(
                uiState = codeState,
                settings = dashboard.settings,
                lastPressedKey = lastPressedKey,
                viewModel = viewModel
            )
        }
        composable(NavDestination.PYTHON_ACADEMY.route) {
            PythonAcademyScreen(
                uiState = pythonState,
                settings = dashboard.settings,
                lastPressedKey = lastPressedKey,
                inputManager = viewModel.inputManager,
                controller = viewModel.pythonAcademy,
                onToggleVirtualKeyboard = { viewModel.toggleVirtualKeyboard() }
            )
        }
        composable(NavDestination.LEARN.route) {
            LearnScreen(
                uiState = learnState,
                lessonProgress = dashboard.lessonProgress,
                settings = dashboard.settings,
                lastPressedKey = lastPressedKey,
                viewModel = viewModel
            )
        }
        composable(NavDestination.CERTIFICATES.route) {
            CertificatesScreen(
                profile = dashboard.profile,
                records = dashboard.records,
                onGoSpeedTest = { onNavigate(NavDestination.SPEED_TEST) }
            )
        }
        composable(NavDestination.LEADERBOARD.route) {
            LeaderboardScreen(
                profile = dashboard.profile,
                stats = dashboard.stats
            )
        }
        composable(NavDestination.PROFILE.route) {
            ProfileScreen(
                state = dashboard,
                viewModel = viewModel
            )
        }
        composable(NavDestination.SETTINGS.route) {
            SettingsScreen(
                settings = dashboard.settings,
                viewModel = viewModel
            )
        }
    }
}
