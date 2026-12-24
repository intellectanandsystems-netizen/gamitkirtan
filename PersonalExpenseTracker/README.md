# Personal Expense Tracker (Cash Book)

An Android application built with Kotlin and SQLite (Room/SQLiteOpenHelper architecture) for managing personal finances, tracking income and expenses, monitoring category spending, and viewing detailed financial summaries across accounts and time periods.

---

## 📱 App Overview & Features

Personal Expense Tracker provides a robust, user-friendly mobile experience for personal finance management:
- **User Authentication & Session Management**: Secure user registration, login, and persistent session state.
- **Multi-Account Support**: Manage multiple wallets or bank accounts with independent tracking.
- **Add & Manage Transactions**: Record income and expense items with title, amount, category (Food, Travel, Bills, Shopping, Other, etc.), date, time, notes, and optional line items.
- **Expense List & Real-time Updates**: Browse transactions with real-time filtering, search, and empty states.
- **Edit & Delete Workflows**: Update existing transactions or delete them with confirmation dialogs.
- **Dashboard Totals & Category Summary**: Dynamic calculation of total income, total cash out (expenses), net balance, and spending ratios across flexible time periods (All Time, Daily, Weekly, Monthly, Yearly).
- **Data Persistence**: Local SQLite database storage ensuring records persist across application restarts.

---

## 🏛️ Architecture Note

The application follows a clean, modular Model-View-Controller/Activity architecture with local data persistence:

### 1. Activities & UI Screens
- **[SplashActivity](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/SplashActivity.kt)**: Initial launch screen checking session state and routing accordingly.
- **[MainActivity](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/MainActivity.kt)**: User login screen with validation.
- **[RegisterActivity](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/RegisterActivity.kt)**: User registration screen with secure account creation.
- **[DashboardActivity](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/DashboardActivity.kt)**: Central hub displaying financial summaries, account picker, date filters, search, and transaction lists.
- **[AddExpenseActivity](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/AddExpenseActivity.kt)**: Form screen for creating, editing, and validating expense and income entries.
- **[ExpenseListActivity](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/ExpenseListActivity.kt)**: Dedicated transaction list and detail management.

### 2. Data Access Object (DAO) & Database Layer
- **[DataHelper](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/DataHelper.kt)**: Subclass of `SQLiteOpenHelper` managing database creation, version upgrades, and all SQL queries for users, accounts, expenses, notes, and transaction presets.

### 3. Entity & Data Models
- **[CashBookModels.kt](file:///C:/Users/gamit/AndroidStudioProjects/PersonalExpenseTracker/app/src/main/java/com/example/personalexpensetracker/CashBookModels.kt)**: Defines core data structures:
  - `AccountItem`: Represents a user account/wallet.
  - `CashBookEntry`: Represents an individual income or expense transaction.
  - `AccountSummary`: Aggregates account totals and net balance.
  - `NoteItem`: Notebook records.
  - `TransactionNameItem`: Quick preset labels.
  - `LineItem`: Itemized transaction details.

---

## 🗄️ Database Schema & Fields

### Tables
1. **`users`**
   - `id` (INTEGER, Primary Key, Auto Increment)
   - `username` (TEXT)
   - `email` (TEXT, Unique)
   - `password` (TEXT)

2. **`accounts`**
   - `id` (INTEGER, Primary Key, Auto Increment)
   - `user_id` (INTEGER)
   - `name` (TEXT)
   - `created_at` (INTEGER)

3. **`expenses`** (Transactions / Cash Book)
   - `id` (INTEGER, Primary Key, Auto Increment)
   - `user_id` (INTEGER)
   - `title` (TEXT)
   - `amount` (REAL)
   - `category` (TEXT)
   - `date` (TEXT)
   - `note` (TEXT)
   - `type` (TEXT: "IN" or "OUT")
   - `time` (TEXT)
   - `account_id` (INTEGER)
   - `timestamp` (INTEGER)
   - `bill_uri` (TEXT)
   - `items_json` (TEXT)
   - `is_deleted` (INTEGER)

4. **`notes`**
   - `id` (INTEGER, Primary Key, Auto Increment)
   - `user_id` (INTEGER)
   - `title` (TEXT)
   - `content` (TEXT)
   - `updated_at` (INTEGER)

5. **`transaction_names`**
   - `id` (INTEGER, Primary Key, Auto Increment)
   - `user_id` (INTEGER)
   - `name` (TEXT)
   - `type` (TEXT)

---

## 🛠️ Setup & Build Steps

1. **Prerequisites**:
   - Android Studio (Koala / Ladybug or newer)
   - Android SDK (Compile SDK 34+, Min SDK 24+)
2. **Clone & Open**:
   - Clone the repository locally.
   - Open Android Studio and select **Open**, pointing to the project root folder `PersonalExpenseTracker`.
3. **Gradle Sync**:
   - Allow Android Studio to sync Gradle dependencies automatically.
4. **Build & Run**:
   - Select an Android Emulator (API 24+) or connect a physical Android device with USB Debugging enabled.
   - Click the **Run 'app'** button in Android Studio to build and launch the application.

---

## 🧪 Testing & Verification

- **Unit Tests**: Run `gradlew testDebugUnitTest` to execute local unit tests.
- **Instrumented Tests**: Run `gradlew connectedAndroidTest` on an active emulator or device.
- **Manual Checklist Verification**:
  - [x] User registration & login with form validation.
  - [x] Add income/expense with amount validation (> 0), category selection, and persistence.
  - [x] View transaction list with real-time updates and empty states.
  - [x] Edit and delete transactions with confirmation dialogs.
  - [x] Dashboard calculations (Total Cash In, Cash Out, Balance, Category breakdown, Time period filters).
  - [x] Data persistence across app restarts.
