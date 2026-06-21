# Accounts Manager 📓

A premium, offline-first Android application designed for dead-simple, highly secure personal and project-based financial tracking. 

Built with privacy in mind, Accounts Manager requires no logins, has no paywalls, and stores 100% of your data locally on your device.

## 📸 App Screenshots

## 📸 App Screenshots

<table align="center" style="border-collapse: collapse; border: none;">
  <tr style="border: none;">
    <td align="center" style="border: none;"><img src="screenshots/home_page.jpeg" width="180" /><br><b>Home Dashboard</b></td>
    <td align="center" style="border: none;"><img src="screenshots/home_dark.jpeg" width="180" /><br><b>Dark Mode</b></td>
    <td align="center" style="border: none;"><img src="screenshots/project_details.jpeg" width="180" /><br><b>Project Details</b></td>
  </tr>
  <tr style="border: none;">
    <td align="center" style="border: none;"><img src="screenshots/add_txn.jpeg" width="180" /><br><b>Add Transaction</b></td>
    <td align="center" style="border: none;"><img src="screenshots/crash_log.jpeg" width="180" /><br><b>Developer Console</b></td>
    <td align="center" style="border: none;"></td> </tr>
</table>

## ✨ Key Features

* **Project-Based Tracking:** Organize your finances by specific projects, events, or categories. Instantly see the net balance, total income, and total expenses for each.
* **100% Offline & Private:** Your financial data is yours. The app does not connect to the internet, run ads, or harvest analytics.
* **Smart Automated Backups:** Every night at 10:00 PM, the app silently compiles your data into a `.zip` archive of CSV files and saves it to a dedicated local folder. (Easily paired with tools like DriveSync for automatic cloud backups).
* **Instant CSV Export:** Tap a single button to export any project's transaction history into a cleanly formatted CSV file, ready to be shared to WhatsApp or opened in Google Sheets.
* **Dynamic UI & Dark Mode:** Built with Material 3 design principles, featuring responsive text wrapping and a manual Light/Dark mode toggle.
* **Hidden Developer Console:** Tap the developer signature 7 times to reveal a hidden backdoor for viewing and clearing internal system crash logs.

## 📦 Installation / Download

You do not need to compile the code to use this app! 
1. Go to the **[Releases](../../releases)** tab on the right side of this page.
2. Download the latest `AccountsManager_v1.1.apk` file to your Android device.
3. Open the file and tap **Install**. *(Note: You may need to allow "Install from unknown sources" in your Android settings).*

---

## 🛠️ Under the Hood (For Developers)

This app is engineered to be lightweight (under 2,500 lines of code) while strictly adhering to modern Android development standards.

* **UI Toolkit:** Jetpack Compose (Material 3)
* **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture principles
* **Local Database:** Room (SQLite) with reactive `Flow` streams
* **Asynchronous Processing:** Kotlin Coroutines
* **Background Tasks:** Android `WorkManager` (for the 10 PM backup engine)
* **Dependency Injection:** Manual DI via centralized AppContainer

**To Build Locally:**
Clone the repository, open it in Android Studio (Ladybug or newer), and sync the Gradle files. The project relies strictly on standard AndroidX libraries with no complex third-party SDKs required.
