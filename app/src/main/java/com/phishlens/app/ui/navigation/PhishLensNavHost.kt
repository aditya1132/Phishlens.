package com.phishlens.app.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.phishlens.app.ui.apk.ApkAnalysisScreen
import com.phishlens.app.ui.about.WhyFreeScreen
import com.phishlens.app.ui.devicescan.DeviceScanAppDetailScreen
import com.phishlens.app.ui.devicescan.DeviceScanScreen
import com.phishlens.app.ui.emergency.EmergencyHelpScreen
import com.phishlens.app.ui.history.HistoryScreen
import com.phishlens.app.ui.guardian.GuardianSetupScreen
import com.phishlens.app.ui.home.HomeScreen
import com.phishlens.app.ui.interceptor.LinkInterceptorScreen
import com.phishlens.app.ui.network.NetworkProtectionScreen
import com.phishlens.app.ui.qr.QrScannerScreen
import com.phishlens.app.ui.result.ResultScreen
import com.phishlens.app.ui.screenshot.ScreenshotAnalysisScreen
import com.phishlens.app.ui.settings.SettingsScreen
import com.phishlens.app.ui.text.TextAnalysisScreen
import com.phishlens.app.ui.upi.UpiVerificationScreen
import com.phishlens.app.ui.voice.VoiceCallAnalysisScreen
import com.phishlens.app.ui.theme.BrandBlue
import com.phishlens.app.ui.theme.BrandBlueContainer
import com.phishlens.app.ui.theme.OnBrandBlueContainer
import com.phishlens.app.ui.theme.TextMuted
import com.phishlens.app.ui.theme.TextSecondary
import com.phishlens.app.ui.viewmodel.PhishLensViewModel

object Destinations {
    const val HOME = "home"
    const val TEXT_ANALYSIS = "text_analysis"
    const val SCREENSHOT_ANALYSIS = "screenshot_analysis"
    const val QR_SCANNER = "qr_scanner"
    const val UPI_VERIFICATION = "upi_verification"
    const val VOICE_CALL_ANALYSIS = "voice_call_analysis"
    const val APK_ANALYSIS = "apk_analysis"
    const val DEVICE_SCAN = "device_scan"
    const val DEVICE_SCAN_DETAIL = "device_scan_detail"
    const val NETWORK_PROTECTION = "network_protection"
    const val RESULT = "result"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val LINK_INTERCEPTOR = "link_interceptor"
    const val GUARDIAN_MODE = "guardian_mode"
    const val WHY_WE_ARE_FREE = "why_we_are_free"
    const val EMERGENCY_HELP = "emergency_help"
    const val ONBOARDING = "onboarding"
}

