package com.example.homedash.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.homedash.data.model.UiState
import com.example.homedash.ui.components.EmptyState
import com.example.homedash.ui.components.ErrorState
import com.example.homedash.ui.components.LoadingState
import com.example.homedash.ui.components.MediaLibraryItem
import com.example.homedash.ui.components.MediaSearchResultItem
import com.example.homedash.viewmodel.SonarrViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowsScreen(viewModel: SonarrViewModel) {
    val seriesState by viewModel.seriesState.collectAsState()
    val searchResults by viewModel.searchResults.collectAsState()
    val selectedServer by viewModel.selectedServer.collectAsState()
    val actionMessage by viewModel.actionMessage.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isSearchMode by viewModel.isSearchMode.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearActionMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchMode) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { viewModel.onSearchQueryChange(it) },
                            placeholder = { Text("Search TV shows...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { viewModel.searchSeries() })
                        )
                    } else {
                        Column {
                            Text("TV Shows")
                            selectedServer?.let {
                                Text(
                                    text = "Connected to ${it.name}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                actions = {
                    if (selectedServer != null) {
                        if (isSearchMode) {
                            IconButton(onClick = { viewModel.searchSeries() }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = { viewModel.exitSearchMode() }) {
                                Icon(Icons.Default.Close, contentDescription = "Close search")
                            }
                        } else {
                            IconButton(onClick = { viewModel.refreshSeries() }) {
                                Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                            }
                            IconButton(onClick = { viewModel.disconnect() }) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Disconnect",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedServer != null && !isSearchMode) {
                FloatingActionButton(
                    onClick = { viewModel.enterSearchMode() },
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Show")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (selectedServer == null) {
            NotConnectedMediaState(
                serviceName = "Sonarr",
                modifier = Modifier.padding(padding)
            )
        } else if (isSearchMode) {
            when (val state = searchResults) {
                is UiState.Loading -> LoadingState(
                    message = "Searching...",
                    modifier = Modifier.padding(padding)
                )
                is UiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(state.data, key = { it.tvdbId }) { series ->
                            MediaSearchResultItem(
                                title = series.title,
                                year = series.year,
                                overview = series.overview,
                                posterUrl = series.posterUrl,
                                rating = series.ratings?.tmdb?.value,
                                extraInfo = buildString {
                                    if (series.network.isNotBlank()) append(series.network)
                                    if (series.seasonCount > 0) {
                                        if (isNotBlank()) append(" · ")
                                        append("${series.seasonCount} seasons")
                                    }
                                },
                                onAdd = { viewModel.addSeries(series) }
                            )
                        }
                    }
                }
                is UiState.Error -> ErrorState(
                    message = state.message,
                    modifier = Modifier.padding(padding)
                )
                is UiState.Empty -> EmptyState(
                    message = "Search for a TV show to add to Sonarr",
                    modifier = Modifier.padding(padding)
                )
            }
        } else {
            when (val state = seriesState) {
                is UiState.Loading -> LoadingState(
                    message = "Loading series...",
                    modifier = Modifier.padding(padding)
                )
                is UiState.Success -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(state.data, key = { it.id }) { series ->
                            MediaLibraryItem(
                                title = series.title,
                                year = series.year,
                                status = series.statusDisplay,
                                overview = series.overview,
                                sizeOnDisk = series.sizeOnDisk,
                                hasFile = series.progressPercent >= 1f,
                                posterUrl = series.posterUrl,
                                rating = series.ratings?.tmdb?.value,
                                progress = series.progressPercent,
                                progressText = series.progressText,
                                extraInfo = buildString {
                                    if (series.network.isNotBlank()) append(series.network)
                                    if (series.seasonCount > 0) {
                                        if (isNotBlank()) append(" · ")
                                        append("${series.seasonCount} seasons")
                                    }
                                },
                                onDelete = { viewModel.deleteSeries(series) }
                            )
                        }
                    }
                }
                is UiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = { viewModel.refreshSeries() },
                    modifier = Modifier.padding(padding)
                )
                is UiState.Empty -> EmptyState(
                    message = "No shows in library.\nTap + to search and add TV shows.",
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}



