package com.expensewise.data.source.ocr

import com.expensewise.data.source.sms.SmsParser
import com.expensewise.domain.model.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StatementParser @Inject constructor(
    private val smsParser: SmsParser
) {
    
    data class StatementTransaction(
        val date: LocalDate,
        val description: String,
        val amount: Double,
        val type: TransactionType,
        val balance: Double?
    )
    
    fun parseStatementText(text: String): List<StatementTransaction> {
        val transactions = mutableListOf<StatementTransaction>()
        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        
        // Try different parsing strategies
        transactions.addAll(parseTableFormat(lines))
        
        if (transactions.isEmpty()) {
            transactions.addAll(parseNarrativeFormat(text))
        }
        
        return transactions.distinctBy { "${it.date}-${it.amount}-${it.description}" }
    }
    
    private fun parseTableFormat(lines: List<String>): List<StatementTransaction> {
        val transactions = mutableListOf<StatementTransaction>()
        
        for (line in lines) {
            val transaction = tryParseTransactionLine(line)
            if (transaction != null) {
                transactions.add(transaction)
            }
        }
        
        return transactions
    }
    
    private fun tryParseTransactionLine(line: String): StatementTransaction? {
        // Pattern: Date | Description | Debit | Credit | Balance
        // Common bank statement formats
        
        for (pattern in TRANSACTION_LINE_PATTERNS) {
            val matcher = pattern.matcher(line)
            if (matcher.find()) {
                try {
                    val dateStr = matcher.group(1) ?: continue
                    val description = matcher.group(2)?.trim() ?: "Unknown"
                    val debitStr = matcher.group(3)?.replace(",", "")?.trim()
                    val creditStr = matcher.group(4)?.replace(",", "")?.trim()
                    val balanceStr = matcher.group(5)?.replace(",", "")?.trim()
                    
                    val date = parseDate(dateStr) ?: continue
                    
                    val debit = debitStr?.toDoubleOrNull() ?: 0.0
                    val credit = creditStr?.toDoubleOrNull() ?: 0.0
                    val balance = balanceStr?.toDoubleOrNull()
                    
                    val (amount, type) = when {
                        debit > 0 -> debit to TransactionType.EXPENSE
                        credit > 0 -> credit to TransactionType.INCOME
                        else -> continue
                    }
                    
                    return StatementTransaction(
                        date = date,
                        description = description.take(100),
                        amount = amount,
                        type = type,
                        balance = balance
                    )
                } catch (e: Exception) {
                    continue
                }
            }
        }
        
        return null
    }
    
    private fun parseNarrativeFormat(text: String): List<StatementTransaction> {
        val transactions = mutableListOf<StatementTransaction>()
        
        // Find all amounts with context
        val amountPattern = Pattern.compile(
            "(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})?[^\\d]*" +
            "(?:Rs\\.?|INR|₹)?\\s*([\\d,]+\\.?\\d{0,2})\\s*" +
            "(?:Dr|Cr|DEBIT|CREDIT)?",
            Pattern.CASE_INSENSITIVE
        )
        
        val matcher = amountPattern.matcher(text)
        
        while (matcher.find()) {
            try {
                val dateStr = matcher.group(1)
                val amountStr = matcher.group(2)?.replace(",", "") ?: continue
                
                val amount = amountStr.toDoubleOrNull() ?: continue
                if (amount < 1 || amount > 10000000) continue // Filter unreasonable amounts
                
                val date = dateStr?.let { parseDate(it) } ?: LocalDate.now()
                
                // Determine transaction type from context
                val contextStart = maxOf(0, matcher.start() - 50)
                val contextEnd = minOf(text.length, matcher.end() + 50)
                val context = text.substring(contextStart, contextEnd).uppercase()
                
                val type = when {
                    context.contains("DEBIT") || 
                    context.contains("DR") ||
                    context.contains("PAID") ||
                    context.contains("TRANSFER TO") ||
                    context.contains("WITHDRAWAL") -> TransactionType.EXPENSE
                    context.contains("CREDIT") ||
                    context.contains("CR") ||
                    context.contains("RECEIVED") ||
                    context.contains("TRANSFER FROM") ||
                    context.contains("DEPOSIT") -> TransactionType.INCOME
                    else -> TransactionType.EXPENSE
                }
                
                // Extract description from context
                val descPattern = Pattern.compile("(?:to|from|at|info|ref)\\s*:?\\s*([A-Za-z][A-Za-z0-9\\s]{2,40})", Pattern.CASE_INSENSITIVE)
                val descMatcher = descPattern.matcher(context)
                val description = if (descMatcher.find()) {
                    descMatcher.group(1)?.trim() ?: "Bank Transaction"
                } else {
                    "Bank Transaction"
                }
                
                transactions.add(
                    StatementTransaction(
                        date = date,
                        description = description,
                        amount = amount,
                        type = type,
                        balance = null
                    )
                )
            } catch (e: Exception) {
                continue
            }
        }
        
        return transactions
    }
    
    private fun parseDate(dateStr: String): LocalDate? {
        val formatters = listOf(
            DateTimeFormatter.ofPattern("dd/MM/yyyy"),
            DateTimeFormatter.ofPattern("dd-MM-yyyy"),
            DateTimeFormatter.ofPattern("dd/MM/yy"),
            DateTimeFormatter.ofPattern("dd-MM-yy"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd"),
            DateTimeFormatter.ofPattern("MM/dd/yyyy"),
            DateTimeFormatter.ofPattern("dd MMM yyyy"),
            DateTimeFormatter.ofPattern("dd MMM yy")
        )
        
        for (formatter in formatters) {
            try {
                return LocalDate.parse(dateStr.trim(), formatter)
            } catch (e: DateTimeParseException) {
                continue
            }
        }
        
        return null
    }
    
    fun convertToTransaction(
        statementTransaction: StatementTransaction,
        paymentMethod: PaymentMethod = PaymentMethod.NET_BANKING
    ): Transaction {
        val category = smsParser.guessCategory(statementTransaction.description)
        
        return Transaction(
            amount = statementTransaction.amount,
            description = statementTransaction.description,
            category = category,
            type = statementTransaction.type,
            paymentMethod = paymentMethod,
            merchant = extractMerchantFromDescription(statementTransaction.description),
            dateTime = LocalDateTime.of(statementTransaction.date, LocalTime.NOON),
            isAutoDetected = true,
            sourceType = SourceType.OCR_PDF
        )
    }
    
    private fun extractMerchantFromDescription(description: String): String? {
        // Try to extract merchant name from common patterns
        val patterns = listOf(
            Pattern.compile("(?:to|from|at)\\s+([A-Za-z][A-Za-z0-9\\s]{2,30})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("UPI[-/]([A-Za-z]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("IMPS[-/]([A-Za-z]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("NEFT[-/]([A-Za-z]+)", Pattern.CASE_INSENSITIVE)
        )
        
        for (pattern in patterns) {
            val matcher = pattern.matcher(description)
            if (matcher.find()) {
                return matcher.group(1)?.trim()?.take(50)
            }
        }
        
        return null
    }
    
    companion object {
        // Patterns for parsing transaction lines from bank statements
        val TRANSACTION_LINE_PATTERNS = listOf(
            // Date | Description | Debit | Credit | Balance
            Pattern.compile(
                "(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\s+" +
                "(.{10,60})\\s+" +
                "([\\d,]+\\.?\\d{0,2})?\\s+" +
                "([\\d,]+\\.?\\d{0,2})?\\s+" +
                "([\\d,]+\\.?\\d{0,2})?"
            ),
            // Date | Description | Amount | Type
            Pattern.compile(
                "(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\s+" +
                "(.{10,60})\\s+" +
                "([\\d,]+\\.?\\d{0,2})\\s+" +
                "(Dr|Cr|DEBIT|CREDIT)",
                Pattern.CASE_INSENSITIVE
            ),
            // Simple: Date Description Amount
            Pattern.compile(
                "(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})\\s+" +
                "(.{5,50})\\s+" +
                "([\\d,]+\\.?\\d{0,2})"
            )
        )
    }
}
