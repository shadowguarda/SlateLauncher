package com.slate.launcher.feature.settings

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.CategoryRailPosition
import com.slate.launcher.core.model.GestureAction
import com.slate.launcher.core.model.HomeLayoutMode
import com.slate.launcher.core.model.IconShape
import com.slate.launcher.core.model.InAppWallpaperPreset
import com.slate.launcher.core.model.ThemePreset
import com.slate.launcher.core.model.WallpaperConfig
import com.slate.launcher.core.model.WallpaperMode
import com.slate.launcher.core.ui.components.SlateGlassCard
import com.slate.launcher.core.ui.components.SlateGlassPill
import com.slate.launcher.core.ui.icons.IconPackResolver
import com.slate.launcher.core.ui.icons.InstalledIconPack
import com.slate.launcher.core.ui.theme.LocalAmbientTokens

@Composable
fun SettingsStudioScreen(
    settings: LauncherSettings,
    hiddenApps: List<AppItem>,
    onSelectThemePreset: (ThemePreset) -> Unit,
    onUpdateWallpaper: (WallpaperConfig) -> Unit,
    onPickInAppWallpaperImage: () -> Unit,
    onSelectLayoutMode: (HomeLayoutMode) -> Unit,
    onSelectIconShape: (IconShape) -> Unit,
    onSelectRailPosition: (CategoryRailPosition) -> Unit,
    onToggleDock: (Boolean) -> Unit,
    onToggleSysReadout: (Boolean) -> Unit,
    onToggleQuickBall: (Boolean) -> Unit,
    onToggleCrtScanlines: (Boolean) -> Unit,
    onToggleThemedIcons: (Boolean) -> Unit,
    onToggleAutoLaunchSingle: (Boolean) -> Unit,
    onSelectIconPack: (String?) -> Unit,
    onCycleGesture: (String, GestureAction) -> Unit,
    onOpenHiddenSpace: () -> Unit,
    onUnhideApp: (AppItem) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val tokens = LocalAmbientTokens.current
    var iconPacks by remember { mutableStateOf<List<InstalledIconPack>>(emptyList()) }

    LaunchedEffect(Unit) {
        iconPacks = IconPackResolver.getInstalledIconPacks(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        SlateGlassPill(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Slate Settings Studio",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onSurface,
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close", tint = tokens.onSurfaceMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
        ) {
            // 1. Theme Studio (15 Themes)
            item(key = "theme_studio") {
                SectionCard("Theme Studio (${ThemePreset.entries.size} Themes)") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ThemePreset.entries, key = { it.name }) { preset ->
                            val selected = settings.themePreset == preset
                            Column(
                                modifier = Modifier
                                    .width(108.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(preset.surfaceElevatedHex))
                                    .border(
                                        width = if (selected) 2.dp else 0.75.dp,
                                        color = if (selected) Color(preset.primaryHex) else Color(preset.borderHex),
                                        shape = RoundedCornerShape(16.dp),
                                    )
                                    .clickable { onSelectThemePreset(preset) }
                                    .padding(10.dp),
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.primaryHex)),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Color(preset.secondaryHex)),
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(preset.onSurfaceHex),
                                    maxLines = 2,
                                )
                            }
                        }
                    }
                }
            }

            // 2. In-App Wallpaper Studio (Device untouched!)
            item(key = "wallpaper_studio") {
                val wp = settings.wallpaperConfig
                SectionCard("In-App Wallpaper (Device Wallpaper Untouched)") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        WallpaperMode.entries.forEach { mode ->
                            OptionChip(
                                label = when (mode) {
                                    WallpaperMode.DEVICE -> "Device"
                                    WallpaperMode.IN_APP_PRESET -> "Slate Preset"
                                    WallpaperMode.IN_APP_IMAGE -> "Slate Image"
                                },
                                selected = wp.mode == mode,
                                onClick = { onUpdateWallpaper(wp.copy(mode = mode)) },
                            )
                        }
                    }

                    if (wp.mode == WallpaperMode.IN_APP_PRESET) {
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(InAppWallpaperPreset.entries, key = { it.name }) { preset ->
                                val selected = wp.preset == preset
                                Box(
                                    modifier = Modifier
                                        .size(width = 88.dp, height = 54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(preset.startHex),
                                                    Color(preset.middleHex),
                                                    Color(preset.endHex),
                                                ),
                                            ),
                                        )
                                        .border(
                                            width = if (selected) 2.dp else 0.75.dp,
                                            color = if (selected) tokens.primary else tokens.borderHairline,
                                            shape = RoundedCornerShape(12.dp),
                                        )
                                        .clickable { onUpdateWallpaper(wp.copy(preset = preset)) }
                                        .padding(6.dp),
                                    contentAlignment = Alignment.BottomStart,
                                ) {
                                    Text(
                                        text = preset.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    if (wp.mode == WallpaperMode.IN_APP_IMAGE) {
                        Spacer(modifier = Modifier.height(10.dp))
                        SlateGlassPill(
                            containerColor = tokens.primary,
                            modifier = Modifier.clickable { onPickInAppWallpaperImage() },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Rounded.Image, null, tint = tokens.onPrimary)
                                Text(
                                    text = "Pick Image for Slate Only",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onPrimary,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Blur: ${wp.blurDp.toInt()} dp",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onSurfaceMuted,
                    )
                    Slider(
                        value = wp.blurDp,
                        onValueChange = { onUpdateWallpaper(wp.copy(blurDp = it)) },
                        valueRange = 0f..25f,
                    )
                    Text(
                        text = "Dim: ${(wp.dimAlpha * 100).toInt()}%",
                        style = MaterialTheme.typography.labelSmall,
                        color = tokens.onSurfaceMuted,
                    )
                    Slider(
                        value = wp.dimAlpha,
                        onValueChange = { onUpdateWallpaper(wp.copy(dimAlpha = it)) },
                        valueRange = 0f..0.75f,
                    )
                }
            }

            // 3. Layout & Icons
            item(key = "layout_icons") {
                SectionCard("Layout & Icons") {
                    Text("Home Layout", style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HomeLayoutMode.entries) { mode ->
                            OptionChip(mode.name.replace('_', ' '), settings.homeLayoutMode == mode) {
                                onSelectLayoutMode(mode)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Drawer Category Rail", style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CategoryRailPosition.entries.forEach { pos ->
                            OptionChip(pos.name, settings.categoryRailPosition == pos) {
                                onSelectRailPosition(pos)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Icon Shape", style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(IconShape.entries) { shape ->
                            OptionChip(shape.name.replace('_', ' '), settings.iconShape == shape) {
                                onSelectIconShape(shape)
                            }
                        }
                    }

                    if (iconPacks.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Icon Pack", style = MaterialTheme.typography.labelMedium, color = tokens.onSurfaceMuted)
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                OptionChip("System", settings.activeIconPackPackage == null) {
                                    onSelectIconPack(null)
                                }
                            }
                            items(iconPacks, key = { it.packageName }) { pack ->
                                OptionChip(pack.label, settings.activeIconPackPackage == pack.packageName) {
                                    onSelectIconPack(pack.packageName)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    ToggleRow("Show Bottom Dock", settings.showDock, onToggleDock)
                    ToggleRow("SysReadout Telemetry Strip", settings.showSysReadout, onToggleSysReadout)
                    ToggleRow("Floating Reachability Ball", settings.showQuickBall, onToggleQuickBall)
                    ToggleRow("CRT Phosphor Scanlines", settings.crtScanlinesEnabled, onToggleCrtScanlines)
                    ToggleRow("Monochrome Themed Icons", settings.themedIconsEnabled, onToggleThemedIcons)
                    ToggleRow("Auto-Open Single Search Match", settings.autoLaunchSingleSearchMatch, onToggleAutoLaunchSingle)
                }
            }

            // 4. Gestures
            item(key = "gestures") {
                SectionCard("Home Gestures") {
                    GestureRow("Swipe Up", settings.gestureSwipeUp) { onCycleGesture("up", it) }
                    GestureRow("Swipe Down", settings.gestureSwipeDown) { onCycleGesture("down", it) }
                    GestureRow("Double Tap", settings.gestureDoubleTap) { onCycleGesture("double", it) }
                    GestureRow("Swipe Left", settings.gestureSwipeLeft) { onCycleGesture("left", it) }
                    GestureRow("Swipe Right", settings.gestureSwipeRight) { onCycleGesture("right", it) }
                }
            }

            // 5. Privacy & Hidden Space
            item(key = "privacy") {
                SectionCard("Privacy & Hidden Space") {
                    SlateGlassPill(
                        modifier = Modifier.clickable { onOpenHiddenSpace() },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = tokens.primary)
                            Text(
                                text = "Hidden Apps (${hiddenApps.size}) • Biometric Guard",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.onSurface,
                            )
                        }
                    }
                    if (hiddenApps.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        hiddenApps.forEach { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(app.displayLabel, style = MaterialTheme.typography.bodyMedium, color = tokens.onSurface)
                                Text(
                                    text = "Unhide",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.primary,
                                    modifier = Modifier.clickable { onUnhideApp(app) },
                                )
                            }
                        }
                    }
                }
            }

            // 6. System Integrations & Backup
            item(key = "integrations_backup") {
                SectionCard("Integrations & Backup") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            OptionChip("Notification Badges", false) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            }
                        }
                        item {
                            OptionChip("Accessibility Lock", false) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            }
                        }
                        item {
                            OptionChip("Usage Access", false) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OptionChip("Export .slate Backup", true) { onExportBackup() }
                        OptionChip("Import .slate Backup", false) { onImportBackup() }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = tokens.onSurface,
            )
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@Composable
private fun OptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    SlateGlassPill(
        containerColor = if (selected) tokens.primary else tokens.surfaceElevated,
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) tokens.onPrimary else tokens.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun GestureRow(
    triggerLabel: String,
    current: GestureAction,
    onCycle: (GestureAction) -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                val all = GestureAction.entries
                val next = all[(all.indexOf(current) + 1) % all.size]
                onCycle(next)
            }
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(triggerLabel, style = MaterialTheme.typography.bodyMedium, color = tokens.onSurface)
        Text(
            text = current.name.lowercase().replace('_', ' '),
            style = MaterialTheme.typography.labelMedium,
            color = tokens.primary,
        )
    }
}
