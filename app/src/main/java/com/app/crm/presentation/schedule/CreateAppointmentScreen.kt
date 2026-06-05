package com.app.crm.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.crm.ui.theme.*
import com.kyant.backdrop.backdrops.layerBackdrop
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateAppointmentScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    clientId: String? = null,
    viewModel: CreateAppointmentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val clients by viewModel.clients.collectAsState()
    val backdrop = rememberScreenBackdrop()

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var showClientDropdown by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(clientId) {
        if (clientId != null) viewModel.preSelectClient(clientId)
    }

    LaunchedEffect(uiState) {
        if (uiState is CreateAppointmentUiState.Success) onSuccess()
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

    val datePickerState = rememberDatePickerState()
    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        viewModel.selectedDate = java.time.Instant.ofEpochMilli(millis)
                            .atZone(java.time.ZoneId.systemDefault())
                            .toLocalDate()
                    }
                    showDatePicker = false
                }) { Text("OK", color = Primary) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена", color = Color(0xFF666666))
                }
            },
            colors = DatePickerDefaults.colors(containerColor = Color(0xFFFAFAFA))
        ) {
            DatePicker(
                state = datePickerState,
                colors = DatePickerDefaults.colors(
                    selectedDayContainerColor = Primary,
                    todayDateBorderColor = Primary,
                    containerColor = Color(0xFFFAFAFA)
                )
            )
        }
    }

    val timePickerState = rememberTimePickerState()
    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.selectedTime = LocalTime.of(timePickerState.hour, timePickerState.minute)
                    showTimePicker = false
                }) { Text("OK", color = Primary) }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text("Отмена", color = Color(0xFF666666))
                }
            },
            containerColor = Color(0xFFFAFAFA),
            text = {
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        timeSelectorSelectedContainerColor = Primary,
                        timeSelectorSelectedContentColor = OnPrimary
                    )
                )
            }
        )
    }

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

                    ExposedDropdownMenuBox(
                        expanded = showClientDropdown,
                        onExpandedChange = { showClientDropdown = it }
                    ) {
                        OutlinedTextField(
                            value = viewModel.selectedClient?.name ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Клиент") },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF666666))
                            },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = showClientDropdown)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                            shape = RoundedCornerShape(16.dp),
                            colors = glassFieldColors
                        )
                        GlassDropdown(
                            expanded = showClientDropdown,
                            onDismissRequest = { showClientDropdown = false },
                            modifier = Modifier.exposedDropdownSize()
                        ) {
                            clients.forEachIndexed { index, client ->
                                GlassDropdownItem(
                                    onClick = {
                                        viewModel.selectedClient = client
                                        showClientDropdown = false
                                    },
                                    text = {
                                        Column {
                                            Text(client.name, color = Color.White, style = MaterialTheme.typography.bodyLarge)
                                            Text(client.phone, color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.bodySmall)
                                        }
                                    },
                                    showDivider = index != clients.lastIndex
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = viewModel.serviceName,
                        onValueChange = { viewModel.serviceName = it },
                        label = { Text("Услуга") },
                        leadingIcon = {
                            Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color(0xFF666666))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = glassFieldColors
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = viewModel.selectedDate?.toString() ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Дата") },
                        leadingIcon = {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFF666666))
                        },
                        trailingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF666666))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = glassFieldColors
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = viewModel.selectedTime?.let {
                            "${it.hour.toString().padStart(2, '0')}:${it.minute.toString().padStart(2, '0')}"
                        } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Время") },
                        leadingIcon = {
                            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color(0xFF666666))
                        },
                        trailingIcon = {
                            IconButton(onClick = { showTimePicker = true }) {
                                Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF666666))
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = glassFieldColors
                    )

                    if (uiState is CreateAppointmentUiState.Error) {
                        Text(
                            text = (uiState as CreateAppointmentUiState.Error).message,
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
                            if (uiState is CreateAppointmentUiState.Loading) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = PrimaryVariant, strokeWidth = 2.dp)
                            } else {
                                Button(
                                    onClick = { viewModel.createAppointment() },
                                    modifier = Modifier.fillMaxSize(),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                                    elevation = ButtonDefaults.buttonElevation(0.dp),
                                    enabled = uiState !is CreateAppointmentUiState.Loading
                                ) {
                                    Text("Создать запись", style = MaterialTheme.typography.labelLarge, color = PrimaryVariant)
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
                Text("Новая запись", style = MaterialTheme.typography.titleLarge, color = Color(0xFF1A1A1A))
            }
        )
    }
}
