# ExpenseWise - Smart Expense Tracker

<p align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="120" alt="ExpenseWise Logo">
</p>

<p align="center">
  <b>Track, Categorize, and Analyze Your Spending</b>
</p>

---

## 📱 Features

### Multi-Source Transaction Input
- **Manual Entry**: Add transactions with amount, category, date, and notes
- **SMS Scanning**: Automatically detect and import bank transaction SMS
- **Image OCR**: Upload screenshots or photos of bank statements
- **PDF Import**: Extract transactions from PDF bank statements

### Smart Categorization
- 15+ pre-defined categories for expenses and income
- Auto-categorization based on merchant recognition
- Support for custom categories with icons and colors

### Business Intelligence Dashboard
- Monthly spending overview with budget tracking
- Category-wise spending breakdown with pie charts
- Daily spending trends with line charts
- Top merchants analysis
- Month-over-month comparisons

### Budget Management
- Set overall monthly budgets
- Category-specific budget limits
- Real-time budget utilization tracking
- Alerts when approaching budget limits

## 🛠️ Tech Stack

| Component | Technology |
|-----------|------------|
| Language | Kotlin |
| UI Framework | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Database | Room (SQLite) |
| DI | Hilt (Dagger) |
| Async | Kotlin Coroutines + Flow |
| OCR | Google ML Kit Text Recognition |
| Navigation | Navigation Compose |
| Charts | Custom Canvas composables |

## 📦 Project Structure

```
app/src/main/java/com/expensewise/
├── ExpenseWiseApp.kt          # Application class
├── MainActivity.kt            # Main Activity
│
├── data/
│   ├── local/database/        # Room database, DAOs, entities
│   ├── repository/            # Repository implementations
│   └── source/
│       ├── sms/               # SMS reading and parsing
│       └── ocr/               # Text recognition service
│
├── domain/
│   └── model/                 # Domain models
│
├── ui/
│   ├── components/            # Reusable UI components
│   ├── navigation/            # Navigation setup
│   ├── screens/               # Feature screens
│   │   ├── dashboard/
│   │   ├── transactions/
│   │   ├── insights/
│   │   ├── budget/
│   │   ├── categories/
│   │   ├── importdata/
│   │   └── settings/
│   └── theme/                 # Material theme
│
├── di/                        # Hilt modules
└── util/                      # Utility classes
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 34

### Build & Run

1. Clone the repository:
```bash
git clone https://github.com/yourusername/expensewise.git
cd expensewise
```

2. Open in Android Studio

3. Sync Gradle and run:
```bash
./gradlew assembleDebug
```

4. Install on device/emulator:
```bash
./gradlew installDebug
```

## 📋 Permissions

| Permission | Purpose |
|------------|---------|
| `READ_SMS` | Scan bank transaction SMS |
| `RECEIVE_SMS` | Real-time SMS detection |
| `READ_MEDIA_IMAGES` | Import bank statements |
| `CAMERA` | Capture receipts |
| `POST_NOTIFICATIONS` | Budget alerts |

## 🎨 Screenshots

| Dashboard | Add Transaction | Insights |
|:---------:|:---------------:|:--------:|
| Overview with spending summary | Easy transaction entry | Category breakdown |

| Transactions | Budget | Import |
|:------------:|:------:|:------:|
| List with search/filter | Budget tracking | SMS/OCR import |

## 🔒 Privacy

- **All data stays on your device** - No cloud uploads
- **Local processing only** - SMS and OCR processed on-device
- **No tracking** - No analytics or user tracking
- **Encrypted storage** - Room database with optional encryption

## 📊 Bank SMS Patterns Supported

The app recognizes transaction SMS from major Indian banks:
- HDFC Bank
- ICICI Bank
- State Bank of India
- Axis Bank
- Kotak Mahindra Bank
- And 20+ more banks

UPI apps supported:
- Google Pay
- PhonePe
- Paytm
- Amazon Pay

## 🛣️ Roadmap

- [ ] Cloud backup with encryption
- [ ] Recurring transactions
- [ ] Bill reminders
- [ ] Multi-currency support
- [ ] Export to CSV/Excel
- [ ] Widgets
- [ ] Wear OS app

## 🤝 Contributing

Contributions are welcome! Please read our [Contributing Guidelines](CONTRIBUTING.md) first.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- [Material Design 3](https://m3.material.io/) for design guidelines
- [Jetpack Compose](https://developer.android.com/jetpack/compose) for declarative UI
- [ML Kit](https://developers.google.com/ml-kit) for OCR capabilities

---

<p align="center">
  Made with ❤️ for better financial management
</p>
