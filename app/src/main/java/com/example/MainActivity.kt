package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import com.example.ui.screens.AddScheduleDialog
import com.example.ui.screens.AgendaScreen
import com.example.ui.screens.ManageCategoriesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.toColor
import com.example.ui.viewmodel.ScheduleViewModel
import com.example.ui.translation.TranslationHelper

class MainActivity : ComponentActivity() {
    private val viewModel: ScheduleViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request runtime permission for notifications on Android 13+
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS
            if (checkSelfPermission(permission) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(permission), 101)
            }
        }

        setContent {
            val themeMode by viewModel.themePreference.collectAsState()
            val accentColorHex by viewModel.accentColor.collectAsState()
            val categories by viewModel.categories.collectAsState()
            val language by viewModel.languagePreference.collectAsState()

            MyApplicationTheme(
                themeMode = themeMode,
                accentColorHex = accentColorHex
            ) {
                var showSplashScreen by remember { mutableStateOf(true) }

                Box(modifier = Modifier.fillMaxSize()) {
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route ?: "agenda"

                    var showAddDialog by remember { mutableStateOf(false) }

                    Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        val activeColor = remember(accentColorHex) { accentColorHex.toColor() }
                        NavigationBar(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                                .testTag("bottom_nav_bar"),
                            tonalElevation = 8.dp
                        ) {
                            NavigationBarItem(
                                selected = currentRoute == "agenda",
                                onClick = {
                                    if (currentRoute != "agenda") {
                                        navController.navigate("agenda") {
                                            popUpTo("agenda") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "Agenda"
                                    )
                                },
                                label = { Text(TranslationHelper.translate("agenda", language)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = activeColor,
                                    selectedTextColor = activeColor,
                                    indicatorColor = activeColor.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.testTag("nav_item_agenda")
                            )

                            NavigationBarItem(
                                selected = currentRoute == "categories",
                                onClick = {
                                    if (currentRoute != "categories") {
                                        navController.navigate("categories") {
                                            popUpTo("agenda") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Category,
                                        contentDescription = "Categories"
                                    )
                                },
                                label = { Text(TranslationHelper.translate("categories", language)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = activeColor,
                                    selectedTextColor = activeColor,
                                    indicatorColor = activeColor.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.testTag("nav_item_categories")
                            )

                            NavigationBarItem(
                                selected = currentRoute == "settings",
                                onClick = {
                                    if (currentRoute != "settings") {
                                        navController.navigate("settings") {
                                            popUpTo("agenda") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings"
                                    )
                                },
                                label = { Text(TranslationHelper.translate("settings", language)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = activeColor,
                                    selectedTextColor = activeColor,
                                    indicatorColor = activeColor.copy(alpha = 0.15f)
                                ),
                                modifier = Modifier.testTag("nav_item_settings")
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "agenda",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding()), // Custom handle of inner bar spacing
                        enterTransition = {
                            slideInHorizontally(initialOffsetX = { it }) + fadeIn()
                        },
                        exitTransition = {
                            slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                        },
                        popEnterTransition = {
                            slideInHorizontally(initialOffsetX = { -it }) + fadeIn()
                        },
                        popExitTransition = {
                            slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
                        }
                    ) {
                        composable("agenda") {
                            AgendaScreen(
                                viewModel = viewModel,
                                onAddTaskClick = { showAddDialog = true }
                            )
                        }
                        composable("categories") {
                            ManageCategoriesScreen(
                                viewModel = viewModel
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                viewModel = viewModel
                            )
                        }
                    }
                }

                // Add Schedule Slide-Up Sheet / Dialog integration
                if (showAddDialog && categories.isNotEmpty()) {
                    AddScheduleDialog(
                        categories = categories,
                        accentColorHex = accentColorHex,
                        language = language,
                        onDismiss = { showAddDialog = false },
                        onSave = { title, startDate, startTime, endDate, endTime, isAllDay, catId, repeatType, reminder, notes, isAlarm ->
                            viewModel.addSchedule(
                                title = title,
                                startDate = startDate,
                                startTime = startTime,
                                endDate = endDate,
                                endTime = endTime,
                                isAllDay = isAllDay,
                                categoryId = catId,
                                repeatType = repeatType,
                                reminderMinutes = reminder,
                                notes = notes,
                                isAlarm = isAlarm
                            )
                            showAddDialog = false
                        }
                    )
                }

                androidx.compose.animation.AnimatedVisibility(
                    visible = showSplashScreen,
                    enter = androidx.compose.animation.fadeIn(),
                    exit = androidx.compose.animation.fadeOut(androidx.compose.animation.core.tween(600))
                ) {
                    SplashScreenContent(
                        accentColorHex = accentColorHex,
                        onAnimationFinished = { showSplashScreen = false }
                    )
                }
            }
        }
    }
}
}

@Composable
fun SplashScreenContent(
    accentColorHex: String,
    onAnimationFinished: () -> Unit
) {
    val primaryColor = remember(accentColorHex) { accentColorHex.toColor() }
    var startAnimation by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        startAnimation = true
        kotlinx.coroutines.delay(1800)
        onAnimationFinished()
    }

    val scale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (startAnimation) 1.05f else 0.85f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = 1500,
            easing = androidx.compose.animation.core.LinearOutSlowInEasing
        ),
        label = "splash_scale"
    )

    val alpha by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = androidx.compose.animation.core.tween(
            durationMillis = 1200
        ),
        label = "splash_alpha"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .graphicsLayer(
                    scaleX = scale,
                    scaleY = scale,
                    alpha = alpha
                )
        ) {
            Text(
                text = "Kala",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    letterSpacing = 4.sp
                ),
                color = primaryColor
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Sederhana & Teratur",
                style = MaterialTheme.typography.titleSmall.copy(
                    letterSpacing = 2.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}
