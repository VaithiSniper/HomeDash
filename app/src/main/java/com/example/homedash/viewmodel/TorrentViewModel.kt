package com.example.homedash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.homedash.data.model.ServerConfig
import com.example.homedash.data.model.TorrentInfo
import com.example.homedash.data.model.UiState
import com.example.homedash.data.repository.QBittorrentRepository
import com.example.homedash.data.repository.ServerRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TorrentViewModel(
    private val qBittorrentRepository: QBittorrentRepository,
    private val serverRepository: ServerRepository
) : ViewModel() {

    private val _torrentsState = MutableStateFlow<UiState<List<TorrentInfo>>>(UiState.Empty)
    val torrentsState: StateFlow<UiState<List<TorrentInfo>>> = _torrentsState.asStateFlow()

    private val _connectionState = MutableStateFlow<UiState<String>>(UiState.Empty)
    val connectionState: StateFlow<UiState<String>> = _connectionState.asStateFlow()

    private val _selectedServer = MutableStateFlow<ServerConfig?>(null)
    val selectedServer: StateFlow<ServerConfig?> = _selectedServer.asStateFlow()

    val servers = serverRepository.getAllServers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private var autoRefreshJob: Job? = null

    fun connectToServer(server: ServerConfig) {
        _selectedServer.value = server
        _connectionState.value = UiState.Loading
        _torrentsState.value = UiState.Loading

        viewModelScope.launch {
            val result = qBittorrentRepository.login(server)
            result.fold(
                onSuccess = { msg ->
                    _connectionState.value = UiState.Success(msg)
                    refreshTorrents()
                    startAutoRefresh()
                },
                onFailure = { error ->
                    _connectionState.value = UiState.Error(error.message ?: "Connection failed")
                    _torrentsState.value = UiState.Error(error.message ?: "Connection failed")
                }
            )
        }
    }

    fun refreshTorrents() {
        if (!qBittorrentRepository.isLoggedIn()) {
            _torrentsState.value = UiState.Error("Not connected to a server")
            return
        }

        viewModelScope.launch {
            // Don't show loading on refresh if we already have data
            if (_torrentsState.value is UiState.Empty || _torrentsState.value is UiState.Error) {
                _torrentsState.value = UiState.Loading
            }

            val result = qBittorrentRepository.getTorrents()
            result.fold(
                onSuccess = { torrents ->
                    _torrentsState.value = if (torrents.isEmpty()) {
                        UiState.Empty
                    } else {
                        UiState.Success(torrents)
                    }
                },
                onFailure = { error ->
                    _torrentsState.value = UiState.Error(error.message ?: "Failed to load torrents")
                }
            )
        }
    }

    fun pauseTorrent(hash: String) {
        viewModelScope.launch {
            val result = qBittorrentRepository.pauseTorrent(hash)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "Torrent paused"
                    delay(500)
                    refreshTorrents()
                },
                onFailure = { error ->
                    _actionMessage.value = error.message ?: "Failed to pause"
                }
            )
        }
    }

    fun resumeTorrent(hash: String) {
        viewModelScope.launch {
            val result = qBittorrentRepository.resumeTorrent(hash)
            result.fold(
                onSuccess = {
                    _actionMessage.value = "Torrent resumed"
                    delay(500)
                    refreshTorrents()
                },
                onFailure = { error ->
                    _actionMessage.value = error.message ?: "Failed to resume"
                }
            )
        }
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun disconnect() {
        autoRefreshJob?.cancel()
        qBittorrentRepository.disconnect()
        _selectedServer.value = null
        _connectionState.value = UiState.Empty
        _torrentsState.value = UiState.Empty
    }

    private fun startAutoRefresh() {
        autoRefreshJob?.cancel()
        autoRefreshJob = viewModelScope.launch {
            while (isActive) {
                delay(5000)
                if (qBittorrentRepository.isLoggedIn()) {
                    refreshTorrents()
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        autoRefreshJob?.cancel()
    }

    companion object {
        fun provideFactory(
            qBittorrentRepository: QBittorrentRepository,
            serverRepository: ServerRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return TorrentViewModel(qBittorrentRepository, serverRepository) as T
                }
            }
        }
    }
}

