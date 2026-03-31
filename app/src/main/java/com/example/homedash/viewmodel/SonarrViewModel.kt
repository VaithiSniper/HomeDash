package com.example.homedash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.homedash.data.model.ServerConfig
import com.example.homedash.data.model.SonarrQualityProfile
import com.example.homedash.data.model.SonarrRootFolder
import com.example.homedash.data.model.SonarrSeries
import com.example.homedash.data.model.SonarrSeriesLookup
import com.example.homedash.data.model.UiState
import com.example.homedash.data.repository.SonarrRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SonarrViewModel(
    private val repository: SonarrRepository
) : ViewModel() {

    private val _seriesState = MutableStateFlow<UiState<List<SonarrSeries>>>(UiState.Empty)
    val seriesState: StateFlow<UiState<List<SonarrSeries>>> = _seriesState.asStateFlow()

    private val _searchResults = MutableStateFlow<UiState<List<SonarrSeriesLookup>>>(UiState.Empty)
    val searchResults: StateFlow<UiState<List<SonarrSeriesLookup>>> = _searchResults.asStateFlow()

    private val _selectedServer = MutableStateFlow<ServerConfig?>(null)
    val selectedServer: StateFlow<ServerConfig?> = _selectedServer.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _rootFolders = MutableStateFlow<List<SonarrRootFolder>>(emptyList())
    val rootFolders: StateFlow<List<SonarrRootFolder>> = _rootFolders.asStateFlow()

    private val _qualityProfiles = MutableStateFlow<List<SonarrQualityProfile>>(emptyList())
    val qualityProfiles: StateFlow<List<SonarrQualityProfile>> = _qualityProfiles.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchMode = MutableStateFlow(false)
    val isSearchMode: StateFlow<Boolean> = _isSearchMode.asStateFlow()

    fun connectToServer(server: ServerConfig) {
        _selectedServer.value = server
        _seriesState.value = UiState.Loading
        repository.connect(server)

        viewModelScope.launch {
            val result = repository.testConnection()
            result.fold(
                onSuccess = {
                    loadConfig()
                    refreshSeries()
                },
                onFailure = { error ->
                    _seriesState.value = UiState.Error(error.message ?: "Connection failed")
                }
            )
        }
    }

    private suspend fun loadConfig() {
        repository.getRootFolders().onSuccess { _rootFolders.value = it }
        repository.getQualityProfiles().onSuccess { _qualityProfiles.value = it }
    }

    fun refreshSeries() {
        if (!repository.isConnected()) {
            _seriesState.value = UiState.Error("Not connected to Sonarr")
            return
        }
        viewModelScope.launch {
            if (_seriesState.value is UiState.Empty || _seriesState.value is UiState.Error) {
                _seriesState.value = UiState.Loading
            }
            val result = repository.getSeries()
            result.fold(
                onSuccess = { series ->
                    _seriesState.value = if (series.isEmpty()) UiState.Empty
                    else UiState.Success(series.sortedBy { it.title })
                },
                onFailure = { error ->
                    _seriesState.value = UiState.Error(error.message ?: "Failed to load series")
                }
            )
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun enterSearchMode() {
        _isSearchMode.value = true
        _searchResults.value = UiState.Empty
    }

    fun exitSearchMode() {
        _isSearchMode.value = false
        _searchQuery.value = ""
        _searchResults.value = UiState.Empty
    }

    fun searchSeries() {
        val query = _searchQuery.value.trim()
        if (query.isBlank()) return

        _searchResults.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.searchSeries(query)
            result.fold(
                onSuccess = { results ->
                    _searchResults.value = if (results.isEmpty()) UiState.Empty
                    else UiState.Success(results)
                },
                onFailure = { error ->
                    _searchResults.value = UiState.Error(error.message ?: "Search failed")
                }
            )
        }
    }

    fun addSeries(lookup: SonarrSeriesLookup) {
        val rootFolder = _rootFolders.value.firstOrNull()?.path ?: return
        val profileId = _qualityProfiles.value.firstOrNull()?.id ?: return

        viewModelScope.launch {
            val result = repository.addSeries(lookup, profileId, rootFolder)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "${lookup.title} added to Sonarr"
                    refreshSeries()
                },
                onFailure = { error ->
                    _actionMessage.value = error.message ?: "Failed to add series"
                }
            )
        }
    }

    fun deleteSeries(series: SonarrSeries) {
        viewModelScope.launch {
            val result = repository.deleteSeries(series.id)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "${series.title} removed"
                    refreshSeries()
                },
                onFailure = { error ->
                    _actionMessage.value = error.message ?: "Failed to delete series"
                }
            )
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun disconnect() {
        repository.disconnect()
        _selectedServer.value = null
        _seriesState.value = UiState.Empty
        _searchResults.value = UiState.Empty
        _rootFolders.value = emptyList()
        _qualityProfiles.value = emptyList()
    }

    companion object {
        fun provideFactory(repository: SonarrRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SonarrViewModel(repository) as T
                }
            }
        }
    }
}

