package com.slate.launcher

import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.ui.components.SlateGlassCard
import com.slate.launcher.core.ui.components.SlateGlassPill
import com.slate.launcher.core.ui.components.rememberSlateHaptics
import com.slate.launcher.core.ui.icons.SlateAppIcon
import com.slate.launcher.core.ui.theme.LocalAmbientTokens
import com.slate.launcher.core.ui.theme.SlateTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : ComponentActivity() {

    private var isDefaultHome by mutableStateOf(true)

    private val roleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        isDefaultHome = checkIsDefaultHome()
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

        // A home launcher must never finish/exit on system back press from the root screen.
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    // Handled by root launcher shell (returns to default home page in Phase 3).
                }
            },
        )

        setContent {
            val viewModel: SlateRootViewModel = hiltViewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val apps by viewModel.visibleApps.collectAsStateWithLifecycle()

            SlateTheme(themeMode = settings.themeMode) {
                PhaseTwoDesignShell(
                    apps = apps,
                    settings = settings,
                    isDefaultHome = isDefaultHome,
                    onRequestDefaultHome = ::requestDefaultHome,
                    onAppClick = { viewModel.launchApp(it) },
                    onCycleTheme = viewModel::cycleThemeMode,
                    onCycleShape = viewModel::cycleIconShape,
                    onToggleThemedIcons = viewModel::toggleThemedIcons,
                )
            }
        }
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
        runCatching {
            startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
        }
    }
}

@Composable
private fun PhaseTwoDesignShell(
    apps: List<AppItem>,
    settings: LauncherSettings,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onAppClick: (AppItem) -> Unit,
    onCycleTheme: () -> Unit,
    onCycleShape: () -> Unit,
    onToggleThemedIcons: () -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    val haptics = rememberSlateHaptics(settings.hapticFeedbackEnabled)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Slate Launcher",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = tokens.onSurface,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${apps.size} apps • Ambient Theme Engine",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onSurfaceMuted,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        if (!isDefaultHome) {
                            SlateGlassPill(
                                containerColor = tokens.primary,
                                modifier = Modifier.clickable {
                                    haptics.snap()
                                    onRequestDefaultHome()
                                },
                            ) {
                                Text(
                                    text = "Set Default Home",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = tokens.onPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                )
                            }
                        }
                        SlateGlassPill(
                            modifier = Modifier.clickable {
                                haptics.snap()
                                onCycleTheme()
                            },
                        ) {
                            Text(
                                text = settings.themeMode.name.lowercase().replace('_', ' '),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                        SlateGlassPill(
                            modifier = Modifier.clickable {
                                haptics.snap()
                                onCycleShape()
                            },
                        ) {
                            Text(
                                text = settings.iconShape.name.lowercase().replace('_', ' '),
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                        SlateGlassPill(
                            modifier = Modifier.clickable {
                                haptics.snap()
                                onToggleThemedIcons()
                            },
                        ) {
                            Text(
                                text = if (settings.themedIconsEnabled) "mono: on" else "mono: off",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (settings.themedIconsEnabled) tokens.primary else tokens.onSurfaceMuted,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(settings.gridColumns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(
                    items = apps,
                    key = { it.componentKey },
                ) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SlateAppIcon(
                            app = app,
                            size = 54.dp,
                            iconShape = settings.iconShape,
                            iconPackPackage = settings.activeIconPackPackage,
                            themedMonochrome = settings.themedIconsEnabled,
                            hapticsEnabled = settings.hapticFeedbackEnabled,
                            onClick = { onAppClick(app) },
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = tokens.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
