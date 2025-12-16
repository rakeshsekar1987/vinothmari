package com.expensewise.data.source.sms

import com.expensewise.domain.model.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.regex.Pattern
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsParser @Inject constructor() {
    
    data class ParsedTransaction(
        val amount: Double,
        val type: TransactionType,
        val merchant: String?,
        val accountLast4: String?,
        val upiId: String?,
        val referenceNumber: String?,
        val balance: Double?,
        val dateTime: LocalDateTime
    )
    
    fun parseSms(sms: SmsReader.SmsMessage): ParsedTransaction? {
        val body = sms.body.uppercase()
        
        // Try to parse with different patterns
        return tryParseDebitCredit(sms.body, sms.date)
            ?: tryParseUpiTransaction(sms.body, sms.date)
            ?: tryParseWalletTransaction(sms.body, sms.date)
    }
    
    private fun tryParseDebitCredit(body: String, timestamp: Long): ParsedTransaction? {
        for (pattern in DEBIT_CREDIT_PATTERNS) {
            val matcher = pattern.matcher(body)
            if (matcher.find()) {
                val amount = parseAmount(matcher.group(1) ?: return null)
                val transactionType = when {
                    body.uppercase().contains("DEBIT") || 
                    body.uppercase().contains("DEBITED") ||
                    body.uppercase().contains("SPENT") ||
                    body.uppercase().contains("PAID") -> TransactionType.EXPENSE
                    body.uppercase().contains("CREDIT") || 
                    body.uppercase().contains("CREDITED") ||
                    body.uppercase().contains("RECEIVED") -> TransactionType.INCOME
                    else -> TransactionType.EXPENSE
                }
                
                val accountLast4 = extractAccountLast4(body)
                val merchant = extractMerchant(body)
                val balance = extractBalance(body)
                val refNumber = extractReferenceNumber(body)
                
                return ParsedTransaction(
                    amount = amount,
                    type = transactionType,
                    merchant = merchant,
                    accountLast4 = accountLast4,
                    upiId = null,
                    referenceNumber = refNumber,
                    balance = balance,
                    dateTime = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(timestamp),
                        ZoneId.systemDefault()
                    )
                )
            }
        }
        return null
    }
    
    private fun tryParseUpiTransaction(body: String, timestamp: Long): ParsedTransaction? {
        for (pattern in UPI_PATTERNS) {
            val matcher = pattern.matcher(body)
            if (matcher.find()) {
                val amount = parseAmount(matcher.group(1) ?: return null)
                val counterparty = matcher.group(2)?.trim()
                
                val transactionType = when {
                    body.uppercase().contains("PAID") ||
                    body.uppercase().contains("SENT") ||
                    body.uppercase().contains("DEBITED") -> TransactionType.EXPENSE
                    body.uppercase().contains("RECEIVED") ||
                    body.uppercase().contains("CREDITED") -> TransactionType.INCOME
                    else -> TransactionType.EXPENSE
                }
                
                val upiId = extractUpiId(body)
                val refNumber = extractReferenceNumber(body)
                
                return ParsedTransaction(
                    amount = amount,
                    type = transactionType,
                    merchant = counterparty,
                    accountLast4 = null,
                    upiId = upiId,
                    referenceNumber = refNumber,
                    balance = null,
                    dateTime = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(timestamp),
                        ZoneId.systemDefault()
                    )
                )
            }
        }
        return null
    }
    
    private fun tryParseWalletTransaction(body: String, timestamp: Long): ParsedTransaction? {
        for (pattern in WALLET_PATTERNS) {
            val matcher = pattern.matcher(body)
            if (matcher.find()) {
                val amount = parseAmount(matcher.group(1) ?: return null)
                
                val transactionType = when {
                    body.uppercase().contains("PAID") ||
                    body.uppercase().contains("SPENT") ||
                    body.uppercase().contains("DEBITED") -> TransactionType.EXPENSE
                    body.uppercase().contains("ADDED") ||
                    body.uppercase().contains("RECEIVED") ||
                    body.uppercase().contains("CREDITED") ||
                    body.uppercase().contains("CASHBACK") -> TransactionType.INCOME
                    else -> TransactionType.EXPENSE
                }
                
                val merchant = extractMerchant(body)
                
                return ParsedTransaction(
                    amount = amount,
                    type = transactionType,
                    merchant = merchant,
                    accountLast4 = null,
                    upiId = null,
                    referenceNumber = null,
                    balance = null,
                    dateTime = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(timestamp),
                        ZoneId.systemDefault()
                    )
                )
            }
        }
        return null
    }
    
    private fun parseAmount(amountStr: String): Double {
        return amountStr
            .replace(",", "")
            .replace("INR", "")
            .replace("Rs.", "")
            .replace("Rs", "")
            .replace("₹", "")
            .trim()
            .toDoubleOrNull() ?: 0.0
    }
    
    private fun extractAccountLast4(body: String): String? {
        val pattern = Pattern.compile("(?:A/C|A/c|Acct|Account)\\s*(?:no\\.?)?\\s*[Xx*]+\\s*(\\d{4})", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(body)
        return if (matcher.find()) matcher.group(1) else null
    }
    
    private fun extractMerchant(body: String): String? {
        // Try to find merchant name patterns
        val patterns = listOf(
            Pattern.compile("(?:at|to|from|@)\\s+([A-Za-z][A-Za-z0-9\\s]{2,30}?)(?:\\s+on|\\.|,|\\s+ref)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:VPA|UPI):\\s*([a-zA-Z0-9.@]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?:Info|Txn):\\s*([A-Za-z][A-Za-z0-9\\s]{2,30})", Pattern.CASE_INSENSITIVE)
        )
        
        for (pattern in patterns) {
            val matcher = pattern.matcher(body)
            if (matcher.find()) {
                return matcher.group(1)?.trim()?.take(50)
            }
        }
        
        // Try to match known merchants
        for ((merchantPattern, _) in MERCHANT_CATEGORY_MAP) {
            if (body.uppercase().contains(merchantPattern)) {
                return merchantPattern.lowercase().replaceFirstChar { it.uppercase() }
            }
        }
        
        return null
    }
    
    private fun extractBalance(body: String): Double? {
        val pattern = Pattern.compile("(?:Avl|Available|Bal|Balance)[.:]?\\s*(?:Rs\\.?|INR)?\\s*([\\d,]+\\.?\\d*)", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(body)
        return if (matcher.find()) parseAmount(matcher.group(1) ?: return null) else null
    }
    
    private fun extractReferenceNumber(body: String): String? {
        val pattern = Pattern.compile("(?:Ref|TxnId|UTR|RefNo|Txn)[.:\\s]*([A-Za-z0-9]{6,20})", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(body)
        return if (matcher.find()) matcher.group(1) else null
    }
    
    private fun extractUpiId(body: String): String? {
        val pattern = Pattern.compile("([a-zA-Z0-9.\\-_]+@[a-zA-Z]+)", Pattern.CASE_INSENSITIVE)
        val matcher = pattern.matcher(body)
        return if (matcher.find()) matcher.group(1) else null
    }
    
    fun guessCategory(merchant: String?): Category {
        if (merchant == null) return Category.getById(15) // Others
        
        val upperMerchant = merchant.uppercase()
        
        for ((pattern, categoryId) in MERCHANT_CATEGORY_MAP) {
            if (upperMerchant.contains(pattern)) {
                return Category.getById(categoryId)
            }
        }
        
        return Category.getById(15) // Others
    }
    
    companion object {
        // Patterns for different bank SMS formats
        val DEBIT_CREDIT_PATTERNS = listOf(
            // HDFC Bank
            Pattern.compile("Rs\\.?\\s*([\\d,]+\\.?\\d*)\\s*(?:debited|credited)", Pattern.CASE_INSENSITIVE),
            // ICICI Bank
            Pattern.compile("INR\\s*([\\d,]+\\.?\\d*)\\s*(?:debited|credited)", Pattern.CASE_INSENSITIVE),
            // SBI
            Pattern.compile("Rs\\.?\\s*([\\d,]+\\.?\\d*)\\s*(?:Debited|Credited)", Pattern.CASE_INSENSITIVE),
            // Axis Bank
            Pattern.compile("INR\\s*([\\d,]+\\.?\\d*)\\s*(?:is\\s+)?(?:debited|credited)", Pattern.CASE_INSENSITIVE),
            // Generic pattern
            Pattern.compile("(?:Rs\\.?|INR|₹)\\s*([\\d,]+\\.?\\d*)", Pattern.CASE_INSENSITIVE)
        )
        
        val UPI_PATTERNS = listOf(
            Pattern.compile("(?:paid|sent)\\s+Rs\\.?\\s*([\\d,]+\\.?\\d*)\\s+to\\s+([\\w\\s]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("received\\s+Rs\\.?\\s*([\\d,]+\\.?\\d*)\\s+from\\s+([\\w\\s]+)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("UPI.*?Rs\\.?\\s*([\\d,]+\\.?\\d*)", Pattern.CASE_INSENSITIVE)
        )
        
        val WALLET_PATTERNS = listOf(
            Pattern.compile("(?:Paytm|PhonePe|GPay|Amazon Pay).*?Rs\\.?\\s*([\\d,]+\\.?\\d*)", Pattern.CASE_INSENSITIVE)
        )
        
        // Merchant to Category mapping
        val MERCHANT_CATEGORY_MAP = mapOf(
            // Food & Dining
            "SWIGGY" to 1L,
            "ZOMATO" to 1L,
            "DOMINOS" to 1L,
            "MCDONALDS" to 1L,
            "KFC" to 1L,
            "PIZZA HUT" to 1L,
            "STARBUCKS" to 1L,
            "CAFE COFFEE DAY" to 1L,
            "CCD" to 1L,
            "SUBWAY" to 1L,
            "BURGER KING" to 1L,
            
            // Transportation
            "UBER" to 2L,
            "OLA" to 2L,
            "RAPIDO" to 2L,
            "IRCTC" to 2L,
            "REDBUS" to 2L,
            "MAKEMYTRIP" to 2L,
            "YATRA" to 2L,
            "GOIBIBO" to 2L,
            "PETROL" to 2L,
            "FUEL" to 2L,
            "HP" to 2L,
            "IOCL" to 2L,
            "BPCL" to 2L,
            
            // Shopping
            "AMAZON" to 3L,
            "FLIPKART" to 3L,
            "MYNTRA" to 3L,
            "AJIO" to 3L,
            "NYKAA" to 3L,
            "SNAPDEAL" to 3L,
            "SHOPCLUES" to 3L,
            "TATA CLIQ" to 3L,
            "RELIANCE" to 3L,
            "DMART" to 3L,
            "BIG BAZAAR" to 3L,
            "LIFESTYLE" to 3L,
            "PANTALOONS" to 3L,
            "WESTSIDE" to 3L,
            "SHOPPERS STOP" to 3L,
            
            // Bills & Utilities
            "AIRTEL" to 4L,
            "JIO" to 4L,
            "VODAFONE" to 4L,
            "VI" to 4L,
            "BSNL" to 4L,
            "ELECTRICITY" to 4L,
            "BESCOM" to 4L,
            "WATER" to 4L,
            "GAS" to 4L,
            "TATA POWER" to 4L,
            "ADANI" to 4L,
            "INTERNET" to 4L,
            "BROADBAND" to 4L,
            "ACT FIBERNET" to 4L,
            
            // Entertainment
            "NETFLIX" to 5L,
            "SPOTIFY" to 5L,
            "HOTSTAR" to 5L,
            "DISNEY" to 5L,
            "PRIME VIDEO" to 5L,
            "YOUTUBE" to 5L,
            "BOOKMYSHOW" to 5L,
            "PAYTM MOVIE" to 5L,
            "INOX" to 5L,
            "PVR" to 5L,
            "CINEPOLIS" to 5L,
            
            // Healthcare
            "APOLLO" to 6L,
            "MEDPLUS" to 6L,
            "PHARMEASY" to 6L,
            "NETMEDS" to 6L,
            "1MG" to 6L,
            "PRACTO" to 6L,
            "HOSPITAL" to 6L,
            "CLINIC" to 6L,
            "PHARMACY" to 6L,
            "MEDICAL" to 6L,
            
            // Education
            "BYJU" to 7L,
            "UNACADEMY" to 7L,
            "COURSERA" to 7L,
            "UDEMY" to 7L,
            "UPGRAD" to 7L,
            "SCHOOL" to 7L,
            "COLLEGE" to 7L,
            "UNIVERSITY" to 7L,
            "TUITION" to 7L,
            
            // Travel
            "MAKEMYTRIP" to 8L,
            "CLEARTRIP" to 8L,
            "EXPEDIA" to 8L,
            "OYO" to 8L,
            "TREEBO" to 8L,
            "FABHOTEL" to 8L,
            "AIRBNB" to 8L,
            "BOOKING.COM" to 8L,
            "HOTEL" to 8L,
            "RESORT" to 8L,
            
            // Groceries
            "BIGBASKET" to 9L,
            "GROFERS" to 9L,
            "BLINKIT" to 9L,
            "INSTAMART" to 9L,
            "ZEPTO" to 9L,
            "DUNZO" to 9L,
            "JIOMART" to 9L,
            "GROCERY" to 9L,
            "SUPERMARKET" to 9L
        )
    }
}
