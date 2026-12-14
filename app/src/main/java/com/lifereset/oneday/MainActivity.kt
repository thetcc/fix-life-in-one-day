package com.lifereset.oneday

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.lifereset.oneday.notifications.NotificationHelper
import com.lifereset.oneday.ui.LifeResetViewModel
import com.lifereset.oneday.ui.components.OnboardingOverlay
import com.lifereset.oneday.ui.components.PinLockOverlay
import com.lifereset.oneday.ui.components.UsageGuideDialog
import com.lifereset.oneday.ui.screens.ProtocolScreen
import com.lifereset.oneday.ui.screens.ReflectScreen
import com.lifereset.oneday.ui.screens.SettingsScreen
import com.lifereset.oneday.ui.screens.TodayDashboardScreen
import com.lifereset.oneday.ui.theme.LifeResetTheme
import com.lifereset.oneday.ui.theme.PaperColors
import com.lifereset.oneday.util.DomainRules

class MainActivity : ComponentActivity() {
    companion object {
        // 离开前台超过 300 秒（5 分钟）后自动重新上锁
        private const val LOCK_TIMEOUT_MS = 300_000L
    }

    private val viewModel: LifeResetViewModel by viewModels()

    private var currentRoute by mutableStateOf("today")
    private var incomingPrompt by mutableStateOf<String?>(null)
    private var incomingReflectSection by mutableIntStateOf(0)
    private var isUnlocked by mutableStateOf(true)
    private var lastBackgroundAtMs: Long = 0L

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 确保浅色米白纸张主题下，系统状态栏与导航栏图标为深色
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        isUnlocked = !viewModel.isAppLockRequired()
        askNotificationPermissionIfNeeded()
        handleNavigationIntent(intent)

        setContent {
            LifeResetTheme {
                LifeResetRootScreen(
                    viewModel = viewModel,
                    currentRoute = currentRoute,
                    isUnlocked = isUnlocked,
                    onUnlocked = {
                        isUnlocked = true
                        lastBackgroundAtMs = 0L
                    },
                    onRouteChange = { route ->
                        currentRoute = route
                        if (route != "reflect") {
                            incomingReflectSection = 0
                        }
                    },
                    onNavigateToReflectSection = { section ->
                        incomingReflectSection = section
                        currentRoute = "reflect"
                    },
                    initialPrompt = incomingPrompt,
                    initialReflectSection = incomingReflectSection,
                    onRequestNotification = { askNotificationPermissionIfNeeded() }
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (viewModel.isAppLockRequired() && isUnlocked &&
            DomainRules.shouldRelockAfterBackground(lastBackgroundAtMs, System.currentTimeMillis(), LOCK_TIMEOUT_MS)
        ) {
            isUnlocked = false
        }
        lastBackgroundAtMs = 0L
    }

    override fun onStop() {
        super.onStop()
        if (viewModel.isAppLockRequired() && isUnlocked) {
            lastBackgroundAtMs = System.currentTimeMillis()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNavigationIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDateIfNeeded()
    }

    private fun handleNavigationIntent(intent: Intent?) {
        val target = intent?.getStringExtra(NotificationHelper.EXTRA_TARGET_ROUTE)
        val prompt = intent?.getStringExtra(NotificationHelper.EXTRA_PROMPT_QUESTION)
        val section = intent?.getIntExtra(NotificationHelper.EXTRA_REFLECT_SECTION, 0) ?: 0
        if (!target.isNullOrBlank()) {
            currentRoute = target
        }
        if (!prompt.isNullOrBlank()) {
            incomingPrompt = prompt
        }
        incomingReflectSection = section
    }

    private fun askNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}

@Composable
private fun LifeResetRootScreen(
    viewModel: LifeResetViewModel,
    currentRoute: String,
    isUnlocked: Boolean,
    onUnlocked: () -> Unit,
    onRouteChange: (String) -> Unit,
    onNavigateToReflectSection: (Int) -> Unit,
    initialPrompt: String?,
    initialReflectSection: Int,
    onRequestNotification: () -> Unit
) {
    val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var showHelpDialog by remember { mutableStateOf(false) }

    if (settings.appLockEnabled && settings.hasAppLockPin && !isUnlocked) {
        PinLockOverlay(
            onVerifyPin = { pin -> viewModel.verifyPin(pin) },
            onUnlocked = onUnlocked,
            onResetAppLock = {
                viewModel.clearAppLock()
                onUnlocked()
            }
        )
        return
    }

    if (!hasCompletedOnboarding) {
        OnboardingOverlay(
            onFinish = { goProtocol ->
                viewModel.completeOnboarding()
                if (goProtocol) {
                    onRouteChange("protocol")
                }
            },
            onRequestNotification = onRequestNotification
        )
        return
    }

    val navItems = listOf(
        Triple("today", "今日", Icons.Outlined.Home),
        Triple("protocol", "协议", Icons.Outlined.AutoAwesome),
        Triple("reflect", "觉察", Icons.Outlined.EditNote),
        Triple("settings", "设置", Icons.Outlined.Settings)
    )

    Scaffold(
        containerColor = PaperColors.IvoryBackground,
        bottomBar = {
            NavigationBar(containerColor = PaperColors.PaperCard) {
                navItems.forEach { (route, label, icon) ->
                    NavigationBarItem(
                        selected = currentRoute == route,
                        onClick = { onRouteChange(route) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = PaperColors.ForestSage,
                            selectedTextColor = PaperColors.ForestSage,
                            indicatorColor = PaperColors.ForestSageSoft,
                            unselectedIconColor = PaperColors.InkSepia,
                            unselectedTextColor = PaperColors.InkSepia
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (currentRoute) {
                "today" -> TodayDashboardScreen(
                    viewModel = viewModel,
                    onNavigateToProtocol = { onRouteChange("protocol") },
                    onNavigateToReflect = { onNavigateToReflectSection(1) },
                    onOpenHelp = { showHelpDialog = true }
                )
                "protocol" -> ProtocolScreen(
                    viewModel = viewModel,
                    onCompletedToDashboard = { onRouteChange("today") },
                    onOpenHelp = { showHelpDialog = true }
                )
                "reflect" -> ReflectScreen(
                    viewModel = viewModel,
                    initialPrompt = initialPrompt,
                    initialSection = initialReflectSection
                )
                "settings" -> SettingsScreen(
                    viewModel = viewModel,
                    onStartNewReset = { onRouteChange("protocol") }
                )
            }
        }
    }

    if (showHelpDialog) {
        UsageGuideDialog(
            onDismiss = { showHelpDialog = false },
            onReplayOnboarding = { viewModel.showOnboardingAgain() }
        )
    }
}
