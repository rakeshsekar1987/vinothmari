package com.expensewise.data.source.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.util.Log
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class SmsBroadcastReceiver : BroadcastReceiver() {
    
    @Inject
    lateinit var smsParser: SmsParser
    
    override fun onReceive(context: Context?, intent: Intent?) {
        if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        
        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        
        messages.forEach { smsMessage ->
            val sender = smsMessage.originatingAddress ?: return@forEach
            val body = smsMessage.messageBody ?: return@forEach
            val timestamp = smsMessage.timestampMillis
            
            // Check if it's from a bank
            val isBank = SmsReader.BANK_SENDER_PATTERNS.any { pattern ->
                sender.uppercase().contains(pattern)
            }
            
            if (isBank) {
                Log.d(TAG, "Bank SMS received from: $sender")
                
                val sms = SmsReader.SmsMessage(
                    id = 0,
                    address = sender,
                    body = body,
                    date = timestamp,
                    type = 1
                )
                
                val parsed = smsParser.parseSms(sms)
                
                if (parsed != null) {
                    Log.d(TAG, "Parsed transaction: ${parsed.amount} - ${parsed.type} - ${parsed.merchant}")
                    // TODO: Save to database via WorkManager or send broadcast
                    // For now, we'll handle this in the Import screen where user confirms
                }
            }
        }
    }
    
    companion object {
        private const val TAG = "SmsBroadcastReceiver"
    }
}
