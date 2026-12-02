package com.slate.launcher

import android.graphics.Rect
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.slate.launcher.core.data.prefs.LauncherSettings
import com.slate.launcher.core.data.prefs.SlatePreferences
import com.slate.launcher.core.data.repository.AppRepository
import com.slate.launcher.core.model.AppItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SlateRootViewModel @Inject constructor(
    private val appRepository: AppRepository,
    preferences: SlatePreferences,
) : ViewModel() {

    val visibleApps: StateFlow<List<AppItem>> = appRepository.visibleApps

    val settings: StateFlow<LauncherSettings> = preferences.settings
        .stateIn(viewModelScope, SharingStarted.Eagerly, LauncherSettings())

    fun launchApp(app: AppItem, sourceBounds: Rect? = null) {
        viewModelScope.launch {
            appRepository.launchApp(app, sourceBounds)
        }
    }

    fun refreshApps() {
        viewModelScope.launch {
            appRepository.refreshApps()
        }
    }
}
