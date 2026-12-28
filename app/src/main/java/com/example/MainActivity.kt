package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ai.configureAppCheck
import com.example.data.AppLanguage
import com.example.data.RiskLevel
import com.example.ui.TransGuardViewModel
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStrings
import com.example.ui.i18n.stringsFor
import com.example.ui.screens.AiScreen
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.ContactsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.Esp32Screen
import com.example.ui.screens.PrivacyAndAboutDialog
import com.example.ui.screens.SafetyOnboardingDialog
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.TransGuardTheme

private enum class TransGuardTab(
    val route: String,
    val iconSelected: ImageVector,
    val iconUnselected: ImageVector,
) {
    DASHBOARD("dashboard", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    ALERTS("alerts", Icons.Rounded.Notifications, Icons.Outlined.Notifications),
    AI("ai", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    CONTACTS("contacts", Icons.Rounded.Contacts, Icons.Outlined.Contacts),
    ESP32("esp32", Icons.Rounded.Router, Icons.Outlined.Router),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure Firebase App Check with launch intent BEFORE setContent, ViewModels, or Firebase calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            val viewModel: TransGuardViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val language by viewModel.language.collectAsStateWithLifecycle()
            val strings = remember(language) { stringsFor(language) }
            var showSplash by remember { mutableStateOf(true) }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                TransGuardTheme(
                    themeMode = themeMode,
                    useTeluguFont = language == AppLanguage.TELUGU,
                ) {
                    Crossfade(
                        targetState = showSplash,
                        label = "splash_to_main",
                    ) { isSplash ->
                        if (isSplash) {
                            SplashScreen(
                                language = language,
                                onFinished = { showSplash = false },
                            )
                        } else {
                            TransGuardApp(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransGuardApp(viewModel: TransGuardViewModel) {
    val s = appStrings()
    val snapshot by viewModel.dashboard.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val language by viewModel.language.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val alertLogs by viewModel.alertLogs.collectAsStateWithLifecycle()
    val recentReadings by viewModel.recentReadings.collectAsStateWithLifecycle()
    val disclaimerAccepted by viewModel.disclaimerAccepted.collectAsStateWithLifecycle()
    val diagnosisState by viewModel.aiDiagnosisState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.aiChatMessages.collectAsStateWithLifecycle()
    val isChatBusy by viewModel.isAiChatBusy.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(TransGuardTab.DASHBOARD) }
    var showPrivacyAbout by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val smsPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        viewModel.refreshPermissions()
    }

    LaunchedEffect(Unit) {
        viewModel.refreshPermissions()
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = currentTab != TransGuardTab.DASHBOARD) {
        currentTab = TransGuardTab.DASHBOARD
    }

    if (disclaimerAccepted == false) {
        SafetyOnboardingDialog(
            language = language,
            onAccept = { viewModel.acceptDisclaimer() },
        )
    }

    if (showPrivacyAbout) {
        PrivacyAndAboutDialog(
            language = language,
            versionName = BuildConfig.VERSION_NAME,
            onDismiss = { showPrivacyAbout = false },
        )
    }

    val criticalAlertCount = remember(alertLogs) {
        alertLogs.count { RiskLevel.fromString(it.severity) == RiskLevel.CRITICAL }
    }

    fun requestSmsAndNotifPermissions() {
        val perms = buildList {
            add(Manifest.permission.SEND_SMS)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
        smsPermLauncher.launch(perms)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars,
                    ) {
                        TransGuardTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = when (tab) {
                                TransGuardTab.DASHBOARD -> s.navDashboard
                                TransGuardTab.ALERTS -> s.navAlerts
                                TransGuardTab.AI -> "AI"
                                TransGuardTab.CONTACTS -> s.navContacts
                                TransGuardTab.ESP32 -> s.navEsp32
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    if (tab == TransGuardTab.ALERTS && criticalAlertCount > 0) {
                                        BadgedBox(
                                            badge = {
                                                Badge {
                                                    Text(if (criticalAlertCount > 99) "99+" else "$criticalAlertCount")
                                                }
                                            },
                                        ) {
                                            Icon(
                                                imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                                contentDescription = label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                            contentDescription = label,
                                        )
                                    }
                                },
                                label = { Text(label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                ),
                                modifier = Modifier.testTag("nav_${tab.route}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    ) {
                        TransGuardTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            val label = when (tab) {
                                TransGuardTab.DASHBOARD -> s.navDashboard
                                TransGuardTab.ALERTS -> s.navAlerts
                                TransGuardTab.AI -> "AI"
                                TransGuardTab.CONTACTS -> s.navContacts
                                TransGuardTab.ESP32 -> s.navEsp32
                            }
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.iconSelected else tab.iconUnselected,
                                        contentDescription = label,
                                    )
                                },
                                label = { Text(label) },
                                modifier = Modifier.testTag("rail_${tab.route}"),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "tab_content",
                    ) { tab ->
                        when (tab) {
                            TransGuardTab.DASHBOARD -> DashboardScreen(
                                snapshot = snapshot,
                                settings = settings,
                                language = language,
                                recentReadings = recentReadings,
                                contactsCount = contacts.count { it.isEnabled },
                                alertsCount = alertLogs.size,
                                onToggleLanguage = { viewModel.toggleLanguage() },
                                onToggleMonitoring = { viewModel.toggleMonitoring() },
                                onPingOnce = { viewModel.pingOnce() },
                                onBroadcastSms = { viewModel.broadcastCurrentAlertSms() },
                                onOpenMaps = { lat, lng, label -> viewModel.openMaps(lat, lng, label) },
                                onCopyCoords = { coords ->
                                    viewModel.copyToClipboard("GPS", coords, s.coordsCopied)
                                },
                                onNavigateToEsp32 = { currentTab = TransGuardTab.ESP32 },
                                onNavigateToContacts = { currentTab = TransGuardTab.CONTACTS },
                                onNavigateToAlerts = { currentTab = TransGuardTab.ALERTS },
                            )

                            TransGuardTab.ALERTS -> AlertsScreen(
                                logs = alertLogs,
                                onResendSms = { viewModel.resendAlertSms(it) },
                                onOpenMaps = { lat, lng, label -> viewModel.openMaps(lat, lng, label) },
                                onClearAll = { viewModel.clearAllLogs() },
                            )

                            TransGuardTab.AI -> AiScreen(
                                language = language,
                                latestTelemetry = snapshot.latestTelemetry,
                                diagnosisState = diagnosisState,
                                chatMessages = chatMessages,
                                isChatBusy = isChatBusy,
                                onRunDiagnosis = { viewModel.runAiDiagnosis() },
                                onSendQuestion = { viewModel.sendAiQuestion(it) },
                                onClearChat = { viewModel.clearAiChat() },
                                onSendSmsDraft = { draft -> viewModel.sendCustomSmsDraft(draft) },
                                onCopyText = { text ->
                                    viewModel.copyToClipboard(
                                        "TransGuard AI SMS",
                                        text,
                                        if (language == AppLanguage.TELUGU) "SMS డ్రాఫ్ట్ కాపీ చేయబడింది" else "SMS draft copied",
                                    )
                                },
                            )

                            TransGuardTab.CONTACTS -> ContactsScreen(
                                contacts = contacts,
                                settings = settings,
                                hasSmsPermission = snapshot.hasSmsPermission,
                                onRequestSmsPermission = { requestSmsAndNotifPermissions() },
                                onSaveSettings = { viewModel.saveSettings(it, showToast = false) },
                                onSaveContact = { id, name, phone, role, filter ->
                                    viewModel.addOrUpdateContact(id, name, phone, role, filter)
                                },
                                onToggleContact = { c, enabled -> viewModel.setContactEnabled(c, enabled) },
                                onDeleteContact = { viewModel.deleteContact(it) },
                                onSendTestSms = { viewModel.sendTestSmsToContact(it) },
                                onResolvePickedContact = { uri, cb -> viewModel.resolvePickedContact(uri, cb) },
                            )

                            TransGuardTab.ESP32 -> Esp32Screen(
                                settings = settings,
                                linkStats = snapshot.linkStats,
                                isMonitoring = snapshot.isMonitoring,
                                language = language,
                                themeMode = themeMode,
                                onSelectLanguage = { viewModel.setLanguage(it) },
                                onSelectTheme = { viewModel.setThemeMode(it) },
                                onSaveSettings = { viewModel.saveSettings(it) },
                                onToggleMonitoring = { viewModel.toggleMonitoring() },
                                onPingOnce = { viewModel.pingOnce() },
                                onInjectPreset = {
                                    viewModel.injectPresetTest(it)
                                    currentTab = TransGuardTab.DASHBOARD
                                },
                                onInjectCustomPayload = {
                                    viewModel.injectCustomPayload(it, isTestPacket = true)
                                    currentTab = TransGuardTab.DASHBOARD
                                },
                                onCopySampleJson = { json ->
                                    viewModel.copyToClipboard("ESP32 JSON", json, s.jsonCopied)
                                },
                                onOpenPrivacyAbout = { showPrivacyAbout = true },
                            )
                        }
                    }
                }
            }
        }
    }
}
