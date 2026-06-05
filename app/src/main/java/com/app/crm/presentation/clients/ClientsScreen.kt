package com.app.crm.presentation.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.crm.domain.model.Client
import com.app.crm.ui.theme.*
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop

@Composable
fun ClientsScreen(
    onClientClick: (String) -> Unit,
    onCreateClient: () -> Unit,
    onProfileClick: () -> Unit,
    onScheduleClick: () -> Unit,
    viewModel: ClientsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val backdrop = rememberScreenBackdrop()

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val topPadding = statusBarPadding + 68.dp
    val bottomPadding = navBarPadding + 88.dp

    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .background(
                    Brush.linearGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xFFEDE9FF),
                            0.45f to Color(0xFFE8F0FF),
                            1.0f to Color(0xFFFFFFFF)
                        ),
                        start = Offset.Zero,
                        end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = topPadding,
                bottom = bottomPadding
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                LiquidGlassCard(
                    backdrop = backdrop,
                    shape = RoundedCornerShape(36.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = viewModel::onSearchQueryChange,
                        placeholder = { Text("Поиск по имени...", color = Color(0xFF555555)) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = Color(0xFF555555))
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Color(0xFF555555))
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                        singleLine = true,
                        shape = RoundedCornerShape(36.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            cursorColor = SelectionCyan,
                            focusedTextColor = Color(0xFF1A1A1A),
                            unfocusedTextColor = Color(0xFF1A1A1A),
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                        )
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            when (val state = uiState) {
                is ClientsUiState.Loading -> item {
                    Box(
                        modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                is ClientsUiState.Error -> item {
                    Box(
                        modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFF666666), modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(16.dp))
                            Text(text = state.message, color = Color(0xFF666666), style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(16.dp))
                            LiquidGlassCard(backdrop = backdrop, shape = RoundedCornerShape(16.dp), tintColor = Primary, tintAlpha = 0.3f) {
                                TextButton(onClick = { viewModel.loadClients() }) {
                                    Text("Повторить", color = PrimaryVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
                is ClientsUiState.Success -> {
                    if (state.clients.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.PeopleOutline, contentDescription = null, tint = Color(0xFFAAAAAA), modifier = Modifier.size(64.dp))
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        text = if (searchQuery.isEmpty()) "Нет клиентов" else "Ничего не найдено",
                                        color = Color(0xFF666666),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    } else {
                        items(state.clients, key = { it.id }) { client ->
                            ClientItem(
                                client = client,
                                backdrop = backdrop,
                                onClick = { onClientClick(client.id) },
                                onDelete = { viewModel.deleteClient(client.id) }
                            )
                        }
                    }
                }
            }
        }

        GlassTopBar(
            backdrop = backdrop,
            title = {
                Text("Клиенты", style = MaterialTheme.typography.headlineMedium, color = Color(0xFF1A1A1A))
            },
            actions = {
                IconButton(onClick = onCreateClient) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить", tint = Color(0xFF1A1A1A))
                }
            }
        )
    }
}

@Composable
fun ClientItem(
    client: Client,
    backdrop: LayerBackdrop,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { showDeleteDialog = false }) {
            LiquidGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text("Удалить клиента?", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1A1A1A))
                    Spacer(Modifier.height(8.dp))
                    Text("${client.name} будет удалён безвозвратно.", style = MaterialTheme.typography.bodyMedium, color = Color(0xFF666666))
                    Spacer(Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = { showDeleteDialog = false }) {
                            Text("Отмена", color = Color(0xFF666666))
                        }
                        Spacer(Modifier.width(8.dp))
                        LiquidGlassCard(
                            backdrop = backdrop,
                            shape = RoundedCornerShape(12.dp),
                            tintColor = Color(0xFFFF6B6B),
                            tintAlpha = 0.25f,
                            modifier = Modifier.height(36.dp)
                        ) {
                            TextButton(
                                onClick = { onDelete(); showDeleteDialog = false },
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Text("Удалить", color = Color(0xFFFF6B6B))
                            }
                        }
                    }
                }
            }
        }
    }

    LiquidGlassCard(
        backdrop = backdrop,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCard(
                backdrop = backdrop,
                shape = CircleShape,
                tintColor = Primary,
                tintAlpha = 0.25f,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = client.name.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = client.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF1A1A1A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = client.phone,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF666666)
                )
            }

            IconButton(onClick = { showDeleteDialog = true }) {
                Icon(Icons.Default.DeleteOutline, contentDescription = "Удалить", tint = Color(0xFF888888))
            }
        }
    }
}
