package com.app.crm.presentation.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.crm.ui.theme.*
import com.kyant.backdrop.backdrops.layerBackdrop

@Composable
fun ClientDetailScreen(
    clientId: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onCreateAppointment: (String) -> Unit,
    viewModel: ClientDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val backdrop = rememberScreenBackdrop()

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(clientId) {
        viewModel.loadClient(clientId)
    }

    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF0F2F5))
            )
        }

        when (val state = uiState) {
            is ClientDetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }
            is ClientDetailUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = state.message, color = Color(0xFF666666))
                }
            }
            is ClientDetailUiState.Success -> {
                val client = state.client
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(
                            top = statusBarPadding + 68.dp + 24.dp,
                            bottom = navBarPadding + 24.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LiquidGlassCard(
                        backdrop = backdrop,
                        shape = CircleShape,
                        tintColor = Primary,
                        tintAlpha = 0.25f,
                        modifier = Modifier.size(96.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text(
                                text = client.name.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = PrimaryVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = client.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF1A1A1A)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = client.phone,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF666666)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    LiquidGlassCard(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(16.dp),
                        tintColor = Primary,
                        tintAlpha = 0.35f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Button(
                                onClick = { onCreateAppointment(clientId) },
                                modifier = Modifier.fillMaxSize(),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                elevation = ButtonDefaults.buttonElevation(0.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp), tint = PrimaryVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Записать на услугу", style = MaterialTheme.typography.labelLarge, color = PrimaryVariant)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    LiquidGlassCard(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(
                                text = "Контактная информация",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFF1A1A1A)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LiquidGlassCard(
                                    backdrop = backdrop,
                                    shape = RoundedCornerShape(10.dp),
                                    tintColor = Primary,
                                    tintAlpha = 0.2f,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                        Icon(Icons.Default.Phone, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = client.phone,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF333333)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        GlassTopBar(
            backdrop = backdrop,
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад", tint = Color(0xFF1A1A1A))
                }
            },
            actions = {
                if (uiState is ClientDetailUiState.Success) {
                    IconButton(onClick = { onEdit(clientId) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать", tint = Color(0xFF1A1A1A).copy(alpha = 0.7f))
                    }
                    IconButton(onClick = {
                        (uiState as? ClientDetailUiState.Success)?.let {
                            viewModel.deleteClient(clientId) { onBack() }
                        }
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Удалить", tint = Color(0xFFFF6B6B))
                    }
                }
            }
        )
    }
}
