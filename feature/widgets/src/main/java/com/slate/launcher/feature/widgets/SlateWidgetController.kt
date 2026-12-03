package com.slate.launcher.feature.widgets

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.content.Intent
import android.os.Bundle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SlateWidgetController @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val appWidgetManager = AppWidgetManager.getInstance(context)
    private val appWidgetHost = AppWidgetHost(context, HOST_ID)

    private val _boundWidgetIds = MutableStateFlow<List<Int>>(emptyList())
    val boundWidgetIds: StateFlow<List<Int>> = _boundWidgetIds.asStateFlow()

    fun startListening() {
        runCatching {
            appWidgetHost.startListening()
            refreshBoundWidgets()
        }
    }

    fun stopListening() {
        runCatching { appWidgetHost.stopListening() }
    }

    fun refreshBoundWidgets() {
        val ids = runCatching {
            appWidgetHost.appWidgetIds.toList()
        }.getOrDefault(emptyList())
        _boundWidgetIds.value = ids
    }

    fun getInstalledProviders(): List<AppWidgetProviderInfo> {
        return runCatching {
            appWidgetManager.installedProviders.sortedBy {
                it.loadLabel(context.packageManager).lowercase()
            }
        }.getOrDefault(emptyList())
    }

    fun findProvidersForPackage(packageName: String): List<AppWidgetProviderInfo> {
        return getInstalledProviders().filter { it.provider.packageName == packageName }
    }

    fun allocateWidgetId(): Int = appWidgetHost.allocateAppWidgetId()

    fun deleteWidgetId(appWidgetId: Int) {
        appWidgetHost.deleteAppWidgetId(appWidgetId)
        refreshBoundWidgets()
    }

    fun tryBindWidget(appWidgetId: Int, info: AppWidgetProviderInfo): Boolean {
        val bound = runCatching {
            appWidgetManager.bindAppWidgetIdIfAllowed(appWidgetId, info.profile, info.provider, Bundle.EMPTY)
        }.getOrDefault(false)
        if (bound) refreshBoundWidgets()
        return bound
    }

    fun createBindIntent(appWidgetId: Int, info: AppWidgetProviderInfo): Intent {
        return Intent(AppWidgetManager.ACTION_APPWIDGET_BIND).apply {
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile)
        }
    }

    fun getAppWidgetInfo(appWidgetId: Int): AppWidgetProviderInfo? {
        return appWidgetManager.getAppWidgetInfo(appWidgetId)
    }

    fun createHostView(hostContext: Context, appWidgetId: Int): AppWidgetHostView? {
        val info = getAppWidgetInfo(appWidgetId) ?: return null
        return runCatching {
            appWidgetHost.createView(hostContext, appWidgetId, info).apply {
                setAppWidget(appWidgetId, info)
            }
        }.getOrNull()
    }

    companion object {
        private const val HOST_ID = 0x534C4154
    }
}
