package com.slate.launcher

import android.app.role.RoleManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slate.launcher.core.model.GestureAction
import com.slate.launcher.core.ui.components.CrtScanlinesOverlay
import com.slate.launcher.core.ui.theme.SlateTheme
import com.slate.launcher.core.ui.theme.SlateWallpaperLayer
import com.slate.launcher.feature.drawer.SmartAppDrawer
import com.slate.launcher.feature.home.HomeCanvas
import com.slate.launcher.feature.search.OmniSearchSheet
import com.slate.launcher.feature.settings.SettingsStudioScreen
import com.slate.launcher.feature.widgets.WidgetSheet
import com.slate.launcher.services.SlateAccessibilityService
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private enum class SlateOverlay {
    NONE,
    DRAWER,
    SEARCH,
    WIDGETS,
    SETTINGS,
}

@AndroidEntryPoint
class HomeActivity : FragmentActivity() {

    private var isDefaultHome by mutableStateOf(true)
    private var activeOverlay by mutableStateOf(SlateOverlay.NONE)
    private var hiddenUnlocked by mutableStateOf(false)
    private var pendingWidgetId: Int? = null
    private lateinit var rootViewModelRef: SlateRootViewModel

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        isDefaultHome = checkIsDefaultHome()
    }

    private val wallpaperPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null && ::rootViewModelRef.isInitialized) {
            rootViewModelRef.setInAppWallpaperFromUri(uri)
        }
    }

    private val widgetBindLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (::rootViewModelRef.isInitialized) {
            if (result.resultCode == RESULT_OK) {
                rootViewModelRef.widgetController.refreshBoundWidgets()
            } else {
                pendingWidgetId?.let { rootViewModelRef.widgetController.deleteWidgetId(it) }
            }
            pendingWidgetId = null
        }
    }

    private val exportBackupLauncher = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null && ::rootViewModelRef.isInitialized) {
            lifecycleScopeLaunch {
                val json = rootViewModelRef.exportBackupJson()
                contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
        }
    }

    private val importBackupLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null && ::rootViewModelRef.isInitialized) {
            val raw = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            if (!raw.isNullOrBlank()) {
                rootViewModelRef.importBackupJson(raw)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (::rootViewModelRef.isInitialized) {
            rootViewModelRef.widgetController.startListening()
        }
    }

    override fun onStop() {
        super.onStop()
        if (::rootViewModelRef.isInitialized) {
            rootViewModelRef.widgetController.stopListening()
        }
    }

    override fun onResume() {
        super.onResume()
        isDefaultHome = checkIsDefaultHome()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        isDefaultHome = checkIsDefaultHome()

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (activeOverlay != SlateOverlay.NONE) {
                        activeOverlay = SlateOverlay.NONE
                    }
                }
            },
        )

        setContent {
            val viewModel: SlateRootViewModel = hiltViewModel()
            rootViewModelRef = viewModel
            val scope = rememberCoroutineScope()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val visibleApps by viewModel.visibleApps.collectAsStateWithLifecycle()
            val hiddenApps by viewModel.hiddenApps.collectAsStateWithLifecycle()
            val readout by viewModel.systemReadout.collectAsStateWithLifecycle()
            val badges by viewModel.badges.collectAsStateWithLifecycle()
            val boundWidgetIds by viewModel.boundWidgetIds.collectAsStateWithLifecycle()

            SlateTheme(
                themeMode = settings.themeMode,
                themePreset = settings.themePreset,
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    // In-app wallpaper layer (leaves device wallpaper untouched in DEVICE mode)
                    SlateWallpaperLayer(config = settings.wallpaperConfig)

                    HomeCanvas(
                        apps = visibleApps,
                        settings = settings,
                        readout = readout,
                        badges = badges,
                        isDefaultHome = isDefaultHome,
                        onRequestDefaultHome = ::requestDefaultHome,
                        onLaunchApp = { viewModel.launchApp(it) },
                        onTriggerGesture = { action -> handleGestureAction(action) },
                        onOpenDrawer = { activeOverlay = SlateOverlay.DRAWER },
                        onOpenSearch = { activeOverlay = SlateOverlay.SEARCH },
                        onOpenWidgets = { activeOverlay = SlateOverlay.WIDGETS },
                        onOpenSettings = { activeOverlay = SlateOverlay.SETTINGS },
                    )

                    AnimatedVisibility(
                        visible = activeOverlay == SlateOverlay.DRAWER,
                        enter = slideInVertically { it / 3 } + fadeIn(),
                        exit = slideOutVertically { it / 3 } + fadeOut(),
                    ) {
                        SmartAppDrawer(
                            apps = visibleApps,
                            settings = settings,
                            badges = badges,
                            onLaunchApp = { viewModel.launchApp(it) },
                            onPinToFavorites = viewModel::pinToFavorites,
                            onPinToDock = viewModel::pinToDock,
                            onAddToCoverFolder = viewModel::addToCoverFolder,
                            onHideApp = { viewModel.setAppHidden(it, true) },
                            onRenameApp = viewModel::renameApp,
                            onChangeCategory = viewModel::changeAppCategory,
                            onOpenSearch = { activeOverlay = SlateOverlay.SEARCH },
                            onDismiss = { activeOverlay = SlateOverlay.NONE },
                        )
                    }

                    AnimatedVisibility(
                        visible = activeOverlay == SlateOverlay.SEARCH,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        OmniSearchSheet(
                            apps = visibleApps,
                            settings = settings,
                            onLaunchApp = { viewModel.launchApp(it) },
                            onLoadShortcuts = { app -> viewModel.loadShortcuts(app) },
                            onLaunchShortcut = viewModel::launchShortcut,
                            onDismiss = { activeOverlay = SlateOverlay.NONE },
                        )
                    }

                    AnimatedVisibility(
                        visible = activeOverlay == SlateOverlay.WIDGETS,
                        enter = slideInVertically { it / 3 } + fadeIn(),
                        exit = slideOutVertically { it / 3 } + fadeOut(),
                    ) {
                        WidgetSheet(
                            widgetController = viewModel.widgetController,
                            boundWidgetIds = boundWidgetIds,
                            onRequestAddWidget = { info -> requestBindWidget(viewModel, info) },
                            onRemoveWidget = { id -> viewModel.widgetController.deleteWidgetId(id) },
                            onDismiss = { activeOverlay = SlateOverlay.NONE },
                        )
                    }

                    AnimatedVisibility(
                        visible = activeOverlay == SlateOverlay.SETTINGS,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        SettingsStudioScreen(
                            settings = settings,
                            hiddenApps = if (hiddenUnlocked) hiddenApps else emptyList(),
                            onSelectThemePreset = viewModel::selectThemePreset,
                            onUpdateWallpaper = viewModel::updateWallpaperConfig,
                            onPickInAppWallpaperImage = { wallpaperPickerLauncher.launch("image/*") },
                            onSelectLayoutMode = viewModel::setLayoutMode,
                            onSelectIconShape = viewModel::setIconShape,
                            onSelectRailPosition = viewModel::setRailPosition,
                            onToggleDock = viewModel::setShowDock,
                            onToggleSysReadout = viewModel::setShowSysReadout,
                            onToggleQuickBall = viewModel::setShowQuickBall,
                            onToggleCrtScanlines = viewModel::setCrtScanlinesEnabled,
                            onToggleThemedIcons = viewModel::setThemedIcons,
                            onToggleAutoLaunchSingle = viewModel::setAutoLaunchSingleSearchMatch,
                            onSelectIconPack = viewModel::setActiveIconPack,
                            onCycleGesture = viewModel::setGesture,
                            onOpenHiddenSpace = ::authenticateHiddenSpace,
                            onUnhideApp = { viewModel.setAppHidden(it, false) },
                            onExportBackup = { exportBackupLauncher.launch("slate_backup.slate.json") },
                            onImportBackup = { importBackupLauncher.launch(arrayOf("application/json", "*/*")) },
                            onDismiss = {
                                hiddenUnlocked = false
                                activeOverlay = SlateOverlay.NONE
                            },
                        )
                    }

                    CrtScanlinesOverlay(enabled = settings.crtScanlinesEnabled)
                }
            }
        }
    }

    private fun handleGestureAction(action: GestureAction) {
        when (action) {
            GestureAction.NONE -> Unit
            GestureAction.OPEN_DRAWER -> activeOverlay = SlateOverlay.DRAWER
            GestureAction.OPEN_SEARCH -> activeOverlay = SlateOverlay.SEARCH
            GestureAction.OPEN_WIDGET_SHEET -> activeOverlay = SlateOverlay.WIDGETS
            GestureAction.OPEN_SETTINGS -> activeOverlay = SlateOverlay.SETTINGS
            GestureAction.OPEN_HIDDEN_SPACE -> {
                activeOverlay = SlateOverlay.SETTINGS
                authenticateHiddenSpace()
            }
            GestureAction.LOCK_SCREEN -> {
                if (!SlateAccessibilityService.requestLockScreen()) {
                    activeOverlay = SlateOverlay.SETTINGS
                }
            }
            GestureAction.EXPAND_NOTIFICATIONS -> {
                runCatching {
                    val sb = getSystemService("statusbar")
                    val clazz = Class.forName("android.app.StatusBarManager")
                    clazz.getMethod("expandNotificationsPanel").invoke(sb)
                }
            }
        }
    }

    private fun requestBindWidget(viewModel: SlateRootViewModel, info: AppWidgetProviderInfo) {
        val id = viewModel.widgetController.allocateWidgetId()
        if (!viewModel.widgetController.tryBindWidget(id, info)) {
            pendingWidgetId = id
            widgetBindLauncher.launch(viewModel.widgetController.createBindIntent(id, info))
        }
    }

    private fun authenticateHiddenSpace() {
        val manager = BiometricManager.from(this)
        val canAuth = manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL,
        )
        if (canAuth != BiometricManager.BIOMETRIC_SUCCESS) {
            hiddenUnlocked = true
            return
        }
        val executor = ContextCompat.getMainExecutor(this)
        val prompt = BiometricPrompt(
            this,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    hiddenUnlocked = true
                }
            },
        )
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Unlock Hidden Space")
            .setSubtitle("Verify to view hidden apps")
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
            )
            .build()
        prompt.authenticate(info)
    }

    private fun checkIsDefaultHome(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                return roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            }
        }
        val homeIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolved = packageManager.resolveActivity(homeIntent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolved?.activityInfo?.packageName == packageName
    }

    private fun requestDefaultHome() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                roleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                return
            }
        }
        runCatching { startActivity(Intent(Settings.ACTION_HOME_SETTINGS)) }
    }

    private fun lifecycleScopeLaunch(block: suspend () -> Unit) {
        val scope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO)
        scope.launch { block() }
    }
}
