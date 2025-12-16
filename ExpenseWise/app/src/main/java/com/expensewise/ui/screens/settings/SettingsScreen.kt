package com.expensewise.ui.screens.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isDarkMode: Boolean = false,
    val enableSmsScanning: Boolean = true,
    val enableAutoCategories: Boolean = true,
    val defaultPaymentMethod: String = "UPI",
    val currencySymbol: String = "₹"
)

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {
    
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()
    
    fun toggleDarkMode() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }
    
    fun toggleSmsScanning() {
        _uiState.update { it.copy(enableSmsScanning = !it.enableSmsScanning) }
    }
    
    fun toggleAutoCategories() {
        _uiState.update { it.copy(enableAutoCategories = !it.enableAutoCategories) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel(),
    onNavigateToCategories: () -> Unit,
    onNavigateToBudget: () -> Unit,
    onNavigateToImport: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // General Section
            item {
                SettingsSectionHeader("General")
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.DarkMode,
                    title = "Dark Mode",
                    subtitle = "Switch to dark theme",
                    trailing = {
                        Switch(
                            checked = uiState.isDarkMode,
                            onCheckedChange = { viewModel.toggleDarkMode() }
                        )
                    }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Category,
                    title = "Categories",
                    subtitle = "Manage expense categories",
                    onClick = onNavigateToCategories
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.AccountBalanceWallet,
                    title = "Budget",
                    subtitle = "Set monthly budgets",
                    onClick = onNavigateToBudget
                )
            }
            
            // Data Import Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionHeader("Data Import")
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Sms,
                    title = "SMS Scanning",
                    subtitle = "Auto-detect bank transactions from SMS",
                    trailing = {
                        Switch(
                            checked = uiState.enableSmsScanning,
                            onCheckedChange = { viewModel.toggleSmsScanning() }
                        )
                    }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.AutoAwesome,
                    title = "Auto-Categorization",
                    subtitle = "Automatically categorize imported transactions",
                    trailing = {
                        Switch(
                            checked = uiState.enableAutoCategories,
                            onCheckedChange = { viewModel.toggleAutoCategories() }
                        )
                    }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.CloudDownload,
                    title = "Import Data",
                    subtitle = "Import from SMS, images, or PDF",
                    onClick = onNavigateToImport
                )
            }
            
            // Data Management Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionHeader("Data Management")
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Backup,
                    title = "Backup Data",
                    subtitle = "Export all your data",
                    onClick = { /* Handle backup */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Restore,
                    title = "Restore Data",
                    subtitle = "Import from backup file",
                    onClick = { /* Handle restore */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.DeleteForever,
                    title = "Clear All Data",
                    subtitle = "Remove all transactions and settings",
                    onClick = { /* Handle clear with confirmation */ },
                    isDestructive = true
                )
            }
            
            // About Section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                SettingsSectionHeader("About")
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Info,
                    title = "About ExpenseWise",
                    subtitle = "Version 1.0.0",
                    onClick = { /* Show about dialog */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.PrivacyTip,
                    title = "Privacy Policy",
                    subtitle = "How we handle your data",
                    onClick = { /* Open privacy policy */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Star,
                    title = "Rate the App",
                    subtitle = "Share your feedback",
                    onClick = { /* Open Play Store */ }
                )
            }
            
            item {
                SettingsItem(
                    icon = Icons.Outlined.Feedback,
                    title = "Send Feedback",
                    subtitle = "Help us improve",
                    onClick = { /* Open feedback form */ }
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
    isDestructive: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (isDestructive) 
                    MaterialTheme.colorScheme.error 
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = if (isDestructive) 
                        MaterialTheme.colorScheme.error 
                    else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            if (trailing != null) {
                trailing()
            } else if (onClick != null) {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
            }
        }
    }
}
