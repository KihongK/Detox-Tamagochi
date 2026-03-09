package com.detox.tamagotchi.ui.appselector

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.detox.tamagotchi.data.entity.NegativeAppEntity
import com.detox.tamagotchi.data.repository.NegativeAppRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

data class AppInfo(
    val packageName: String,
    val label: String,
    val isSelected: Boolean
)

@HiltViewModel
class AppSelectorViewModel @Inject constructor(
    private val negativeAppRepository: NegativeAppRepository,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _allApps = MutableStateFlow<List<AppInfo>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val filteredApps: StateFlow<List<AppInfo>> = combine(
        _allApps,
        _searchQuery
    ) { apps, query ->
        val filtered = if (query.isBlank()) {
            apps
        } else {
            apps.filter { it.label.contains(query, ignoreCase = true) }
        }
        // Selected (negative) apps at top for easy management, then unselected apps
        val selected = filtered.filter { it.isSelected }.sortedBy { it.label }
        val unselected = filtered.filter { !it.isSelected }.sortedBy { it.label }
        selected + unselected
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val selectedCount: StateFlow<Int> = _allApps
        .combine(_allApps) { apps, _ -> apps.count { it.isSelected } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    init {
        loadApps()
    }

    private fun loadApps() {
        viewModelScope.launch {
            val negativeApps = negativeAppRepository.getAllSync().map { it.packageName }.toSet()
            val installed = withContext(Dispatchers.IO) {
                val pm = context.packageManager
                val ownPackage = context.packageName
                val intent = android.content.Intent(android.content.Intent.ACTION_MAIN).apply {
                    addCategory(android.content.Intent.CATEGORY_LAUNCHER)
                }
                pm.queryIntentActivities(intent, 0)
                    .map { resolveInfo ->
                        val pkgName = resolveInfo.activityInfo.packageName
                        AppInfo(
                            packageName = pkgName,
                            label = resolveInfo.loadLabel(pm).toString(),
                            isSelected = pkgName in negativeApps
                        )
                    }
                    .filter { app ->
                        app.packageName != ownPackage
                    }
                    .distinctBy { it.packageName }
                    .sortedBy { it.label }
            }
            _allApps.value = installed

            negativeAppRepository.getAll().collect { negativeEntities ->
                val negativePackages = negativeEntities.map { it.packageName }.toSet()
                _allApps.value = _allApps.value.map { app ->
                    app.copy(isSelected = app.packageName in negativePackages)
                }
            }
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleApp(packageName: String) {
        viewModelScope.launch {
            val isCurrentlySelected = _allApps.value.find { it.packageName == packageName }?.isSelected ?: false
            if (isCurrentlySelected) {
                // Currently negative → remove from negative list
                negativeAppRepository.delete(packageName)
            } else {
                // Not negative → add to negative list
                val label = _allApps.value.find { it.packageName == packageName }?.label ?: packageName
                negativeAppRepository.insert(NegativeAppEntity(packageName = packageName, appName = label, addedAt = System.currentTimeMillis()))
            }
        }
    }

}
