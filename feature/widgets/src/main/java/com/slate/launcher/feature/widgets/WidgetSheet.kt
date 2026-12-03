package com.slate.launcher.feature.widgets

import android.appwidget.AppWidgetProviderInfo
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.slate.launcher.core.ui.components.SlateGlassCard
import com.slate.launcher.core.ui.components.SlateGlassPill
import com.slate.launcher.core.ui.theme.LocalAmbientTokens

@Composable
fun WidgetSheet(
    widgetController: SlateWidgetController,
    boundWidgetIds: List<Int>,
    onRequestAddWidget: (AppWidgetProviderInfo) -> Unit,
    onRemoveWidget: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val tokens = LocalAmbientTokens.current
    var showPicker by remember { mutableStateOf(false) }
    val providers = remember(showPicker) {
        if (showPicker) widgetController.getInstalledProviders() else emptyList()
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
                    text = if (showPicker) "Pick a Widget" else "Widget Stack (${boundWidgetIds.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = tokens.onSurface,
                )
                Row {
                    IconButton(onClick = { showPicker = !showPicker }) {
                        Icon(
                            imageVector = if (showPicker) Icons.Rounded.Close else Icons.Rounded.Add,
                            contentDescription = "Add Widget",
                            tint = tokens.primary,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, "Close", tint = tokens.onSurfaceMuted)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (showPicker) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(providers, key = { it.provider.flattenToString() }) { info ->
                    SlateGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onRequestAddWidget(info)
                                showPicker = false
                            },
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = info.loadLabel(context.packageManager),
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.onSurface,
                            )
                            Text(
                                text = "${info.provider.packageName} • ${info.minWidth}x${info.minHeight}dp",
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                    }
                }
            }
        } else if (boundWidgetIds.isEmpty()) {
            SlateGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "No widgets added yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = tokens.onSurface,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap + to stack Android widgets in this expandable sheet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.onSurfaceMuted,
                    )
                }
            }
        } else {
            val pagerState = rememberPagerState(pageCount = { boundWidgetIds.size })
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth().height(260.dp),
                pageSpacing = 12.dp,
            ) { page ->
                val widgetId = boundWidgetIds[page]
                SlateGlassCard(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                        AndroidView(
                            factory = { ctx ->
                                widgetController.createHostView(ctx, widgetId)
                                    ?: android.widget.FrameLayout(ctx)
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                        IconButton(
                            onClick = { onRemoveWidget(widgetId) },
                            modifier = Modifier.align(Alignment.TopEnd),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, "Remove", tint = tokens.onSurfaceMuted)
                        }
                    }
                }
            }
        }
    }
}
