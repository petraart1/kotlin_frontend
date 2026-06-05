package com.app.crm.presentation.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.crm.domain.model.Appointment
import com.app.crm.domain.model.AppointmentStatus
import com.app.crm.ui.theme.*
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop

@Composable
fun ScheduleScreen(
    onBack: () -> Unit,
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val filter by viewModel.filter.collectAsState()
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
                    Row(
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            ScheduleFilter.TODAY to "Сегодня",
                            ScheduleFilter.WEEK to "Неделя"
                        ).forEach { (f, label) ->
                            val selected = filter == f
                            LiquidGlassCard(
                                backdrop = backdrop,
                                shape = RoundedCornerShape(28.dp),
                                tintColor = if (selected) SelectionCyan else Color.White,
                                tintAlpha = if (selected) 0.4f else 0.05f,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable { viewModel.setFilter(f) }
                            ) {
                                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                    Text(
                                        text = label,
                                        color = if (selected) PrimaryVariant else Color(0xFF555555),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            when (val state = uiState) {
                is ScheduleUiState.Loading -> item {
                    Box(
                        modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = Primary)
                    }
                }
                is ScheduleUiState.Error -> item {
                    Box(
                        modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFF666666), modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(16.dp))
                            Text(text = state.message, color = Color(0xFF666666))
                            Spacer(Modifier.height(16.dp))
                            LiquidGlassCard(backdrop = backdrop, shape = RoundedCornerShape(16.dp), tintColor = Primary, tintAlpha = 0.3f) {
                                TextButton(onClick = { viewModel.loadSchedule() }) {
                                    Text("Повторить", color = PrimaryVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
                                }
                            }
                        }
                    }
                }
                is ScheduleUiState.Success -> {
                    if (state.appointments.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillParentMaxHeight(0.6f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFFAAAAAA), modifier = Modifier.size(64.dp))
                                    Spacer(Modifier.height(16.dp))
                                    Text(text = "Нет записей", color = Color(0xFF666666))
                                }
                            }
                        }
                    } else {
                        items(state.appointments, key = { it.id }) { appointment ->
                            AppointmentItem(
                                appointment = appointment,
                                backdrop = backdrop,
                                onStatusChange = { viewModel.updateStatus(appointment.id, it) }
                            )
                        }
                    }
                }
            }
        }

        GlassTopBar(
            backdrop = backdrop,
            title = {
                Text(
                    text = "Расписание",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF1A1A1A)
                )
            }
        )
    }
}

@Composable
fun AppointmentItem(
    appointment: Appointment,
    backdrop: LayerBackdrop,
    onStatusChange: (AppointmentStatus) -> Unit
) {
    var showStatusMenu by remember { mutableStateOf(false) }

    val statusColor = when (appointment.status) {
        AppointmentStatus.ACTIVE -> Primary
        AppointmentStatus.COMPLETED -> Accent
        AppointmentStatus.CANCELLED -> Color(0xFFFF6B6B)
    }

    val statusLabel = when (appointment.status) {
        AppointmentStatus.ACTIVE -> "Активна"
        AppointmentStatus.COMPLETED -> "Завершена"
        AppointmentStatus.CANCELLED -> "Отменена"
    }

    val time = try {
        val dateTime = java.time.LocalDateTime.parse(appointment.appointmentDate)
        "${dateTime.hour.toString().padStart(2, '0')}:${dateTime.minute.toString().padStart(2, '0')}"
    } catch (e: Exception) { appointment.appointmentDate }

    val date = try {
        val dateTime = java.time.LocalDateTime.parse(appointment.appointmentDate)
        "${dateTime.dayOfMonth} ${monthName(dateTime.monthValue)}"
    } catch (e: Exception) { "" }

    LiquidGlassCard(
        backdrop = backdrop,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp).height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LiquidGlassCard(
                backdrop = backdrop,
                shape = RoundedCornerShape(16.dp),
                tintColor = Primary,
                tintAlpha = 0.2f,
                modifier = Modifier.width(60.dp).fillMaxHeight()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(vertical = 12.dp, horizontal = 4.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = time, style = MaterialTheme.typography.titleSmall, color = PrimaryVariant)
                        Text(text = date, style = MaterialTheme.typography.labelSmall, color = Color(0xFF888888))
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .width(2.dp)
                    .fillMaxHeight()
                    .background(statusColor, RoundedCornerShape(1.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = appointment.clientName, style = MaterialTheme.typography.titleMedium, color = Color(0xFF1A1A1A))
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = appointment.serviceName, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF666666))
            }

            Box {
                LiquidGlassCard(
                    backdrop = backdrop,
                    shape = RoundedCornerShape(10.dp),
                    tintColor = statusColor,
                    tintAlpha = 0.25f,
                    modifier = Modifier.clickable { showStatusMenu = true }
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = statusColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                GlassDropdown(
                    expanded = showStatusMenu,
                    onDismissRequest = { showStatusMenu = false }
                ) {
                    AppointmentStatus.entries.forEachIndexed { index, status ->
                        GlassDropdownItem(
                            onClick = { onStatusChange(status); showStatusMenu = false },
                            text = {
                                Text(
                                    text = when (status) {
                                        AppointmentStatus.ACTIVE -> "Активна"
                                        AppointmentStatus.COMPLETED -> "Завершена"
                                        AppointmentStatus.CANCELLED -> "Отменена"
                                    }
                                )
                            },
                            showDivider = index != AppointmentStatus.entries.lastIndex
                        )
                    }
                }
            }
        }
    }
}

private fun monthName(month: Int): String = when (month) {
    1 -> "янв"; 2 -> "фев"; 3 -> "мар"; 4 -> "апр"
    5 -> "май"; 6 -> "июн"; 7 -> "июл"; 8 -> "авг"
    9 -> "сен"; 10 -> "окт"; 11 -> "ноя"; 12 -> "дек"
    else -> ""
}
