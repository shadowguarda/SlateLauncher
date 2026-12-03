package com.slate.launcher.feature.drawer

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.slate.launcher.core.model.AppCategory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.CategoryRailPosition
import com.slate.launcher.core.model.NotificationBadge
import com.slate.launcher.core.ui.components.SlateGlassCard
import com.slate.launcher.core.ui.components.SlateGlassPill
import com.slate.launcher.core.ui.components.rememberSlateHaptics
import com.slate.launcher.core.ui.icons.SlateAppIcon
import com.slate.launcher.core.ui.theme.LocalAmbientTokens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartAppDrawer(
    apps: List<AppItem>,
    settings: LauncherSettings,
    badges: Map<String, NotificationBadge>,
    onLaunchApp: (AppItem) -> Unit,
    onPinToFavorites: (AppItem) -> Unit,
    onPinToDock: (AppItem) -> Unit,
    onAddToCoverFolder: (AppItem) -> Unit,
    onHideApp: (AppItem) -> Unit,
    onRenameApp: (AppItem, String?) -> Unit,
    onChangeCategory: (AppItem, String?) -> Unit,
    onOpenSearch: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val tokens = LocalAmbientTokens.current
    val haptics = rememberSlateHaptics(settings.hapticFeedbackEnabled)
    val scope = rememberCoroutineScope()
    val gridState = rememberLazyGridState()

    val categories by remember(apps) {
        derivedStateOf {
            listOf("All") + apps.map { it.effectiveCategoryName }.distinct().sorted()
        }
    }

    var selectedCategory by remember { mutableStateOf("All") }
    var selectedAppForMenu by remember { mutableStateOf<AppItem?>(null) }
    var renamingApp by remember { mutableStateOf<AppItem?>(null) }
    var categoryEditApp by remember { mutableStateOf<AppItem?>(null) }

    val displayedApps by remember(apps, selectedCategory) {
        derivedStateOf {
            if (selectedCategory == "All") apps
            else apps.filter { it.effectiveCategoryName == selectedCategory }
        }
    }

    val alphabetIndex by remember(displayedApps) {
        derivedStateOf {
            val map = LinkedHashMap<Char, Int>()
            displayedApps.forEachIndexed { idx, app ->
                val ch = app.displayLabel.firstOrNull()?.uppercaseChar() ?: '#'
                val key = if (ch in 'A'..'Z') ch else '#'
                if (key !in map) map[key] = idx
            }
            map
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        // Top Search & Close Bar
        SlateGlassPill(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenSearch() }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Search, null, tint = tokens.primary)
                    Text(
                        text = "Search ${apps.size} apps…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onSurfaceMuted,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, "Close Drawer", tint = tokens.onSurfaceMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        val frequentApps = remember(apps) {
            apps.filter { it.launchCount > 0 }
                .sortedByDescending { it.launchCount }
                .take(5)
        }
        if (selectedCategory == "All" && frequentApps.isNotEmpty()) {
            SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(frequentApps, key = { "freq:${it.componentKey}" }) { app ->
                        SlateAppIcon(
                            app = app,
                            size = 42.dp,
                            iconShape = settings.iconShape,
                            iconPackPackage = settings.activeIconPackPackage,
                            themedMonochrome = settings.themedIconsEnabled,
                            hapticsEnabled = settings.hapticFeedbackEnabled,
                            onClick = {
                                onLaunchApp(app)
                                onDismiss()
                            },
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        val railContent: @Composable () -> Unit = {
            CategoryRail(
                categories = categories,
                selected = selectedCategory,
                isHorizontal = settings.categoryRailPosition == CategoryRailPosition.BOTTOM,
                onSelect = {
                    haptics.snap()
                    selectedCategory = it
                    scope.launch { gridState.scrollToItem(0) }
                },
            )
        }

        val gridContent: @Composable (Modifier) -> Unit = { mod ->
            Row(modifier = mod) {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(settings.gridColumns.coerceAtMost(5)),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp, top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(displayedApps, key = { it.componentKey }) { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            SlateAppIcon(
                                app = app,
                                size = 50.dp,
                                iconShape = settings.iconShape,
                                iconPackPackage = settings.activeIconPackPackage,
                                themedMonochrome = settings.themedIconsEnabled,
                                badgeCount = if (settings.showNotificationBadges) {
                                    badges[app.packageName]?.count ?: 0
                                } else {
                                    0
                                },
                                hapticsEnabled = settings.hapticFeedbackEnabled,
                                onClick = {
                                    onLaunchApp(app)
                                    onDismiss()
                                },
                                onLongClick = { selectedAppForMenu = app },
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
                }

                // Niagara-inspired alphabetical wave scrubber
                if (selectedCategory == "All" && alphabetIndex.size > 4) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(start = 4.dp, end = 2.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        alphabetIndex.entries.forEach { (letter, index) ->
                            Text(
                                text = letter.toString(),
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.primary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        haptics.tap()
                                        scope.launch { gridState.animateScrollToItem(index) }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
            }
        }

        when (settings.categoryRailPosition) {
            CategoryRailPosition.LEFT -> {
                Row(modifier = Modifier.weight(1f)) {
                    railContent()
                    Spacer(modifier = Modifier.width(8.dp))
                    gridContent(Modifier.weight(1f))
                }
            }
            CategoryRailPosition.RIGHT -> {
                Row(modifier = Modifier.weight(1f)) {
                    gridContent(Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    railContent()
                }
            }
            CategoryRailPosition.BOTTOM -> {
                gridContent(Modifier.weight(1f))
                Spacer(modifier = Modifier.height(8.dp))
                railContent()
            }
        }
    }

    selectedAppForMenu?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedAppForMenu = null },
            containerColor = tokens.surfaceElevated,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onSurface,
                )
                Text(
                    text = "${app.effectiveCategoryName} • ${app.packageName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = tokens.onSurfaceMuted,
                )
                Spacer(modifier = Modifier.height(4.dp))
                DrawerMenuAction(Icons.Rounded.PushPin, "Pin to Home Favorites") {
                    onPinToFavorites(app)
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.PushPin, "Pin to Dock") {
                    onPinToDock(app)
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.PushPin, "Add to Cover Folder") {
                    onAddToCoverFolder(app)
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.Edit, "Rename App") {
                    renamingApp = app
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.Category, "Change Category") {
                    categoryEditApp = app
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.VisibilityOff, "Hide in Hidden Space") {
                    onHideApp(app)
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.Info, "App Info") {
                    val intent = Intent(
                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.parse("package:${app.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(intent) }
                    selectedAppForMenu = null
                }
                DrawerMenuAction(Icons.Rounded.DeleteOutline, "Uninstall") {
                    val intent = Intent(
                        Intent.ACTION_DELETE,
                        Uri.parse("package:${app.packageName}"),
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    runCatching { context.startActivity(intent) }
                    selectedAppForMenu = null
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    renamingApp?.let { app ->
        var text by remember(app.componentKey) { mutableStateOf(app.displayLabel) }
        AlertDialog(
            onDismissRequest = { renamingApp = null },
            title = { Text("Rename ${app.label}") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text("Custom label (blank to reset)") },
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameApp(app, text.trim().takeIf { it.isNotEmpty() && it != app.label })
                    renamingApp = null
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingApp = null }) {
                    Text("Cancel")
                }
            },
        )
    }

    categoryEditApp?.let { app ->
        AlertDialog(
            onDismissRequest = { categoryEditApp = null },
            title = { Text("Category for ${app.displayLabel}") },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(AppCategory.entries) { cat ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onChangeCategory(app, cat.displayName)
                                    categoryEditApp = null
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(cat.displayName, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onChangeCategory(app, null)
                    categoryEditApp = null
                }) {
                    Text("Reset Auto")
                }
            },
        )
    }
}

@Composable
private fun CategoryRail(
    categories: List<String>,
    selected: String,
    isHorizontal: Boolean,
    onSelect: (String) -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    if (isHorizontal) {
        SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(categories, key = { it }) { cat ->
                    CategoryChip(cat, cat == selected, tokens.primary, tokens.onPrimary, tokens.onSurfaceMuted) {
                        onSelect(cat)
                    }
                }
            }
        }
    } else {
        SlateGlassCard(modifier = Modifier.width(104.dp).fillMaxHeight()) {
            LazyColumn(
                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(categories, key = { it }) { cat ->
                    CategoryChip(cat, cat == selected, tokens.primary, tokens.onPrimary, tokens.onSurfaceMuted) {
                        onSelect(cat)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    primaryColor: androidx.compose.ui.graphics.Color,
    onPrimaryColor: androidx.compose.ui.graphics.Color,
    mutedColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) primaryColor else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) onPrimaryColor else mutedColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DrawerMenuAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
) {
    val tokens = LocalAmbientTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, null, tint = tokens.primary)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = tokens.onSurface)
    }
}
