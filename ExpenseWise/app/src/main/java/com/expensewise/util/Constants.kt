package com.expensewise.util

object Constants {
    
    // Database
    const val DATABASE_VERSION = 1
    
    // Pagination
    const val PAGE_SIZE = 20
    const val INITIAL_LOAD_SIZE = 40
    
    // Date formats
    const val DATE_FORMAT = "dd/MM/yyyy"
    const val TIME_FORMAT = "HH:mm"
    const val DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm"
    
    // Transaction limits
    const val MIN_TRANSACTION_AMOUNT = 0.01
    const val MAX_TRANSACTION_AMOUNT = 100000000.0
    
    // Budget
    const val DEFAULT_BUDGET_AMOUNT = 50000.0
    const val BUDGET_WARNING_THRESHOLD = 0.8f // 80%
    const val BUDGET_CRITICAL_THRESHOLD = 0.95f // 95%
    
    // SMS Import
    const val SMS_IMPORT_DAYS_DEFAULT = 30
    const val SMS_IMPORT_DAYS_MAX = 90
    
    // OCR
    const val MAX_IMAGE_SIZE = 4096
    const val OCR_CONFIDENCE_THRESHOLD = 0.7f
    
    // Charts
    const val MAX_CHART_CATEGORIES = 6
    const val CHART_ANIMATION_DURATION = 500
    
    // Preferences
    object Prefs {
        const val CURRENCY_CODE = "currency_code"
        const val DEFAULT_PAYMENT_METHOD = "default_payment_method"
        const val ENABLE_SMS_SCANNING = "enable_sms_scanning"
        const val AUTO_CATEGORIZE = "auto_categorize"
        const val DARK_MODE = "dark_mode"
        const val FIRST_LAUNCH = "first_launch"
        const val LAST_SMS_SYNC = "last_sms_sync"
    }
}