@Composable
fun PhishLensNavHost(
    viewModel: PhishLensViewModel,
    initialScreen: String? = null,
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val interceptedUrl by viewModel.interceptedUrl.collectAsStateWithLifecycle()

    // Handle deep navigation from notification tap
    LaunchedEffect(initialScreen) {
        if (initialScreen == "NETWORK_PROTECTION") {
            navController.navigate(Destinations.NETWORK_PROTECTION)
        }
    }

    // Automatically navigate to Link Interceptor HUD when a link is clicked via ACTION_VIEW
    LaunchedEffect(interceptedUrl) {
        if (!interceptedUrl.isNullOrBlank() && currentRoute != Destinations.LINK_INTERCEPTOR) {
            navController.navigate(Destinations.LINK_INTERCEPTOR)
        }
    }

    val showBottomBar = currentRoute in listOf(
        Destinations.HOME,
        Destinations.HISTORY,
        Destinations.SETTINGS
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF3F4F9)),
                    contentAlignment = Alignment.Center
                ) {
                    NavigationBar(
                        containerColor = Color(0xFFF3F4F9),
                        tonalElevation = 0.dp,
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
                    ) {
                        NavigationBarItem(
                            selected = currentRoute == Destinations.HOME,
                            onClick = {
                                navController.navigate(Destinations.HOME) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = "Radar",
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    "Radar",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OnBrandBlueContainer,
                                selectedTextColor = BrandBlue,
                                indicatorColor = BrandBlueContainer,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )

                        NavigationBarItem(
                            selected = currentRoute == Destinations.HISTORY,
                            onClick = {
                                navController.navigate(Destinations.HISTORY) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "Verdicts",
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    "Verdicts",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OnBrandBlueContainer,
                                selectedTextColor = BrandBlue,
                                indicatorColor = BrandBlueContainer,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )

                        NavigationBarItem(
                            selected = currentRoute == Destinations.SETTINGS,
                            onClick = {
                                navController.navigate(Destinations.SETTINGS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Settings",
                                    modifier = Modifier.size(24.dp)
                                )
                            },
                            label = {
                                Text(
                                    "Policy & Info",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = OnBrandBlueContainer,
                                selectedTextColor = BrandBlue,
                                indicatorColor = BrandBlueContainer,
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            NavHost(
                navController = navController,
                startDestination = Destinations.HOME,
                modifier = Modifier
                    .padding(innerPadding)
                    .widthIn(max = 720.dp)
                    .fillMaxSize(),
                enterTransition = { EnterTransition.None },
                exitTransition = { ExitTransition.None }
            ) {
            composable(Destinations.HOME) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToText = { navController.navigate(Destinations.TEXT_ANALYSIS) },
                    onNavigateToScreenshot = { navController.navigate(Destinations.SCREENSHOT_ANALYSIS) },
                    onNavigateToQr = { navController.navigate(Destinations.QR_SCANNER) },
                    onNavigateToUpi = { navController.navigate(Destinations.UPI_VERIFICATION) },
                    onNavigateToVoice = { navController.navigate(Destinations.VOICE_CALL_ANALYSIS) },
                    onNavigateToApk = { navController.navigate(Destinations.APK_ANALYSIS) },
                    onNavigateToDeviceScan = { navController.navigate(Destinations.DEVICE_SCAN) },
                    onNavigateToResult = { navController.navigate(Destinations.RESULT) },
                    onNavigateToSettings = { navController.navigate(Destinations.SETTINGS) },
                    onNavigateToHistory = { navController.navigate(Destinations.HISTORY) },
                    onNavigateToGuardian = { navController.navigate(Destinations.GUARDIAN_MODE) },
                    onNavigateToNetworkProtection = { navController.navigate(Destinations.NETWORK_PROTECTION) },
                    onNavigateToWhyFree = { navController.navigate(Destinations.WHY_WE_ARE_FREE) },
                    onNavigateToEmergency = { navController.navigate(Destinations.EMERGENCY_HELP) }
                )
            }

            composable(Destinations.DEVICE_SCAN) {
                DeviceScanScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToDetail = { navController.navigate(Destinations.DEVICE_SCAN_DETAIL) }
                )
            }

            composable(Destinations.DEVICE_SCAN_DETAIL) {
                DeviceScanAppDetailScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Destinations.NETWORK_PROTECTION) {
                NetworkProtectionScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Destinations.UPI_VERIFICATION) {
                UpiVerificationScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Destinations.VOICE_CALL_ANALYSIS) {
                VoiceCallAnalysisScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToResult = {
                        navController.navigate(Destinations.RESULT) {
                            popUpTo(Destinations.HOME)
                        }
                    }
                )
            }

            composable(Destinations.APK_ANALYSIS) {
                ApkAnalysisScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToResult = {
                        navController.navigate(Destinations.RESULT) {
                            popUpTo(Destinations.HOME)
                        }
                    }
                )
            }

            composable(Destinations.TEXT_ANALYSIS) {
                TextAnalysisScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToResult = {
                        navController.navigate(Destinations.RESULT) {
                            popUpTo(Destinations.HOME)
                        }
                    }
                )
            }

            composable(Destinations.SCREENSHOT_ANALYSIS) {
                ScreenshotAnalysisScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToResult = {
                        navController.navigate(Destinations.RESULT) {
                            popUpTo(Destinations.HOME)
                        }
                    }
                )
            }

            composable(Destinations.QR_SCANNER) {
                QrScannerScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToResult = {
                        navController.navigate(Destinations.RESULT) {
                            popUpTo(Destinations.HOME)
                        }
                    }
                )
            }

            composable(Destinations.RESULT) {
                ResultScreen(
                    viewModel = viewModel,
                    onNavigateHome = {
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.HOME) { inclusive = true }
                        }
                    },
                    onNavigateToEmergency = { navController.navigate(Destinations.EMERGENCY_HELP) }
                )
            }

            composable(Destinations.HISTORY) {
                HistoryScreen(viewModel = viewModel)
            }

            composable(Destinations.SETTINGS) {
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() },
                    onNavigateToGuardian = { navController.navigate(Destinations.GUARDIAN_MODE) },
                    onNavigateToNetworkProtection = { navController.navigate(Destinations.NETWORK_PROTECTION) },
                    onNavigateToWhyFree = { navController.navigate(Destinations.WHY_WE_ARE_FREE) },
                    onNavigateToEmergency = { navController.navigate(Destinations.EMERGENCY_HELP) },
                    onNavigateToOnboarding = { navController.navigate(Destinations.ONBOARDING) }
                )
            }

            composable(Destinations.ONBOARDING) {
                com.phishlens.app.ui.onboarding.OnboardingScreen(
                    onComplete = { navController.popBackStack() }
                )
            }

            composable(Destinations.EMERGENCY_HELP) {
                EmergencyHelpScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Destinations.WHY_WE_ARE_FREE) {
                WhyFreeScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Destinations.GUARDIAN_MODE) {
                GuardianSetupScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Destinations.LINK_INTERCEPTOR) {
                LinkInterceptorScreen(
                    viewModel = viewModel,
                    onDismiss = {
                        navController.navigate(Destinations.HOME) {
                            popUpTo(Destinations.HOME) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
}
