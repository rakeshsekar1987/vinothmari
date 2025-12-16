package com.expensewise.ui.screens.importdata

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.expensewise.data.repository.TransactionRepository
import com.expensewise.data.source.ocr.StatementParser
import com.expensewise.data.source.ocr.TextRecognitionService
import com.expensewise.data.source.sms.SmsParser
import com.expensewise.data.source.sms.SmsReader
import com.expensewise.domain.model.*
import com.expensewise.ui.theme.*
import com.expensewise.util.CurrencyFormatter
import com.expensewise.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class ImportUiState(
    val isLoading: Boolean = false,
    val hasSmsPermission: Boolean = false,
    val parsedTransactions: List<Transaction> = emptyList(),
    val selectedTransactions: Set<Long> = emptySet(),
    val importSource: ImportSource? = null,
    val importProgress: Float = 0f,
    val importStatus: String = "",
    val isImportComplete: Boolean = false,
    val error: String? = null
)

enum class ImportSource {
    SMS,
    IMAGE,
    PDF
}

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val smsReader: SmsReader,
    private val smsParser: SmsParser,
    private val textRecognitionService: TextRecognitionService,
    private val statementParser: StatementParser,
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()
    
    fun setHasSmsPermission(hasPermission: Boolean) {
        _uiState.update { it.copy(hasSmsPermission = hasPermission) }
    }
    
    fun scanSms() {
        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    isLoading = true, 
                    importSource = ImportSource.SMS,
                    importStatus = "Scanning SMS..."
                )
            }
            
            try {
                // Read SMS from last 30 days
                val thirtyDaysAgo = System.currentTimeMillis() - (30L * 24 * 60 * 60 * 1000)
                val messages = smsReader.readBankSms(fromDate = thirtyDaysAgo)
                
                _uiState.update { it.copy(importStatus = "Parsing ${messages.size} messages...") }
                
                val transactions = messages.mapNotNull { sms ->
                    val parsed = smsParser.parseSms(sms)
                    parsed?.let {
                        Transaction(
                            id = System.currentTimeMillis() + sms.id,
                            amount = it.amount,
                            description = it.merchant ?: "Bank Transaction",
                            category = smsParser.guessCategory(it.merchant),
                            type = it.type,
                            paymentMethod = if (it.upiId != null) PaymentMethod.UPI else PaymentMethod.NET_BANKING,
                            merchant = it.merchant,
                            dateTime = it.dateTime,
                            isAutoDetected = true,
                            sourceType = SourceType.SMS
                        )
                    }
                }
                
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        parsedTransactions = transactions,
                        selectedTransactions = transactions.map { t -> t.id }.toSet(),
                        importStatus = "Found ${transactions.size} transactions"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun processImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    isLoading = true, 
                    importSource = ImportSource.IMAGE,
                    importStatus = "Processing image..."
                )
            }
            
            try {
                val text = textRecognitionService.recognizeTextFromImage(uri)
                
                _uiState.update { it.copy(importStatus = "Extracting transactions...") }
                
                val statementTransactions = statementParser.parseStatementText(text)
                val transactions = statementTransactions.map { st ->
                    statementParser.convertToTransaction(st).copy(
                        id = System.currentTimeMillis() + statementTransactions.indexOf(st),
                        sourceType = SourceType.OCR_IMAGE
                    )
                }
                
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        parsedTransactions = transactions,
                        selectedTransactions = transactions.map { t -> t.id }.toSet(),
                        importStatus = "Found ${transactions.size} transactions"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun processPdf(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { 
                it.copy(
                    isLoading = true, 
                    importSource = ImportSource.PDF,
                    importStatus = "Processing PDF..."
                )
            }
            
            try {
                val pages = textRecognitionService.recognizeTextFromPdf(uri)
                val allText = pages.joinToString("\n")
                
                _uiState.update { it.copy(importStatus = "Extracting transactions...") }
                
                val statementTransactions = statementParser.parseStatementText(allText)
                val transactions = statementTransactions.map { st ->
                    statementParser.convertToTransaction(st).copy(
                        id = System.currentTimeMillis() + statementTransactions.indexOf(st),
                        sourceType = SourceType.OCR_PDF
                    )
                }
                
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        parsedTransactions = transactions,
                        selectedTransactions = transactions.map { t -> t.id }.toSet(),
                        importStatus = "Found ${transactions.size} transactions"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun toggleTransactionSelection(transactionId: Long) {
        _uiState.update { state ->
            val newSelection = if (transactionId in state.selectedTransactions) {
                state.selectedTransactions - transactionId
            } else {
                state.selectedTransactions + transactionId
            }
            state.copy(selectedTransactions = newSelection)
        }
    }
    
    fun selectAll() {
        _uiState.update { state ->
            state.copy(selectedTransactions = state.parsedTransactions.map { it.id }.toSet())
        }
    }
    
    fun deselectAll() {
        _uiState.update { it.copy(selectedTransactions = emptySet()) }
    }
    
    fun importSelected() {
        viewModelScope.launch {
            val state = _uiState.value
            val selected = state.parsedTransactions.filter { it.id in state.selectedTransactions }
            
            if (selected.isEmpty()) return@launch
            
            _uiState.update { it.copy(isLoading = true, importStatus = "Importing...") }
            
            try {
                // Reset IDs for proper insertion
                val toInsert = selected.map { it.copy(id = 0) }
                transactionRepository.addTransactions(toInsert)
                
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isImportComplete = true,
                        importStatus = "Imported ${selected.size} transactions"
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
    
    fun reset() {
        _uiState.value = ImportUiState(hasSmsPermission = _uiState.value.hasSmsPermission)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    
    // Check SMS permission
    LaunchedEffect(Unit) {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
        viewModel.setHasSmsPermission(hasPermission)
    }
    
    // Permission launcher
    val smsPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.setHasSmsPermission(isGranted)
        if (isGranted) {
            viewModel.scanSms()
        }
    }
    
    // Image picker
    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.processImage(it) }
    }
    
    // PDF picker
    val pdfPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.processPdf(it) }
    }
    
    LaunchedEffect(uiState.isImportComplete) {
        if (uiState.isImportComplete) {
            // Could show a success message and navigate back
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Import Data") },
                navigationIcon = {
                    IconButton(onClick = {
                        if (uiState.parsedTransactions.isNotEmpty()) {
                            viewModel.reset()
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(
                            if (uiState.parsedTransactions.isNotEmpty()) Icons.Default.ArrowBack 
                            else Icons.Default.Close,
                            "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(uiState.importStatus)
                }
            }
        } else if (uiState.parsedTransactions.isEmpty()) {
            // Import Options
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Text(
                        "Import Transactions",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Choose a method to import your transactions",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
                
                item {
                    ImportOptionCard(
                        icon = Icons.Outlined.Sms,
                        title = "Scan SMS",
                        description = "Automatically detect bank transactions from your SMS",
                        onClick = {
                            if (uiState.hasSmsPermission) {
                                viewModel.scanSms()
                            } else {
                                smsPermissionLauncher.launch(Manifest.permission.READ_SMS)
                            }
                        },
                        color = Blue500
                    )
                }
                
                item {
                    ImportOptionCard(
                        icon = Icons.Outlined.Image,
                        title = "Upload Image",
                        description = "Import from bank statement screenshot or photo",
                        onClick = { imagePickerLauncher.launch("image/*") },
                        color = Teal500
                    )
                }
                
                item {
                    ImportOptionCard(
                        icon = Icons.Outlined.PictureAsPdf,
                        title = "Upload PDF",
                        description = "Import from PDF bank statement",
                        onClick = { pdfPickerLauncher.launch("application/pdf") },
                        color = CategoryFood
                    )
                }
                
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Security,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    "Your data stays on your device",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    "All processing happens locally. We never upload your financial data to any server.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Show parsed transactions
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                // Header with selection controls
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${uiState.selectedTransactions.size} of ${uiState.parsedTransactions.size} selected",
                        style = MaterialTheme.typography.titleSmall
                    )
                    
                    Row {
                        TextButton(onClick = { viewModel.selectAll() }) {
                            Text("Select All")
                        }
                        TextButton(onClick = { viewModel.deselectAll() }) {
                            Text("Deselect All")
                        }
                    }
                }
                
                // Transactions list
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.parsedTransactions) { transaction ->
                        ImportTransactionItem(
                            transaction = transaction,
                            isSelected = transaction.id in uiState.selectedTransactions,
                            onToggleSelection = { viewModel.toggleTransactionSelection(transaction.id) }
                        )
                    }
                }
                
                // Import button
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.reset() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        
                        Button(
                            onClick = { viewModel.importSelected() },
                            modifier = Modifier.weight(1f),
                            enabled = uiState.selectedTransactions.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Import (${uiState.selectedTransactions.size})")
                        }
                    }
                }
            }
        }
        
        // Error snackbar
        uiState.error?.let { error ->
            // Show error
        }
    }
}

@Composable
fun ImportOptionCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit,
    color: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(color.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(28.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            
            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
    }
}

@Composable
fun ImportTransactionItem(
    transaction: Transaction,
    isSelected: Boolean,
    onToggleSelection: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleSelection),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) 
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = isSelected,
                onCheckedChange = { onToggleSelection() }
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        getCategoryColor(transaction.category.id).copy(alpha = 0.1f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(transaction.category.icon)
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    transaction.description,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    "${transaction.category.name} • ${DateUtils.formatDate(transaction.dateTime.toLocalDate())}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            
            Text(
                CurrencyFormatter.formatWithSign(
                    transaction.amount,
                    transaction.type == TransactionType.EXPENSE
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (transaction.type == TransactionType.EXPENSE) ExpenseColor else IncomeColor
            )
        }
    }
}
