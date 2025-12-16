package com.expensewise.data.source.sms

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.Telephony
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SmsReader @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    data class SmsMessage(
        val id: Long,
        val address: String,
        val body: String,
        val date: Long,
        val type: Int
    )
    
    suspend fun readBankSms(
        fromDate: Long? = null,
        toDate: Long? = null
    ): List<SmsMessage> = withContext(Dispatchers.IO) {
        val smsList = mutableListOf<SmsMessage>()
        
        val selection = buildString {
            // Filter by bank sender IDs
            append("(")
            BANK_SENDER_PATTERNS.forEachIndexed { index, pattern ->
                if (index > 0) append(" OR ")
                append("address LIKE '%$pattern%'")
            }
            append(")")
            
            // Add date filters
            fromDate?.let { append(" AND date >= $it") }
            toDate?.let { append(" AND date <= $it") }
        }
        
        val cursor: Cursor? = context.contentResolver.query(
            Telephony.Sms.CONTENT_URI,
            arrayOf(
                Telephony.Sms._ID,
                Telephony.Sms.ADDRESS,
                Telephony.Sms.BODY,
                Telephony.Sms.DATE,
                Telephony.Sms.TYPE
            ),
            selection,
            null,
            "${Telephony.Sms.DATE} DESC"
        )
        
        cursor?.use {
            val idIndex = it.getColumnIndexOrThrow(Telephony.Sms._ID)
            val addressIndex = it.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
            val bodyIndex = it.getColumnIndexOrThrow(Telephony.Sms.BODY)
            val dateIndex = it.getColumnIndexOrThrow(Telephony.Sms.DATE)
            val typeIndex = it.getColumnIndexOrThrow(Telephony.Sms.TYPE)
            
            while (it.moveToNext()) {
                smsList.add(
                    SmsMessage(
                        id = it.getLong(idIndex),
                        address = it.getString(addressIndex) ?: "",
                        body = it.getString(bodyIndex) ?: "",
                        date = it.getLong(dateIndex),
                        type = it.getInt(typeIndex)
                    )
                )
            }
        }
        
        smsList
    }
    
    companion object {
        // Common bank SMS sender patterns (India-specific, can be extended)
        val BANK_SENDER_PATTERNS = listOf(
            "HDFC", "ICICI", "SBI", "AXIS", "KOTAK", "PNB", "BOB", "IDBI",
            "CITI", "HSBC", "SC", "YES", "INDUS", "RBL", "IDFC", "FEDERAL",
            "CANARA", "UNION", "IOB", "UCO", "SYNDICATE", "ALLAHABAD",
            "PAYTM", "PHONEPE", "GPAY", "AMAZON", "FLIPKART"
        )
    }
}
