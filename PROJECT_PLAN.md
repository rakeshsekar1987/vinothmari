# ExpenseWise - Smart Expense Tracker App

## 📋 Executive Summary

ExpenseWise is a comprehensive Android expense tracking application designed with a business-first approach. It enables users to track, categorize, and analyze their spending patterns through multiple data input methods including manual entry, SMS scanning, and OCR-based bank statement parsing.

---

## 🎯 Core Features

### 1. **Multi-Source Transaction Input**
| Method | Description | Technology |
|--------|-------------|------------|
| Manual Entry | Add transactions with amount, category, date, notes | Form UI |
| SMS Scanning | Auto-detect bank SMS and extract transaction data | Regex + SMS Reader |
| Image/PDF Upload | Parse bank statements via OCR | ML Kit Text Recognition |
| Screenshot Import | Extract data from payment app screenshots | ML Kit OCR |

### 2. **Smart Categorization System**
- **Pre-defined Categories**: Food, Transport, Shopping, Bills, Entertainment, Healthcare, Education, Travel, Others
- **Custom Categories**: User-defined categories with custom icons and colors
- **Auto-Categorization**: ML-based merchant recognition for automatic categorization
- **Sub-categories**: Hierarchical categorization (e.g., Food → Restaurants, Groceries)

### 3. **Business Intelligence Dashboard**
- **Monthly Overview**: Total spending, budget vs actual, category breakdown
- **Trend Analysis**: Week-over-week, month-over-month comparisons
- **Top Merchants**: Highest spending vendors
- **Category Insights**: Percentage distribution with visual charts
- **Anomaly Detection**: Unusual spending alerts
- **Cash Flow Analysis**: Income vs Expense tracking

### 4. **Budget Management**
- Category-wise budget limits
- Overall monthly budget
- Real-time budget tracking with alerts
- Rollover budget options

### 5. **Reports & Export**
- Monthly/Quarterly/Annual reports
- PDF export functionality
- CSV/Excel export for accounting
- Email reports scheduling

---

## 🏗️ Technical Architecture

### Technology Stack
```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│  ┌─────────────────────────────────────────────────────────┐│
│  │              Jetpack Compose UI                          ││
│  │  • Material 3 Design System                              ││
│  │  • Navigation Component                                  ││
│  │  • Compose Charts Library                               ││
│  └─────────────────────────────────────────────────────────┘│
├─────────────────────────────────────────────────────────────┤
│                    DOMAIN LAYER                              │
│  ┌─────────────────────────────────────────────────────────┐│
│  │  • Use Cases (Business Logic)                           ││
│  │  • Domain Models                                         ││
│  │  • Repository Interfaces                                ││
│  └─────────────────────────────────────────────────────────┘│
├─────────────────────────────────────────────────────────────┤
│                    DATA LAYER                                │
│  ┌─────────────────┐ ┌─────────────────┐ ┌────────────────┐ │
│  │   Room DB       │ │  SMS Reader     │ │  ML Kit OCR    │ │
│  │   (SQLite)      │ │  (ContentProv)  │ │  (Text Recog)  │ │
│  └─────────────────┘ └─────────────────┘ └────────────────┘ │
├─────────────────────────────────────────────────────────────┤
│                    INFRASTRUCTURE                            │
│  • Hilt (Dependency Injection)                              │
│  • Kotlin Coroutines + Flow                                 │
│  • WorkManager (Background Tasks)                           │
│  • DataStore (Preferences)                                  │
└─────────────────────────────────────────────────────────────┘
```

