# FinanceFlow Android

<div align="center">

![FinanceFlow](https://img.shields.io/badge/FinanceFlow-Android-blue?style=for-the-badge)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue?style=for-the-badge&logo=kotlin)
![Android](https://img.shields.io/badge/Android-24%2B-green?style=for-the-badge&logo=android)
![License](https://img.shields.io/badge/License-MIT-yellow?style=for-the-badge)

**A comprehensive personal finance management application for Android**

[Features](#-features) • [Screenshots](#-screenshots) • [Installation](#-installation) • [Usage](#-usage) • [Architecture](#-architecture) • [Contributing](#-contributing) • [License](#-license)

</div>

## 📱 About

FinanceFlow Android is a feature-rich personal finance management application that helps you track your income, expenses, budgets, and financial goals. This is the Android version of the FinanceFlow iOS application, built with modern Android development practices.

## ✨ Features

### Core Functionality
- **Transaction Management**: Add, edit, and delete income and expense transactions
- **Categories & Subcategories**: Organize transactions with customizable categories
- **Multiple Accounts**: Manage multiple financial accounts
- **Tags System**: Tag transactions for better organization and filtering
- **Recurring Transactions**: Set up recurring income and expense patterns
- **Transaction Templates**: Create templates for frequently used transactions

### Financial Planning
- **Budgets**: Create and track budgets with different periods (daily, weekly, monthly, yearly)
- **Financial Goals**: Set and monitor progress towards financial goals
- **Statistics & Analytics**: View detailed statistics and insights about your finances
- **Heatmap Visualization**: Visual calendar heatmap showing spending patterns
- **Forecast**: Predict future financial trends based on historical data

### User Experience
- **Modern UI**: Built with Jetpack Compose and Material Design 3
- **Dark Mode Support**: Automatic theme switching based on system settings
- **Search**: Powerful search functionality to find transactions quickly
- **Calendar View**: Browse transactions by date with calendar interface
- **Insights**: Get personalized financial insights and recommendations

### Data Management
- **Export Data**: Export your financial data to CSV or PDF formats
- **Import Data**: Import transactions from CSV files
- **Local Storage**: All data stored securely on your device using Room database
- **Backup & Restore**: Full backup and restore capabilities

### Security
- **PIN Protection**: Secure your app with a PIN code
- **Biometric Authentication**: Use fingerprint or face recognition for quick access
- **Local-Only Storage**: Your financial data never leaves your device

## 📸 Screenshots

<div align="center">

![FinanceFlow Android Screenshots](./FinanceFlowAndroid.png)

</div>

## 🏗️ Architecture

This project follows the **MVVM (Model-View-ViewModel)** architecture pattern:

- **Model**: Room database entities and repositories
- **View**: Jetpack Compose UI components
- **ViewModel**: ViewModels that manage UI-related data

### Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture Components**: 
  - ViewModel
  - LiveData / StateFlow
  - Room Database
  - Navigation Component
- **Dependency Injection**: Manual DI with ViewModelFactory
- **Coroutines & Flow**: For asynchronous operations
- **Charts**: Vico library for data visualization
- **Material Design**: Material Design 3 components

## 📋 Requirements

- **Minimum SDK**: Android 7.0 (API 24)
- **Target SDK**: Android 14 (API 36)
- **Kotlin**: 1.9.0+
- **Gradle**: 8.0+
- **Android Studio**: Hedgehog | 2023.1.1 or later

## 🚀 Installation

### Prerequisites

1. Install [Android Studio](https://developer.android.com/studio)
2. Install JDK 11 or later
3. Clone this repository:
   ```bash
   git clone https://github.com/rafaelmukhametov/FinanceFlowAndroid.git
   cd FinanceFlowAndroid
   ```

### Build Instructions

1. Open the project in Android Studio
2. Wait for Gradle sync to complete
3. Build the project:
   ```bash
   ./gradlew build
   ```
4. Run on an emulator or physical device:
   ```bash
   ./gradlew installDebug
   ```

### Running the App

1. Connect an Android device or start an emulator
2. Click "Run" in Android Studio or use:
   ```bash
   ./gradlew installDebug
   ```

## 📖 Usage

### Getting Started

1. **First Launch**: The app will initialize with default categories and accounts
2. **Add Transactions**: Tap the "+" button to add income or expenses
3. **Set Up Budgets**: Navigate to Budgets screen to create spending limits
4. **Track Goals**: Set financial goals in the Goals screen
5. **View Statistics**: Check the Statistics screen for detailed insights

### Key Features Guide

- **Today Screen**: Main dashboard showing recent transactions and quick actions
- **Statistics**: View charts and graphs of your financial data
- **Insights**: Get AI-powered financial insights and recommendations
- **Budgets**: Manage and track your spending budgets
- **Settings**: Configure app preferences, security, and data management

## 🗂️ Project Structure

```
app/
├── src/
│   ├── main/
│   │   ├── java/com/rafaelmukhametov/financeflow/
│   │   │   ├── data/
│   │   │   │   ├── dao/          # Room DAOs
│   │   │   │   ├── database/     # Room database setup
│   │   │   │   ├── entity/       # Room entities
│   │   │   │   ├── model/        # Data models
│   │   │   │   └── repository/   # Data repositories
│   │   │   ├── ui/
│   │   │   │   ├── components/   # Reusable UI components
│   │   │   │   ├── navigation/   # Navigation setup
│   │   │   │   ├── screens/      # App screens
│   │   │   │   └── theme/        # App theming
│   │   │   ├── util/            # Utility classes
│   │   │   ├── viewmodel/        # ViewModels
│   │   │   └── security/        # Security services
│   │   ├── res/                  # Resources (layouts, drawables, etc.)
│   │   └── AndroidManifest.xml
│   └── test/                     # Unit tests
└── build.gradle.kts
```

## 🧪 Testing

Run unit tests:
```bash
./gradlew test
```

Run instrumented tests:
```bash
./gradlew connectedAndroidTest
```

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

### Code Style

- Follow Kotlin coding conventions
- Use meaningful variable and function names
- Add comments for complex logic
- Write unit tests for new features

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🙏 Acknowledgments

- Material Design 3 for the design system
- Jetpack Compose team for the amazing UI framework
- Room database for local data persistence
- Vico library for chart visualizations

## 📧 Contact

Rafael Mukhametov - [GitHub](https://github.com/rafaelmukhametov)

Project Link: [https://github.com/rafaelmukhametov/FinanceFlowAndroid](https://github.com/rafaelmukhametov/FinanceFlowAndroid)

---

<div align="center">

Made with ❤️ using Kotlin and Jetpack Compose

</div>



