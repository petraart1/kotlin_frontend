package com.app.crm.presentation.clients

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.crm.ui.theme.*
import com.kyant.backdrop.backdrops.layerBackdrop

@Composable
fun CreateClientScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    clientId: String? = null,
    viewModel: CreateClientViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val isEditing = clientId != null
    val backdrop = rememberScreenBackdrop()

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(clientId) {
        if (clientId != null) viewModel.loadClient(clientId)
    }

    LaunchedEffect(uiState) {
        if (uiState is CreateClientUiState.Success) onSuccess()
    }

    val glassFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF1A1A1A).copy(alpha = 0.2f),
        unfocusedBorderColor = Color(0xFF1A1A1A).copy(alpha = 0.1f),
        focusedLabelColor = Color(0xFF1A1A1A).copy(alpha = 0.85f),
        unfocusedLabelColor = Color(0xFF666666),
        cursorColor = SelectionCyan,
        focusedTextColor = Color(0xFF1A1A1A),
        unfocusedTextColor = Color(0xFF1A1A1A),
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
    )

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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(
                    top = statusBarPadding + 68.dp + 16.dp,
                    bottom = navBarPadding + 24.dp
                )
        ) {
            LiquidGlassCard(
                backdrop = backdrop,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(32.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    OutlinedTextField(
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        label = { Text("Имя клиента") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF666666))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = glassFieldColors
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = viewModel.phone,
                        onValueChange = { viewModel.phone = it },
                        label = { Text("Телефон") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = Color(0xFF666666))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(16.dp),
                        colors = glassFieldColors
                    )

                    if (uiState is CreateClientUiState.Error) {
                        Text(
                            text = (uiState as CreateClientUiState.Error).message,
                            color = Color(0xFFFF6B6B),
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    LiquidGlassCard(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(16.dp),
                        tintColor = Primary,
                        tintAlpha = 0.35f,
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            if (uiState is CreateClientUiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PrimaryVariant, strokeWidth = 2.dp)
                            } else {
                                Button(
                                    onClick = {
                                        if (isEditing) viewModel.updateClient(clientId!!)
                                        else viewModel.createClient()
                                    },
                                    modifier = Modifier.fillMaxSize(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    elevation = ButtonDefaults.buttonElevation(0.dp),
                                    enabled = uiState !is CreateClientUiState.Loading
                                ) {
                                    Text(
                                        text = if (isEditing) "Сохранить" else "Создать",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = PrimaryVariant
                                    )
                                }
                            }
                        }
                    }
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
            title = {
                Text(
                    text = if (isEditing) "Редактировать клиента" else "Новый клиент",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF1A1A1A)
                )
            }
        )
    }
}
