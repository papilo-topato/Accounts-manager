# Accounts Manager

Accounts Manager is a premium, state-of-the-art Android application built with modern development practices, Jetpack Compose (Material 3), Room Database, and Kotlin Coroutines/Flow. It features offline-first data persistence, manual dependency injection, automated background zip/CSV backups, and interactive financial summary tracking.

---

## 📊 Codebase Metrics (LOC)

These metrics represent the physical lines of code (LOC) across the codebase, excluding comments, blank lines, and auto-generated build files.

| File Type | Lines of Code (LOC) |
| :--- | :--- |
| **Kotlin Source Files (`.kt`)** | 2,163 |
| **XML Resource Files (`.xml`)** | 179 |
| **Gradle Build Scripts (`.gradle.kts`)** | 96 |
| **Total Project LOC** | **2,438** |

---

## 📁 Project Directory Tree

Below is the visual directory tree focusing on the `app/src/main/` folder, illustrating the package and resources structure.

```
app/src/main/
├── java/
│   └── com/
│       └── example/
│           └── accounts_manager/
│               ├── AccountsApplication.kt
│               ├── MainActivity.kt
│               ├── backup/
│               │   ├── BackupScheduler.kt
│               │   └── BackupWorker.kt
│               ├── data/
│               │   ├── local/
│               │   │   ├── AppDatabase.kt
│               │   │   ├── dao/
│               │   │   │   ├── ProjectDao.kt
│               │   │   │   └── TransactionDao.kt
│               │   │   └── entity/
│               │   │       ├── ProjectEntity.kt
│               │   │       └── TransactionEntity.kt
│               │   └── repository/
│               │       └── AccountsRepository.kt
│               ├── di/
│               │   └── AppContainer.kt
│               ├── ui/
│               │   ├── AccountsNavHost.kt
│               │   ├── dashboard/
│               │   │   ├── AddProjectDialog.kt
│               │   │   ├── DashboardScreen.kt
│               │   │   └── ProjectCard.kt
│               │   ├── projectdetail/
│               │   │   ├── AddTransactionDialog.kt
│               │   │   ├── DeleteConfirmationDialog.kt
│               │   │   ├── FinancialSummaryCard.kt
│               │   │   ├── ProjectDetailScreen.kt
│               │   │   └── TransactionItem.kt
│               │   ├── state/
│               │   │   ├── DashboardState.kt
│               │   │   └── ProjectDetailState.kt
│               │   ├── theme/
│               │   │   ├── Color.kt
│               │   │   ├── Theme.kt
│               │   │   └── Type.kt
│               │   └── viewmodel/
│               │       ├── AppViewModelProvider.kt
│               │       ├── DashboardViewModel.kt
│               │       └── ProjectDetailViewModel.kt
│               └── util/
│                   ├── CurrencyFormatter.kt
│                   └── ThemePreferences.kt
├── res/
│   ├── drawable/
│   ├── mipmap-*/
│   ├── values/
│   │   ├── colors.xml
│   │   ├── strings.xml
│   │   └── themes.xml
│   └── xml/
│       ├── backup_rules.xml
│       ├── data_extraction_rules.xml
│       └── file_paths.xml
└── AndroidManifest.xml
```

---

## 🏗️ Architectural Summary

The application follows the **clean architecture** principles paired with the **MVVM (Model-View-ViewModel)** design pattern. It implements a reactive data layer driving a stateless UI layout.

### Tech Stack & Core Libraries
1. **Jetpack Compose (Material 3)**: Serves as the modern declarative toolkit for the UI, featuring custom components, HSL tailored dark/light color schemes, responsive grid layouts, and fluid micro-animations.
2. **Room Database**: Provides clean offline-first SQLite object mapping, offering reactive database tables using Kotlin `Flow`.
3. **Coroutines & Flow**: Handles asynchronous processing throughout VM mapping, database operations, and background jobs.
4. **WorkManager**: Executes daily automated database backups in a background thread targeting a specific time (10:00 PM local time).
5. **Manual Dependency Injection**: Dependencies are managed via a centralized `AppContainer` initialized in `AccountsApplication`. ViewModels are provided through a custom `ViewModelProvider.Factory`.

---

## 🧩 Core Packages & Responsibilities

### 🛡️ `data` (Data Layer)
* **Entities**: [ProjectEntity](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/data/local/entity/ProjectEntity.kt) and [TransactionEntity](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/data/local/entity/TransactionEntity.kt) map directly to database tables. It features cascade delete behavior (`onDelete = ForeignKey.CASCADE`) on the transaction table when its parent project is deleted.
* **DAOs**: [ProjectDao](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/data/local/dao/ProjectDao.kt) and [TransactionDao](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/data/local/dao/TransactionDao.kt) perform standard CRUD queries returning Kotlin `Flow` data streams.
* **Database**: [AppDatabase](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/data/local/AppDatabase.kt) is the central Room database setup.
* **Repository**: [AccountsRepository](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/data/repository/AccountsRepository.kt) coordinates data operations, fetching and aggregating income/expense sums into reactive project balances.

### 💉 `di` (Dependency Injection)
* [AppContainer](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/di/AppContainer.kt) instantiates database objects and repository implementations, providing them to view models via `AccountsApplication`.

### 🖥️ `ui` (Presentation Layer)
* **ViewModels**: 
  * [DashboardViewModel](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/viewmodel/DashboardViewModel.kt): Manages the list of projects, real-time search queries, theme state preferences, and project insertion/modification.
  * [ProjectDetailViewModel](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/viewmodel/ProjectDetailViewModel.kt): Tracks and filters transactions by name and date, handles income/expense additions, and executes project deletion.
* **Screens & Navigation**:
  * [AccountsNavHost](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/AccountsNavHost.kt) configures Jetpack Compose routes (`"dashboard"` and `"project_detail/{projectId}"`).
  * [DashboardScreen](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/dashboard/DashboardScreen.kt) displays all project summaries.
  * [ProjectDetailScreen](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/projectdetail/ProjectDetailScreen.kt) displays transaction lists, filter buttons, financial credit/debit summary cards, and manages creation/edition/deletion dialogs.
* **State Models**: Hoisted UI models representing state properties ([DashboardState](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/state/DashboardState.kt) and [ProjectDetailState](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/ui/state/ProjectDetailState.kt)).

### ⚙️ `backup` (Scheduled Engine)
* [BackupScheduler](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/backup/BackupScheduler.kt): Automatically computes the millisecond duration from the current system time to the upcoming 10:00 PM local time. Applies this as an initial delay on the WorkManager daily periodic schedule.
* [BackupWorker](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/backup/BackupWorker.kt): Compiles transactions into double-quoted CSVs, compresses them into an archive, cleans up previous `.zip` backup files inside `Downloads/AccountsManager` while ignoring `.csv` exports, and writes the new zip file.

### 🛠️ `util` (Helper Utilities)
* [CurrencyFormatter](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/util/CurrencyFormatter.kt): Localized helper to print financial sums.
* [ThemePreferences](file:///c:/Users/raghu/AndroidStudioProjects/Accounts_Manager/app/src/main/java/com/example/accounts_manager/util/ThemePreferences.kt): SharedPreferences utility storing the dark mode preference state.

## 📸 App Screenshots

<p align="center">
  <img src="screenshots/home_page.jpeg" width="200" />
  <img src="screenshots/home_dark.jpeg" width="200" />
  <img src="screenshots/project_details.jpeg" width="200" />
  <img src="screenshots/add_txn.jpeg" width="200" />
  <img src="screenshots/crash_log.jpeg" width="200" />
</p>
