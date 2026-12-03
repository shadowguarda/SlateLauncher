package com.slate.launcher.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.slate.launcher.core.model.CoverFolder
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.GestureAction
import com.slate.launcher.core.model.HomeLayoutMode
import com.slate.launcher.core.model.NotificationBadge
import com.slate.launcher.core.model.SystemReadoutSnapshot
import com.slate.launcher.core.ui.components.SlateGlassCard
import com.slate.launcher.core.ui.components.SlateGlassPill
import com.slate.launcher.core.ui.components.rememberSlateHaptics
import com.slate.launcher.core.ui.icons.SlateAppIcon
import com.slate.launcher.core.ui.theme.LocalAmbientTokens
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun HomeCanvas(
    apps: List<AppItem>,
    settings: LauncherSettings,
    readout: SystemReadoutSnapshot,
    badges: Map<String, NotificationBadge>,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onLaunchApp: (AppItem) -> Unit,
    onTriggerGesture: (GestureAction) -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWidgets: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    val haptics = rememberSlateHaptics(settings.hapticFeedbackEnabled)

    val favoriteApps by remember(apps, settings.favoriteAppKeys) {
        derivedStateOf {
            if (settings.favoriteAppKeys.isNotEmpty()) {
                val map = apps.associateBy { it.componentKey }
                settings.favoriteAppKeys.mapNotNull { map[it] }
            } else {
                apps.sortedByDescending { it.launchCount }.take(10)
            }
        }
    }

    val dockApps by remember(apps, settings.dockAppKeys) {
        derivedStateOf {
            if (settings.dockAppKeys.isNotEmpty()) {
                val map = apps.associateBy { it.componentKey }
                settings.dockAppKeys.mapNotNull { map[it] }.take(5)
            } else {
                apps.take(4)
            }
        }
    }

    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var openFolder by remember { mutableStateOf<CoverFolder?>(null) }
    var quickBallExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .pointerInput(settings.gestureDoubleTap) {
                detectTapGestures(
                    onDoubleTap = {
                        haptics.gesture()
                        onTriggerGesture(settings.gestureDoubleTap)
                    },
                    onLongPress = {
                        haptics.longPress()
                        onOpenSettings()
                    },
                )
            }
            .pointerInput(
                settings.gestureSwipeUp,
                settings.gestureSwipeDown,
                settings.gestureSwipeLeft,
                settings.gestureSwipeRight,
            ) {
                detectDragGestures(
                    onDragStart = {
                        dragX = 0f
                        dragY = 0f
                    },
                    onDrag = { _, dragAmount ->
                        dragX += dragAmount.x
                        dragY += dragAmount.y
                    },
                    onDragEnd = {
                        val threshold = 110f
                        if (kotlin.math.abs(dragY) > kotlin.math.abs(dragX)) {
                            if (dragY < -threshold) {
                                haptics.gesture()
                                onTriggerGesture(settings.gestureSwipeUp)
                            } else if (dragY > threshold) {
                                haptics.gesture()
                                onTriggerGesture(settings.gestureSwipeDown)
                            }
                        } else {
                            if (dragX < -threshold) {
                                haptics.gesture()
                                onTriggerGesture(settings.gestureSwipeLeft)
                            } else if (dragX > threshold) {
                                haptics.gesture()
                                onTriggerGesture(settings.gestureSwipeRight)
                            }
                        }
                    },
                )
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            AtAGlanceHeader(
                readout = readout,
                isDefaultHome = isDefaultHome,
                onRequestDefaultHome = onRequestDefaultHome,
                onOpenSettings = onOpenSettings,
            )

            if (settings.showSysReadout) {
                Spacer(modifier = Modifier.height(10.dp))
                SysReadoutStrip(readout = readout)
            }

            if (settings.coverFolders.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                val appMap = remember(apps) { apps.associateBy { it.componentKey } }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(settings.coverFolders, key = { it.id }) { folder ->
                        SlateGlassPill(
                            modifier = Modifier.pointerInput(folder.id) {
                                detectTapGestures(
                                    onTap = {
                                        haptics.tap()
                                        val primary = appMap[folder.primaryAppKey]
                                        if (primary != null) onLaunchApp(primary)
                                        else openFolder = folder
                                    },
                                    onLongPress = {
                                        haptics.longPress()
                                        openFolder = folder
                                    },
                                )
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.FolderOpen, null, tint = tokens.primary, modifier = Modifier.size(16.dp))
                                Text(folder.title, style = MaterialTheme.typography.labelMedium, color = tokens.onSurface)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (settings.homeLayoutMode) {
                    HomeLayoutMode.GRID -> {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(settings.gridColumns),
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                        ) {
                            items(favoriteApps, key = { it.componentKey }) { app ->
                                HomeAppTile(
                                    app = app,
                                    settings = settings,
                                    badgeCount = badges[app.packageName]?.count ?: 0,
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onOpenWidgets() },
                                )
                            }
                        }
                    }

                    HomeLayoutMode.SMART_ARCH -> {
                        SmartArchCanvas(
                            apps = favoriteApps.take(8),
                            settings = settings,
                            badges = badges,
                            onLaunchApp = onLaunchApp,
                        )
                    }

                    HomeLayoutMode.FOCUS_LIST -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 8.dp),
                        ) {
                            items(favoriteApps, key = { it.componentKey }) { app ->
                                val badge = badges[app.packageName]
                                SlateGlassCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            haptics.tap()
                                            onLaunchApp(app)
                                        },
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    ) {
                                        SlateAppIcon(
                                            app = app,
                                            size = 40.dp,
                                            iconShape = settings.iconShape,
                                            iconPackPackage = settings.activeIconPackPackage,
                                            themedMonochrome = settings.themedIconsEnabled,
                                            badgeCount = if (settings.showNotificationBadges) badge?.count ?: 0 else 0,
                                            hapticsEnabled = settings.hapticFeedbackEnabled,
                                            onClick = { onLaunchApp(app) },
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = app.displayLabel,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = tokens.onSurface,
                                            )
                                            if (settings.showInlineNotifications && badge?.latestTitle != null) {
                                                Text(
                                                    text = "${badge.latestTitle}: ${badge.latestText.orEmpty()}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = tokens.primary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (settings.showDock) {
                Spacer(modifier = Modifier.height(8.dp))
                SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        dockApps.forEach { app ->
                            SlateAppIcon(
                                app = app,
                                size = 48.dp,
                                iconShape = settings.iconShape,
                                iconPackPackage = settings.activeIconPackPackage,
                                themedMonochrome = settings.themedIconsEnabled,
                                badgeCount = if (settings.showNotificationBadges) {
                                    badges[app.packageName]?.count ?: 0
                                } else {
                                    0
                                },
                                hapticsEnabled = settings.hapticFeedbackEnabled,
                                onClick = { onLaunchApp(app) },
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Action Pill Bar (Search, Drawer, Widgets, Settings)
            SlateGlassPill(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        haptics.tap()
                        onOpenDrawer()
                    }) {
                        Icon(Icons.Rounded.Apps, "App Drawer", tint = tokens.primary)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                haptics.tap()
                                onOpenSearch()
                            }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = tokens.onSurfaceMuted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Omni-Search",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.onSurfaceMuted,
                        )
                    }
                    IconButton(onClick = {
                        haptics.tap()
                        onOpenWidgets()
                    }) {
                        Icon(Icons.Rounded.Widgets, "Widgets", tint = tokens.onSurface)
                    }
                    IconButton(onClick = {
                        haptics.tap()
                        onOpenSettings()
                    }) {
                        Icon(Icons.Rounded.Settings, "Settings", tint = tokens.onSurface)
                    }
                }
            }
        }

        // XGesture-inspired Floating Reachability Quick-Action Ball
        if (settings.showQuickBall) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 2.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AnimatedVisibility(visible = quickBallExpanded) {
                    SlateGlassCard {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            IconButton(onClick = { quickBallExpanded = false; onOpenSearch() }) {
                                Icon(Icons.Rounded.Search, "Search", tint = tokens.primary)
                            }
                            IconButton(onClick = { quickBallExpanded = false; onOpenDrawer() }) {
                                Icon(Icons.Rounded.Apps, "Drawer", tint = tokens.onSurface)
                            }
                            IconButton(onClick = { quickBallExpanded = false; onOpenWidgets() }) {
                                Icon(Icons.Rounded.Widgets, "Widgets", tint = tokens.onSurface)
                            }
                            IconButton(onClick = {
                                quickBallExpanded = false
                                onTriggerGesture(GestureAction.LOCK_SCREEN)
                            }) {
                                Icon(Icons.Rounded.Lock, "Lock", tint = tokens.onSurface)
                            }
                        }
                    }
                }
                SlateGlassPill(
                    containerColor = tokens.primary,
                    modifier = Modifier.clickable {
                        haptics.snap()
                        quickBallExpanded = !quickBallExpanded
                    },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = "Quick Ball",
                        tint = tokens.onPrimary,
                        modifier = Modifier.padding(11.dp),
                    )
                }
            }
        }
    }

    openFolder?.let { folder ->
        val appMap = remember(apps) { apps.associateBy { it.componentKey } }
        val folderApps = folder.appKeys.mapNotNull { appMap[it] }
        AlertDialog(
            onDismissRequest = { openFolder = null },
            title = { Text(folder.title) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(folderApps, key = { it.componentKey }) { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onLaunchApp(app)
                                    openFolder = null
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            SlateAppIcon(
                                app = app,
                                size = 38.dp,
                                iconShape = settings.iconShape,
                                iconPackPackage = settings.activeIconPackPackage,
                                themedMonochrome = settings.themedIconsEnabled,
                                onClick = {
                                    onLaunchApp(app)
                                    openFolder = null
                                },
                            )
                            Text(app.displayLabel, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { openFolder = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun AtAGlanceHeader(
    readout: SystemReadoutSnapshot,
    isDefaultHome: Boolean,
    onRequestDefaultHome: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }

    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.clickable { onOpenSettings() }) {
            Text(
                text = timeText,
                style = MaterialTheme.typography.displayLarge,
                color = tokens.onSurface,
                fontWeight = FontWeight.Light,
            )
            Text(
                text = "$dateText • ${readout.batteryPercent}%${if (readout.isCharging) " ⚡" else ""}",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.onSurfaceMuted,
            )
        }

        if (!isDefaultHome) {
            SlateGlassPill(
                containerColor = tokens.primary,
                modifier = Modifier.clickable { onRequestDefaultHome() },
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
    }
}

@Composable
private fun SysReadoutStrip(readout: SystemReadoutSnapshot) {
    val tokens = LocalAmbientTokens.current
    SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "RAM ${readout.ramUsedMb}/${readout.ramTotalMb}M",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = tokens.primary,
            )
            Text(
                text = "FREE ${"%.1f".format(readout.storageFreeGb)}G",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = tokens.onSurface,
            )
            Text(
                text = "${"%.1f".format(readout.batteryTempC)}°C • ${readout.networkLabel}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                color = tokens.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun HomeAppTile(
    app: AppItem,
    settings: LauncherSettings,
    badgeCount: Int,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
) {
    val tokens = LocalAmbientTokens.current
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
            badgeCount = if (settings.showNotificationBadges) badgeCount else 0,
            hapticsEnabled = settings.hapticFeedbackEnabled,
            onClick = onClick,
            onLongClick = onLongClick,
        )
        Spacer(modifier = Modifier.height(5.dp))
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

@Composable
private fun SmartArchCanvas(
    apps: List<AppItem>,
    settings: LauncherSettings,
    badges: Map<String, NotificationBadge>,
    onLaunchApp: (AppItem) -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val count = apps.size.coerceAtLeast(1)
        apps.forEachIndexed { index, app ->
            val fraction = if (count == 1) 0.5f else index.toFloat() / (count - 1).toFloat()
            val angleRad = PI * (0.15 + 0.70 * fraction)
            val radiusPx = 310f
            val dx = (cos(angleRad) * radiusPx).roundToInt()
            val dy = (-sin(angleRad) * radiusPx * 0.72f).roundToInt() - 80

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.offset { IntOffset(-dx, dy) },
            ) {
                SlateAppIcon(
                    app = app,
                    size = 52.dp,
                    iconShape = settings.iconShape,
                    iconPackPackage = settings.activeIconPackPackage,
                    themedMonochrome = settings.themedIconsEnabled,
                    badgeCount = if (settings.showNotificationBadges) badges[app.packageName]?.count ?: 0 else 0,
                    hapticsEnabled = settings.hapticFeedbackEnabled,
                    onClick = { onLaunchApp(app) },
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurface,
                    maxLines = 1,
                )
            }
        }
    }
}
