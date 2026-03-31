package com.example.homedash.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.homedash.data.model.DiscoveredService
import com.example.homedash.data.model.DiscoveryState
import com.example.homedash.data.model.ServerConfig
import com.example.homedash.data.model.ServiceType
import com.example.homedash.data.repository.DiscoveryRepository
import com.example.homedash.data.repository.ServerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ServerViewModel(
    private val repository: ServerRepository,
    private val discoveryRepository: DiscoveryRepository
) : ViewModel() {

    val servers: StateFlow<List<ServerConfig>> = repository.getAllServers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Distinct hosts from existing servers
    val knownHosts: StateFlow<List<String>> = repository.getAllServers()
        .map { list -> list.map { it.host }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Servers grouped by host for display
    val serversByHost: StateFlow<Map<String, List<ServerConfig>>> = repository.getAllServers()
        .map { list -> list.groupBy { it.host }.toSortedMap() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // -- Add Host dialog --
    private val _showAddHostDialog = MutableStateFlow(false)
    val showAddHostDialog: StateFlow<Boolean> = _showAddHostDialog.asStateFlow()

    private val _formHostName = MutableStateFlow("")
    val formHostName: StateFlow<String> = _formHostName.asStateFlow()

    private val _formHostAddress = MutableStateFlow("")
    val formHostAddress: StateFlow<String> = _formHostAddress.asStateFlow()

    // -- Add Service dialog --
    private val _showServiceDialog = MutableStateFlow(false)
    val showServiceDialog: StateFlow<Boolean> = _showServiceDialog.asStateFlow()

    private val _formServiceHost = MutableStateFlow("")
    val formServiceHost: StateFlow<String> = _formServiceHost.asStateFlow()

    private val _formServiceType = MutableStateFlow(ServiceType.QBITTORRENT)
    val formServiceType: StateFlow<ServiceType> = _formServiceType.asStateFlow()

    private val _formPort = MutableStateFlow("")
    val formPort: StateFlow<String> = _formPort.asStateFlow()

    private val _formApiKey = MutableStateFlow("")
    val formApiKey: StateFlow<String> = _formApiKey.asStateFlow()

    private val _formUsername = MutableStateFlow("")
    val formUsername: StateFlow<String> = _formUsername.asStateFlow()

    private val _formPassword = MutableStateFlow("")
    val formPassword: StateFlow<String> = _formPassword.asStateFlow()

    private val _editingServerId = MutableStateFlow<Long?>(null)
    val editingServerId: StateFlow<Long?> = _editingServerId.asStateFlow()

    // -- Edit single service dialog (legacy compat) --
    private val _showEditDialog = MutableStateFlow(false)
    val showEditDialog: StateFlow<Boolean> = _showEditDialog.asStateFlow()

    // -- Discovery --
    private val _discoveryState = MutableStateFlow(DiscoveryState())
    val discoveryState: StateFlow<DiscoveryState> = _discoveryState.asStateFlow()

    private val _showDiscoverySheet = MutableStateFlow(false)
    val showDiscoverySheet: StateFlow<Boolean> = _showDiscoverySheet.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    // ===== Add Host =====
    fun openAddHostDialog() {
        _formHostName.value = ""
        _formHostAddress.value = ""
        _showAddHostDialog.value = true
    }

    fun onHostNameChange(value: String) { _formHostName.value = value }
    fun onHostAddressChange(value: String) { _formHostAddress.value = value }

    fun dismissAddHostDialog() { _showAddHostDialog.value = false }

    fun saveHostAndDiscover() {
        val address = _formHostAddress.value.trim()
        if (address.isBlank()) return
        _showAddHostDialog.value = false
        startDiscovery(address)
    }

    // ===== Add Service =====
    fun openAddServiceDialog(host: String) {
        _formServiceHost.value = host
        _formServiceType.value = ServiceType.QBITTORRENT
        _formPort.value = ServiceType.QBITTORRENT.defaultPort.toString()
        _formApiKey.value = ""
        _formUsername.value = ""
        _formPassword.value = ""
        _editingServerId.value = null
        _showServiceDialog.value = true
    }

    fun onServiceTypeChange(type: ServiceType) {
        _formServiceType.value = type
        _formPort.value = type.defaultPort.toString()
    }

    fun onPortChange(value: String) { _formPort.value = value }
    fun onApiKeyChange(value: String) { _formApiKey.value = value }
    fun onUsernameChange(value: String) { _formUsername.value = value }
    fun onPasswordChange(value: String) { _formPassword.value = value }

    fun dismissServiceDialog() { _showServiceDialog.value = false }

    fun saveService() {
        val port = _formPort.value.toIntOrNull() ?: return
        val host = _formServiceHost.value.trim()
        if (host.isBlank()) return

        val serviceType = _formServiceType.value
        val server = ServerConfig(
            id = _editingServerId.value ?: 0,
            name = "${serviceType.displayName} @ $host",
            host = host,
            port = port,
            apiKey = _formApiKey.value.trim(),
            username = _formUsername.value.trim(),
            password = _formPassword.value.trim(),
            serviceType = serviceType
        )
        viewModelScope.launch {
            if (_editingServerId.value != null) {
                repository.updateServer(server)
            } else {
                repository.addServer(server)
            }
            _showServiceDialog.value = false
            _actionMessage.value = "${serviceType.displayName} added"
        }
    }

    // ===== Edit existing service =====
    fun openEditDialog(server: ServerConfig) {
        _editingServerId.value = server.id
        _formServiceHost.value = server.host
        _formServiceType.value = server.serviceType
        _formPort.value = server.port.toString()
        _formApiKey.value = server.apiKey
        _formUsername.value = server.username
        _formPassword.value = server.password
        _showServiceDialog.value = true
    }

    // ===== Delete =====
    fun deleteServer(server: ServerConfig) {
        viewModelScope.launch {
            repository.deleteServer(server)
        }
    }

    fun deleteAllForHost(host: String) {
        viewModelScope.launch {
            servers.value.filter { it.host == host }.forEach {
                repository.deleteServer(it)
            }
        }
    }

    // ===== Auto-Discovery =====
    fun startDiscovery(host: String) {
        _discoveryState.value = DiscoveryState(isScanning = true, host = host)
        _showDiscoverySheet.value = true

        viewModelScope.launch {
            try {
                val results = discoveryRepository.discoverServices(host)
                _discoveryState.value = DiscoveryState(
                    isScanning = false,
                    host = host,
                    discovered = results
                )
            } catch (e: Exception) {
                _discoveryState.value = DiscoveryState(
                    isScanning = false,
                    host = host,
                    error = "Discovery failed: ${e.localizedMessage}"
                )
            }
        }
    }

    fun addDiscoveredService(host: String, service: DiscoveredService) {
        // Open the service dialog pre-filled for this discovered service
        _formServiceHost.value = host
        _formServiceType.value = service.serviceType
        _formPort.value = service.port.toString()
        _formApiKey.value = ""
        _formUsername.value = ""
        _formPassword.value = ""
        _editingServerId.value = null
        _showDiscoverySheet.value = false
        _showServiceDialog.value = true
    }

    fun dismissDiscoverySheet() {
        _showDiscoverySheet.value = false
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    companion object {
        fun provideFactory(
            repository: ServerRepository,
            discoveryRepository: DiscoveryRepository
        ): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ServerViewModel(repository, discoveryRepository) as T
                }
            }
        }
    }
}

