package com.example.homedash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.homedash.data.model.RadarrMovie
import com.example.homedash.data.model.RadarrMovieLookup
import com.example.homedash.data.model.RadarrQualityProfile
import com.example.homedash.data.model.RadarrRootFolder
import com.example.homedash.data.model.ServerConfig
import com.example.homedash.data.model.UiState
import com.example.homedash.data.repository.RadarrRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RadarrViewModel(
    private val repository: RadarrRepository
) : ViewModel() {

    private val _moviesState = MutableStateFlow<UiState<List<RadarrMovie>>>(UiState.Empty)
    val moviesState: StateFlow<UiState<List<RadarrMovie>>> = _moviesState.asStateFlow()

    private val _searchResults = MutableStateFlow<UiState<List<RadarrMovieLookup>>>(UiState.Empty)
    val searchResults: StateFlow<UiState<List<RadarrMovieLookup>>> = _searchResults.asStateFlow()

    private val _selectedServer = MutableStateFlow<ServerConfig?>(null)
    val selectedServer: StateFlow<ServerConfig?> = _selectedServer.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _rootFolders = MutableStateFlow<List<RadarrRootFolder>>(emptyList())
    val rootFolders: StateFlow<List<RadarrRootFolder>> = _rootFolders.asStateFlow()

    private val _qualityProfiles = MutableStateFlow<List<RadarrQualityProfile>>(emptyList())
    val qualityProfiles: StateFlow<List<RadarrQualityProfile>> = _qualityProfiles.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchMode = MutableStateFlow(false)
    val isSearchMode: StateFlow<Boolean> = _isSearchMode.asStateFlow()

    fun connectToServer(server: ServerConfig) {
        _selectedServer.value = server
        _moviesState.value = UiState.Loading
        repository.connect(server)

        viewModelScope.launch {
            val result = repository.testConnection()
            result.fold(
                onSuccess = {
                    loadConfig()
                    refreshMovies()
                },
                onFailure = { error ->
                    _moviesState.value = UiState.Error(error.message ?: "Connection failed")
                }
            )
        }
    }

    private suspend fun loadConfig() {
        repository.getRootFolders().onSuccess { _rootFolders.value = it }
        repository.getQualityProfiles().onSuccess { _qualityProfiles.value = it }
    }

    fun refreshMovies() {
        if (!repository.isConnected()) {
            _moviesState.value = UiState.Error("Not connected to Radarr")
            return
        }
        viewModelScope.launch {
            if (_moviesState.value is UiState.Empty || _moviesState.value is UiState.Error) {
                _moviesState.value = UiState.Loading
            }
            val result = repository.getMovies()
            result.fold(
                onSuccess = { movies ->
                    _moviesState.value = if (movies.isEmpty()) UiState.Empty
                    else UiState.Success(movies.sortedBy { it.title })
                },
                onFailure = { error ->
                    _moviesState.value = UiState.Error(error.message ?: "Failed to load movies")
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

    fun searchMovies() {
        val query = _searchQuery.value.trim()
        if (query.isBlank()) return

        _searchResults.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.searchMovies(query)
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

    fun addMovie(lookup: RadarrMovieLookup) {
        val rootFolder = _rootFolders.value.firstOrNull()?.path ?: return
        val profileId = _qualityProfiles.value.firstOrNull()?.id ?: return

        viewModelScope.launch {
            val result = repository.addMovie(lookup, profileId, rootFolder)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "${lookup.title} added to Radarr"
                    refreshMovies()
                },
                onFailure = { error ->
                    _actionMessage.value = error.message ?: "Failed to add movie"
                }
            )
        }
    }

    fun deleteMovie(movie: RadarrMovie) {
        viewModelScope.launch {
            val result = repository.deleteMovie(movie.id)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "${movie.title} removed"
                    refreshMovies()
                },
                onFailure = { error ->
                    _actionMessage.value = error.message ?: "Failed to delete movie"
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
        _moviesState.value = UiState.Empty
        _searchResults.value = UiState.Empty
        _rootFolders.value = emptyList()
        _qualityProfiles.value = emptyList()
    }

    companion object {
        fun provideFactory(repository: RadarrRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RadarrViewModel(repository) as T
                }
            }
        }
    }
}

