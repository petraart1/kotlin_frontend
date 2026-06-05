package com.app.crm.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.crm.ui.theme.*
import com.kyant.backdrop.backdrops.layerBackdrop

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    val backdrop = rememberScreenBackdrop()

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(uiState) {
        if (uiState is ProfileUiState.LoggedOut) onLogout()
    }

    if (showLogoutDialog) {
        Dialog(onDismissRequest = { showLogoutDialog = false }) {
            LiquidGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Выйти из аккаунта?",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF1A1A1A)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Вы будете перенаправлены на экран входа.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showLogoutDialog = false }) {
                            Text("Отмена", color = Color(0xFF666666))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        LiquidGlassCard(
                            backdrop = backdrop,
                            shape = RoundedCornerShape(12.dp),
                            tintColor = Color(0xFFFF6B6B),
                            tintAlpha = 0.25f,
                            modifier = Modifier.height(36.dp)
                        ) {
                            TextButton(
                                onClick = { viewModel.logout(); showLogoutDialog = false },
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Text("Выйти", color = Color(0xFFFF6B6B))
                            }
                        }
                    }
                }
            }
        }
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
            is ProfileUiState.Success -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp)
                        .padding(
                            top = statusBarPadding + 68.dp + 16.dp,
                            bottom = navBarPadding + 88.dp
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
                                text = state.data.organizationName.take(1).uppercase(),
                                style = MaterialTheme.typography.headlineLarge,
                                color = PrimaryVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = state.data.organizationName,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color(0xFF1A1A1A)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = state.data.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF666666)
                    )

                    Spacer(modifier = Modifier.height(40.dp))

                    LiquidGlassCard(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(4.dp)) {
                            ProfileRow(
                                backdrop = backdrop,
                                icon = Icons.Default.Business,
                                label = "Организация",
                                value = state.data.organizationName
                            )
                            HorizontalDivider(
                                color = Color(0xFF1A1A1A).copy(alpha = 0.07f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            ProfileRow(
                                backdrop = backdrop,
                                icon = Icons.Default.Email,
                                label = "Email",
                                value = state.data.email
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    LiquidGlassCard(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(16.dp),
                        tintColor = Color(0xFFFF6B6B),
                        tintAlpha = 0.15f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            TextButton(
                                onClick = { showLogoutDialog = true },
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp),
                                    tint = Color(0xFFFF6B6B)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Выйти из аккаунта",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }
                }
            }
            else -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }
        }

        GlassTopBar(
            backdrop = backdrop,
            title = {
                Text("Профиль", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1A1A1A))
            }
        )
    }
}

@Composable
private fun ProfileRow(
    backdrop: com.kyant.backdrop.backdrops.LayerBackdrop,
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        LiquidGlassCard(
            backdrop = backdrop,
            shape = RoundedCornerShape(10.dp),
            tintColor = Primary,
            tintAlpha = 0.2f,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(icon, contentDescription = null, tint = Primary, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF999999))
            Text(text = value, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF1A1A1A))
        }
    }
}