### Project Structure
```
app/
├── src/main/
│   ├── java/com/expensewise/
│   │   ├── ExpenseWiseApp.kt
│   │   ├── MainActivity.kt
│   │   │
│   │   ├── data/
│   │   │   ├── local/
│   │   │   │   ├── database/
│   │   │   │   │   ├── AppDatabase.kt
│   │   │   │   │   ├── dao/
│   │   │   │   │   │   ├── TransactionDao.kt
│   │   │   │   │   │   ├── CategoryDao.kt
│   │   │   │   │   │   └── BudgetDao.kt
│   │   │   │   │   └── entity/
│   │   │   │   │       ├── TransactionEntity.kt
│   │   │   │   │       ├── CategoryEntity.kt
│   │   │   │   │       └── BudgetEntity.kt
│   │   │   │   └── datastore/
│   │   │   │       └── UserPreferences.kt
│   │   │   │
│   │   │   ├── repository/
│   │   │   │   ├── TransactionRepository.kt
│   │   │   │   ├── CategoryRepository.kt
│   │   │   │   └── BudgetRepository.kt
│   │   │   │
│   │   │   └── source/
│   │   │       ├── sms/
│   │   │       │   ├── SmsReader.kt
│   │   │       │   └── SmsParser.kt
│   │   │       └── ocr/
│   │   │           ├── TextRecognitionService.kt
│   │   │           └── StatementParser.kt
│   │   │
│   │   ├── domain/
│   │   │   ├── model/
│   │   │   │   ├── Transaction.kt
│   │   │   │   ├── Category.kt
│   │   │   │   ├── Budget.kt
│   │   │   │   └── Insight.kt
│   │   │   │
│   │   │   └── usecase/
│   │   │       ├── AddTransactionUseCase.kt
│   │   │       ├── GetInsightsUseCase.kt
│   │   │       ├── ParseSmsUseCase.kt
│   │   │       └── ParseStatementUseCase.kt
│   │   │
│   │   ├── ui/
│   │   │   ├── navigation/
│   │   │   │   └── AppNavigation.kt
│   │   │   │
│   │   │   ├── theme/
│   │   │   │   ├── Color.kt
│   │   │   │   ├── Theme.kt
│   │   │   │   └── Type.kt
│   │   │   │
│   │   │   ├── screens/
│   │   │   │   ├── dashboard/
│   │   │   │   │   ├── DashboardScreen.kt
│   │   │   │   │   └── DashboardViewModel.kt
│   │   │   │   │
│   │   │   │   ├── transactions/
│   │   │   │   │   ├── TransactionListScreen.kt
│   │   │   │   │   ├── AddTransactionScreen.kt
│   │   │   │   │   └── TransactionViewModel.kt
│   │   │   │   │
│   │   │   │   ├── insights/
│   │   │   │   │   ├── InsightsScreen.kt
│   │   │   │   │   └── InsightsViewModel.kt
│   │   │   │   │
│   │   │   │   ├── categories/
│   │   │   │   │   ├── CategoriesScreen.kt
│   │   │   │   │   └── CategoryViewModel.kt
│   │   │   │   │
│   │   │   │   ├── budget/
│   │   │   │   │   ├── BudgetScreen.kt
│   │   │   │   │   └── BudgetViewModel.kt
│   │   │   │   │
│   │   │   │   ├── import/
│   │   │   │   │   ├── ImportScreen.kt
│   │   │   │   │   ├── SmsImportScreen.kt
│   │   │   │   │   └── ImportViewModel.kt
│   │   │   │   │
│   │   │   │   └── settings/
│   │   │   │       ├── SettingsScreen.kt
│   │   │   │       └── SettingsViewModel.kt
│   │   │   │
│   │   │   └── components/
│   │   │       ├── TransactionCard.kt
│   │   │       ├── CategoryChip.kt
│   │   │       ├── SpendingChart.kt
│   │   │       ├── InsightCard.kt
│   │   │       └── BudgetProgressBar.kt
│   │   │
│   │   ├── di/
│   │   │   ├── AppModule.kt
│   │   │   ├── DatabaseModule.kt
│   │   │   └── RepositoryModule.kt
│   │   │
│   │   └── util/
│   │       ├── DateUtils.kt
│   │       ├── CurrencyFormatter.kt
│   │       └── Constants.kt
│   │
│   └── res/
│       ├── drawable/
│       ├── values/
│       └── xml/
│
└── build.gradle.kts
```

