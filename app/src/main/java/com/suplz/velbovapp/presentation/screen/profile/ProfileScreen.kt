package com.suplz.velbovapp.presentation.screen.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.suplz.velbovapp.domain.model.Booking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect {
            if (it is ProfileEffect.NavigateToLogin) onLogout()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.processCommand(ProfileCommand.Logout) }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Данные пользователя", style = MaterialTheme.typography.titleMedium)

                        if (!state.isEditing) {
                            IconButton(onClick = { viewModel.processCommand(ProfileCommand.EnterEditMode) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit")
                            }
                        } else {
                            Row {
                                IconButton(onClick = { viewModel.processCommand(ProfileCommand.SaveProfile) }) {
                                    Icon(Icons.Default.Done, contentDescription = "Save", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { viewModel.processCommand(ProfileCommand.CancelEditMode) }) {
                                    Icon(Icons.Default.Close, contentDescription = "Cancel", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (state.isEditing) {
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.editName,
                            onValueChange = { viewModel.processCommand(ProfileCommand.InputEditName(it)) },
                            label = { Text("Имя") },
                            singleLine = true,
                            isError = state.editError != null
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            modifier = Modifier.fillMaxWidth(),
                            value = state.editPhone,
                            onValueChange = { viewModel.processCommand(ProfileCommand.InputEditPhone(it)) },
                            label = { Text("Телефон") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true
                        )

                        if (state.editError != null) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = state.editError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }

                        state.user?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = it.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        state.user?.let { user ->
                            Text(text = user.name, style = MaterialTheme.typography.headlineSmall)
                            Text(text = user.email, style = MaterialTheme.typography.bodyMedium)
                            Text(text = user.phone, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Активные") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("История") })
            }

            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val list = if (selectedTab == 0) state.activeBookings else state.historyBookings

                if (list.isEmpty()) {
                    item {
                        Text(
                            text = if (selectedTab == 0) "Нет активных записей" else "История пуста",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                items(list) { booking ->
                    BookingCard(
                        booking = booking,
                        isHistory = selectedTab == 1,
                        onCancel = { viewModel.processCommand(ProfileCommand.CancelBooking(it)) }
                    )
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: Booking, isHistory: Boolean, onCancel: (Long) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(text = booking.serviceName, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(text = "Мастер: ${booking.masterName}")
            Text(text = "Дата: ${booking.bookingTime.toLocalDate()} ${booking.bookingTime.toLocalTime()}")
            Text(text = "Цена: ${booking.servicePrice} ₽")

            if (!isHistory) {
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(
                        onClick = { onCancel(booking.id) },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Отменить")
                    }
                }
            } else {
                Spacer(Modifier.height(4.dp))
                Text(text = "Статус: ${booking.status.label}", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}