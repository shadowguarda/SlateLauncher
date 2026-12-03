package com.slate.launcher.feature.search

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shop
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.AppShortcutItem
import com.slate.launcher.core.ui.components.SlateGlassCard
import com.slate.launcher.core.ui.components.SlateGlassPill
import com.slate.launcher.core.ui.icons.SlateAppIcon
import com.slate.launcher.core.ui.theme.LocalAmbientTokens

@Composable
fun OmniSearchSheet(
    apps: List<AppItem>,
    settings: LauncherSettings,
    onLaunchApp: (AppItem) -> Unit,
    onLoadShortcuts: suspend (AppItem) -> List<AppShortcutItem>,
    onLaunchShortcut: (AppShortcutItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val tokens = LocalAmbientTokens.current
    val clipboard = LocalClipboardManager.current
    val focusRequester = remember { FocusRequester() }

    var query by remember { mutableStateOf("") }
    var shortcuts by remember { mutableStateOf<List<AppShortcutItem>>(emptyList()) }
    var contacts by remember { mutableStateOf<List<ContactSearchMatch>>(emptyList()) }
    var hasContactsPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val contactsPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasContactsPermission = granted
    }

    val filteredApps by remember(apps, query) {
        derivedStateOf {
            val q = query.trim().lowercase()
            if (q.isEmpty()) {
                apps.sortedByDescending { it.launchCount }.take(12)
            } else {
                apps.filter { app ->
                    val label = app.displayLabel.lowercase()
                    label.contains(q) || initialsMatch(label, q)
                }
            }
        }
    }

    val mathResult by remember(query) {
        derivedStateOf { MathEvaluator.evaluate(query) }
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    LaunchedEffect(filteredApps) {
        val top = filteredApps.firstOrNull()
        shortcuts = if (top != null && query.isNotBlank()) {
            onLoadShortcuts(top).take(4)
        } else {
            emptyList()
        }
        contacts = if (hasContactsPermission && query.trim().length >= 2) {
            queryContacts(context, query.trim())
        } else {
            emptyList()
        }
        if (settings.autoLaunchSingleSearchMatch && query.length >= 2 && filteredApps.size == 1 && mathResult == null) {
            onLaunchApp(filteredApps.first())
            onDismiss()
        }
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
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = tokens.primary,
                )
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(color = tokens.onSurface),
                    cursorBrush = SolidColor(tokens.primary),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                text = "Search apps, shortcuts, 245*1.15, 10 km to mi…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                        inner()
                    },
                )
                IconButton(onClick = {
                    if (query.isNotEmpty()) query = "" else onDismiss()
                }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = tokens.onSurfaceMuted,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 24.dp),
        ) {
            mathResult?.let { math ->
                item(key = "math_result") {
                    SlateGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                clipboard.setText(AnnotatedString(math.result))
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Calculate,
                                contentDescription = null,
                                tint = tokens.primary,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "= ${math.result}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = tokens.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = math.unitNote ?: "Tap to copy result",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.onSurfaceMuted,
                                )
                            }
                        }
                    }
                }
            }

            if (shortcuts.isNotEmpty()) {
                item(key = "shortcuts_row") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(shortcuts, key = { "${it.packageName}:${it.id}" }) { sc ->
                            SlateGlassPill(
                                modifier = Modifier.clickable {
                                    onLaunchShortcut(sc)
                                    onDismiss()
                                },
                            ) {
                                Text(
                                    text = sc.shortLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = tokens.primary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }
            }

            items(filteredApps, key = { it.componentKey }) { app ->
                SlateGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLaunchApp(app)
                            onDismiss()
                        },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = app.displayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = tokens.onSurface,
                            )
                            Text(
                                text = app.effectiveCategoryName,
                                style = MaterialTheme.typography.labelSmall,
                                color = tokens.onSurfaceMuted,
                            )
                        }
                    }
                }
            }

            if (contacts.isNotEmpty()) {
                items(contacts, key = { "contact:${it.name}:${it.phone}" }) { contact ->
                    SlateGlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contact.phone}"))
                                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                runCatching { context.startActivity(dial) }
                            },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(Icons.Rounded.Person, null, tint = tokens.primary)
                            Column(modifier = Modifier.weight(1f)) {
                                Text(contact.name, style = MaterialTheme.typography.titleMedium, color = tokens.onSurface)
                                Text(contact.phone, style = MaterialTheme.typography.labelSmall, color = tokens.onSurfaceMuted)
                            }
                            Icon(Icons.Rounded.Call, null, tint = tokens.primary)
                        }
                    }
                }
            } else if (!hasContactsPermission && query.trim().length >= 2) {
                item(key = "contacts_perm_hint") {
                    SlateGlassPill(
                        modifier = Modifier.clickable {
                            contactsPermLauncher.launch(Manifest.permission.READ_CONTACTS)
                        },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Person, null, tint = tokens.primary)
                            Text(
                                text = "Enable Contacts Search",
                                style = MaterialTheme.typography.labelMedium,
                                color = tokens.onSurface,
                            )
                        }
                    }
                }
            }

            if (query.isNotBlank()) {
                item(key = "web_fallbacks") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SlateGlassPill(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("https://www.google.com/search?q=${Uri.encode(query)}"),
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(intent) }
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Public, null, tint = tokens.primary)
                                Text("Search Web", style = MaterialTheme.typography.labelMedium, color = tokens.onSurface)
                            }
                        }
                        SlateGlassPill(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse("market://search?q=${Uri.encode(query)}"),
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    runCatching { context.startActivity(intent) }
                                },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Rounded.Shop, null, tint = tokens.primary)
                                Text("Play Store", style = MaterialTheme.typography.labelMedium, color = tokens.onSurface)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun initialsMatch(label: String, query: String): Boolean {
    val initials = label.split(' ', '-', '_')
        .filter { it.isNotEmpty() }
        .map { it.first() }
        .joinToString("")
    return initials.startsWith(query)
}

private data class ContactSearchMatch(
    val name: String,
    val phone: String,
)

private suspend fun queryContacts(context: Context, query: String): List<ContactSearchMatch> =
    withContext(Dispatchers.IO) {
        val results = mutableListOf<ContactSearchMatch>()
        runCatching {
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER,
            )
            val selection = "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?"
            val args = arrayOf("%$query%")
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                selection,
                args,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC",
            )?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val phoneIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext() && results.size < 4) {
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    val phone = if (phoneIdx >= 0) cursor.getString(phoneIdx) else null
                    if (!name.isNullOrBlank() && !phone.isNullOrBlank()) {
                        results.add(ContactSearchMatch(name, phone))
                    }
                }
            }
        }
        results
    }