---

## 📱 Screen Wireframes

### 1. Dashboard Screen
```
┌─────────────────────────────────────┐
│  ExpenseWise          [⚙️] [🔔]     │
├─────────────────────────────────────┤
│  December 2024                      │
│  ┌─────────────────────────────────┐│
│  │   Total Spent                   ││
│  │   ₹ 45,230                      ││
│  │   Budget: ₹ 50,000   [████░] 90%││
│  └─────────────────────────────────┘│
│                                     │
│  📊 Category Breakdown              │
│  ┌─────────────────────────────────┐│
│  │      [PIE CHART]                ││
│  │   🍔 Food 35%                   ││
│  │   🚗 Transport 20%              ││
│  │   🛒 Shopping 25%               ││
│  │   📱 Bills 15%                  ││
│  │   🎬 Others 5%                  ││
│  └─────────────────────────────────┘│
│                                     │
│  📈 Recent Transactions             │
│  ┌─────────────────────────────────┐│
│  │ 🛒 Amazon        -₹2,500  Today ││
│  │ 🍔 Zomato          -₹450  Today ││
│  │ 🚗 Uber            -₹280  Y'day ││
│  └─────────────────────────────────┘│
│                                     │
├─────────────────────────────────────┤
│  [🏠]  [📋]  [➕]  [📊]  [⚙️]     │
└─────────────────────────────────────┘
```

### 2. Add Transaction Screen
```
┌─────────────────────────────────────┐
│  ← Add Transaction                  │
├─────────────────────────────────────┤
│                                     │
│  Amount                             │
│  ┌─────────────────────────────────┐│
│  │  ₹ |                            ││
│  └─────────────────────────────────┘│
│                                     │
│  Category                           │
│  [🍔Food] [🚗Transport] [🛒Shop]   │
│  [📱Bills] [🎬Fun] [💊Health]      │
│  [📚Education] [✈️Travel] [+More]  │
│                                     │
│  Description                        │
│  ┌─────────────────────────────────┐│
│  │  Enter description...           ││
│  └─────────────────────────────────┘│
│                                     │
│  Date                               │
│  ┌─────────────────────────────────┐│
│  │  📅 December 16, 2024           ││
│  └─────────────────────────────────┘│
│                                     │
│  Payment Method                     │
│  ○ Cash  ● UPI  ○ Card  ○ NetBank  │
│                                     │
│  ┌─────────────────────────────────┐│
│  │        💾 Save Transaction      ││
│  └─────────────────────────────────┘│
│                                     │
└─────────────────────────────────────┘
```

### 3. Insights Screen
```
┌─────────────────────────────────────┐
│  ← Spending Insights                │
├─────────────────────────────────────┤
│                                     │
│  💡 Key Insights                    │
│  ┌─────────────────────────────────┐│
│  │ ⚠️ Food spending 23% higher     ││
│  │    than last month              ││
│  ├─────────────────────────────────┤│
│  │ ✅ Transport costs reduced by   ││
│  │    15% this month               ││
│  ├─────────────────────────────────┤│
│  │ 📊 Top merchant: Amazon         ││
│  │    ₹12,500 (5 transactions)     ││
│  └─────────────────────────────────┘│
│                                     │
│  📈 Spending Trend                  │
│  ┌─────────────────────────────────┐│
│  │      [LINE CHART]               ││
│  │  Week 1 → Week 2 → Week 3 →     ││
│  └─────────────────────────────────┘│
│                                     │
│  🏆 Top Categories                  │
│  1. 🍔 Food & Dining    ₹15,800    │
│  2. 🛒 Shopping         ₹11,300    │
│  3. 🚗 Transportation    ₹9,050    │
│                                     │
└─────────────────────────────────────┘
```

---

## 🔐 Permissions Required

