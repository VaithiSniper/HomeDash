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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.homedash.data.model.UiState
import com.example.homedash.ui.components.EmptyState
import com.example.homedash.ui.components.ErrorState
import com.example.homedash.ui.components.LoadingState
import com.example.homedash.ui.components.MediaLibraryItem
import com.example.homedash.ui.components.MediaSearchResultItem
import com.example.homedash.viewmodel.RadarrViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoviesScreen(viewModel: RadarrViewModel) {
    val moviesState by viewModel.moviesState.collectAsState()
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
                            placeholder = { Text("Search movies...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { viewModel.searchMovies() })
                        )
                    } else {
                        Column {
                            Text("Movies")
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
                            IconButton(onClick = { viewModel.searchMovies() }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }
                            IconButton(onClick = { viewModel.exitSearchMode() }) {
                                Icon(Icons.Default.Close, contentDescription = "Close search")
                            }
                        } else {
                            IconButton(onClick = { viewModel.refreshMovies() }) {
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
                    Icon(Icons.Default.Add, contentDescription = "Add Movie")
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        if (selectedServer == null) {
            NotConnectedMediaState(
                serviceName = "Radarr",
                modifier = Modifier.padding(padding)
            )
        } else if (isSearchMode) {
            // Search results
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
                        items(state.data, key = { it.tmdbId }) { movie ->
                            MediaSearchResultItem(
                                title = movie.title,
                                year = movie.year,
                                overview = movie.overview,
                                posterUrl = movie.posterUrl,
                                rating = movie.ratings?.tmdb?.value,
                                extraInfo = if (movie.runtime > 0) "${movie.runtime} min" else null,
                                onAdd = { viewModel.addMovie(movie) }
                            )
                        }
                    }
                }
                is UiState.Error -> ErrorState(
                    message = state.message,
                    modifier = Modifier.padding(padding)
                )
                is UiState.Empty -> EmptyState(
                    message = "Search for a movie to add to Radarr",
                    modifier = Modifier.padding(padding)
                )
            }
        } else {
            // Library view
            when (val state = moviesState) {
                is UiState.Loading -> LoadingState(
                    message = "Loading movies...",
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
                        items(state.data, key = { it.id }) { movie ->
                            MediaLibraryItem(
                                title = movie.title,
                                year = movie.year,
                                status = movie.statusDisplay,
                                overview = movie.overview,
                                sizeOnDisk = movie.sizeOnDisk,
                                hasFile = movie.hasFile,
                                posterUrl = movie.posterUrl,
                                rating = movie.ratings?.tmdb?.value,
                                extraInfo = if (movie.runtime > 0) "${movie.runtime} min" else null,
                                onDelete = { viewModel.deleteMovie(movie) }
                            )
                        }
                    }
                }
                is UiState.Error -> ErrorState(
                    message = state.message,
                    onRetry = { viewModel.refreshMovies() },
                    modifier = Modifier.padding(padding)
                )
                is UiState.Empty -> EmptyState(
                    message = "No movies in library.\nTap + to search and add movies.",
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }
}

@Composable
fun NotConnectedMediaState(
    serviceName: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.Close,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = "Not connected",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Go to Servers tab and connect to a\n$serviceName server.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.padding(top = 8.dp),
            textAlign = TextAlign.Center
        )
    }
}



