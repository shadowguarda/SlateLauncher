package com.slate.launcher.core.data.repository

import android.content.ComponentName
import android.content.Context
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.os.UserHandle
import android.os.UserManager
import com.slate.launcher.core.data.categorizer.AppCategorizer
import com.slate.launcher.core.data.db.AppDao
import com.slate.launcher.core.data.db.AppEntity
import com.slate.launcher.core.model.AppItem
import com.slate.launcher.core.model.AppShortcutItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appDao: AppDao,
    private val categorizer: AppCategorizer,
) : AppRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val userManager = context.getSystemService(Context.USER_SERVICE) as UserManager
    private val packageManager = context.packageManager
    private val myUserHandle = Process.myUserHandle()

    override val allApps: StateFlow<List<AppItem>> = appDao.observeAllApps()
        .map { entities -> entities.map { it.toDomain() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    override val visibleApps: StateFlow<List<AppItem>> = allApps
        .map { apps -> apps.filterNot { it.isHidden } }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    private val launcherCallback = object : LauncherApps.Callback() {
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            scope.launch { refreshApps() }
        }

        override fun onPackageAdded(packageName: String, user: UserHandle) {
            scope.launch { refreshApps() }
        }

        override fun onPackageChanged(packageName: String, user: UserHandle) {
            scope.launch { refreshApps() }
        }

        override fun onPackagesAvailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) {
            scope.launch { refreshApps() }
        }

        override fun onPackagesUnavailable(
            packageNames: Array<out String>,
            user: UserHandle,
            replacing: Boolean,
        ) {
            scope.launch { refreshApps() }
        }
    }

    init {
        runCatching {
            launcherApps.registerCallback(launcherCallback, Handler(Looper.getMainLooper()))
        }
        scope.launch { refreshApps() }
    }

    override suspend fun refreshApps() = withContext(Dispatchers.IO) {
        val discovered = mutableListOf<AppEntity>()
        val profiles = runCatching { userManager.userProfiles }.getOrDefault(listOf(myUserHandle))

        for (profile in profiles) {
            val serial = userManager.getSerialNumberForUser(profile)
            val isWork = profile != myUserHandle
            val activities: List<LauncherActivityInfo> = runCatching {
                launcherApps.getActivityList(null, profile)
            }.getOrDefault(emptyList())

            for (info in activities) {
                val component = info.componentName
                // Skip Slate itself from appearing as a redundant drawer icon
                if (component.packageName == context.packageName) continue

                val label = info.label?.toString()?.takeIf { it.isNotBlank() }
                    ?: component.packageName
                val appInfo = info.applicationInfo
                val pkgInfo = runCatching {
                    packageManager.getPackageInfo(component.packageName, 0)
                }.getOrNull()

                val category = categorizer.classify(
                    packageName = component.packageName,
                    label = label,
                    appInfo = appInfo,
                )

                val item = AppItem(
                    packageName = component.packageName,
                    className = component.className,
                    userSerialNumber = serial,
                    isWorkProfile = isWork,
                    label = label,
                    category = category,
                    installTime = pkgInfo?.firstInstallTime ?: 0L,
                    lastUpdatedTime = pkgInfo?.lastUpdateTime ?: 0L,
                )
                discovered.add(AppEntity.fromDomain(item))
            }
        }

        appDao.syncDiscoveredApps(discovered)
    }

    override suspend fun launchApp(app: AppItem, sourceBounds: Rect?): Boolean {
        val userHandle = userManager.getUserForSerialNumber(app.userSerialNumber) ?: myUserHandle
        val component = ComponentName(app.packageName, app.className)
        val launched = runCatching {
            launcherApps.startMainActivity(component, userHandle, sourceBounds, null)
            true
        }.getOrElse {
            // Fallback to PackageManager launch intent for primary profile
            runCatching {
                val intent = packageManager.getLaunchIntentForPackage(app.packageName)
                    ?: return@getOrElse false
                intent.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            }.getOrDefault(false)
        }

        if (launched) {
            withContext(Dispatchers.IO) {
                appDao.recordLaunch(app.componentKey, System.currentTimeMillis())
            }
        }
        return launched
    }

    override suspend fun getAppShortcuts(app: AppItem): List<AppShortcutItem> = withContext(Dispatchers.IO) {
        val userHandle = userManager.getUserForSerialNumber(app.userSerialNumber) ?: myUserHandle
        val query = LauncherApps.ShortcutQuery().apply {
            setPackage(app.packageName)
            setQueryFlags(
                LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or
                    LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED,
            )
        }
        runCatching {
            launcherApps.getShortcuts(query, userHandle)?.map { shortcut ->
                AppShortcutItem(
                    id = shortcut.id,
                    packageName = shortcut.`package`,
                    userSerialNumber = app.userSerialNumber,
                    shortLabel = shortcut.shortLabel?.toString() ?: shortcut.id,
                    longLabel = shortcut.longLabel?.toString()
                        ?: shortcut.shortLabel?.toString()
                        ?: shortcut.id,
                )
            } ?: emptyList()
        }.getOrDefault(emptyList())
    }

    override suspend fun launchShortcut(shortcut: AppShortcutItem, sourceBounds: Rect?): Boolean {
        val userHandle = userManager.getUserForSerialNumber(shortcut.userSerialNumber) ?: myUserHandle
        return runCatching {
            launcherApps.startShortcut(
                shortcut.packageName,
                shortcut.id,
                sourceBounds,
                null,
                userHandle,
            )
            true
        }.getOrDefault(false)
    }

    override suspend fun setAppHidden(componentKey: String, hidden: Boolean) {
        withContext(Dispatchers.IO) {
            appDao.setHidden(componentKey, hidden)
        }
    }

    override suspend fun setAppLocked(componentKey: String, locked: Boolean) {
        withContext(Dispatchers.IO) {
            appDao.setLocked(componentKey, locked)
        }
    }

    override suspend fun setCustomLabel(componentKey: String, label: String?) {
        withContext(Dispatchers.IO) {
            appDao.setCustomLabel(componentKey, label?.takeIf { it.isNotBlank() })
        }
    }

    override suspend fun setCustomCategory(componentKey: String, categoryName: String?) {
        withContext(Dispatchers.IO) {
            appDao.setCustomCategory(componentKey, categoryName?.takeIf { it.isNotBlank() })
        }
    }

    override fun observeCategoryNames(): Flow<List<String>> = visibleApps.map { apps ->
        apps.map { it.effectiveCategoryName }.distinct().sorted()
    }
}