| Permission | Purpose |
|------------|---------|
| `READ_SMS` | Scan bank transaction SMS |
| `RECEIVE_SMS` | Real-time SMS detection |
| `READ_EXTERNAL_STORAGE` | Import bank statements |
| `CAMERA` | Capture receipts/statements |
| `INTERNET` | Cloud backup (optional) |

---

## 📊 SMS Parsing Logic

### Supported Bank SMS Formats

```kotlin
// Pattern examples for Indian banks
val patterns = listOf(
    // HDFC Bank
    "Rs\\.?(\\d+(?:,\\d+)*(?:\\.\\d{2})?) (debited|credited).*A/c.*XX(\\d{4})",
    
    // ICICI Bank  
    "INR (\\d+(?:,\\d+)*(?:\\.\\d{2})?) (debited|credited).*Acct XX(\\d+)",
    
    // SBI
    "Rs\\.(\\d+(?:,\\d+)*(?:\\.\\d{2})?) (Debited|Credited).*A/c no\\.XX(\\d+)",
    
    // Axis Bank
    "INR (\\d+(?:,\\d+)*(?:\\.\\d{2})?) is (debited|credited).*A/c no\\. XX(\\d+)",
    
    // UPI Transactions
    "paid Rs\\.(\\d+(?:,\\d+)*(?:\\.\\d{2})?) to ([\\w\\s]+)",
    "received Rs\\.(\\d+(?:,\\d+)*(?:\\.\\d{2})?) from ([\\w\\s]+)"
)
```

### Merchant Recognition
```kotlin
val merchantPatterns = mapOf(
    "SWIGGY|ZOMATO|DOMINOS|MCDONALDS" to Category.FOOD,
    "UBER|OLA|RAPIDO|IRCTC" to Category.TRANSPORT,
    "AMAZON|FLIPKART|MYNTRA" to Category.SHOPPING,
    "AIRTEL|JIO|VODAFONE|BSNL" to Category.BILLS,
    "NETFLIX|SPOTIFY|HOTSTAR" to Category.ENTERTAINMENT
)
```

---

## 📅 Development Phases

### Phase 1: Foundation (Week 1-2)
- [x] Project setup with Gradle
- [ ] Database schema design
- [ ] Basic UI screens
- [ ] Manual transaction entry

### Phase 2: Smart Import (Week 3-4)
- [ ] SMS reading and parsing
- [ ] OCR integration
- [ ] Auto-categorization

### Phase 3: Analytics (Week 5-6)
- [ ] Dashboard with charts
- [ ] Insights generation
- [ ] Budget tracking

### Phase 4: Polish (Week 7-8)
- [ ] UI/UX refinement
- [ ] Performance optimization
- [ ] Testing and bug fixes

---

## 💰 Business Model Options

### Freemium Model
| Feature | Free | Premium (₹199/mo) |
|---------|------|-------------------|
| Manual Entry | ✅ | ✅ |
| SMS Scanning | 50/month | Unlimited |
| OCR Import | 5/month | Unlimited |
| Basic Insights | ✅ | ✅ |
| Advanced Analytics | ❌ | ✅ |
| Export Reports | ❌ | ✅ |
| Cloud Backup | ❌ | ✅ |
| Ad-Free | ❌ | ✅ |

---

## 🚀 Future Enhancements

1. **Bank Integration**: Direct bank account linking via Account Aggregator APIs
2. **Investment Tracking**: Track mutual funds, stocks, FDs
3. **Bill Reminders**: Auto-detect and remind about recurring bills
4. **Shared Expenses**: Split bills with friends/family
5. **Multi-Currency**: Support for international transactions
6. **AI Predictions**: Predict month-end spending based on patterns
7. **Widgets**: Home screen widgets for quick entry and overview
8. **Wear OS**: Watch app for quick logging

---

## 📝 Notes

- All financial data stored locally with encryption
- No server-side processing for privacy
- GDPR/Privacy compliant design
- Offline-first architecture
