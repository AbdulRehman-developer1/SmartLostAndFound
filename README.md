<div align="center">

<img src="assets/banner.svg" alt="Smart Lost & Found" width="100%"/>

<br/>

[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Language-Java-173F75?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com)
[![UI](https://img.shields.io/badge/UI-Material%203-356CCB?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-79A7F5?style=for-the-badge&logo=android&logoColor=white)](#-getting-started)
[![Storage](https://img.shields.io/badge/Storage-SharedPreferences%20%2B%20JSON-173F75?style=for-the-badge)](#-data-storage)

**A simple, friendly Android app to report lost items, post found items, and help belongings find their way home — no internet or backend required.**

[Features](#-features) •
[App Flow](#-app-flow) •
[Tech Stack](#-tech-stack) •
[Getting Started](#-getting-started) •
[Data Storage](#-data-storage) •
[Roadmap](#-roadmap)

</div>

---

## 📖 Overview

**Smart Lost & Found** lets people create an account, report an item they have **lost** or **found** (with photos), and browse, search and contact the owners of reports submitted by other users on the device.

Everything is stored locally using `SharedPreferences` with JSON, so the app works fully **offline** and is easy to read, run and extend — a good reference project for classic Android UI building blocks such as `BaseAdapter`, `ListView`, menus, tabs and the navigation drawer.

---

## ✨ Features

<table>
<tr>
<td width="50%" valign="top">

### 🔐 Accounts
- Register with name, email and password
- Input validation (valid email, 6+ character password, matching confirmation)
- Duplicate-email protection
- Sign in / sign out
- Forgot & reset password flow
- Separate reports for every registered user

### 📝 Report Items
- **Report Lost Item** and **Report Found Item** forms
- Name, category, description, location and date
- Attach **up to 5 photos** from the **Gallery** (multi-select) or the **Camera**
- Remove any selected photo with the red **×** before submitting

</td>
<td width="50%" valign="top">

### 🔎 Browse & Search
- **Tabs**: Lost Items / Found Items
- **Live search** by item name or category
- Dedicated **Search** screen (name and/or category across lost and found reports, with photo cards)
- Photos displayed directly in the list

### 🧭 Navigation & Menus
- **Navigation Drawer**: Home, Browse Items, Report Lost, Report Found, My Reports, Profile, Logout
- **Options Menu**: Browse Items, My Reports, Profile, Logout
- **Context Menu** (long-press): View Details, Delete Report *(owner only, with confirmation)*
- **Popup Menu** (per item): View Details, Share Item
- **Contact Owner** button opens the email app with a pre-filled subject

### 🎨 Design
- Material 3 theme with **Light & Dark mode**
- Gradient headers and card-based dashboard

</td>
</tr>
</table>

---

## 🗺️ App Flow

```mermaid
flowchart TD
    A([Welcome Screen<br/>MainActivity]) --> B[Login]
    B <--> C[Register]
    B --> D[Forgot Password] --> E[Reset Password] --> B
    B ==> F{{Dashboard}}

    F --> G[📢 Report Lost Item]
    F --> H[📦 Report Found Item]
    F --> I[🔍 Search Items]
    F --> J[📂 Browse All Items<br/>Tabs · Drawer · Menus]
    F --> K[📋 My Reports]
    F --> L[👤 Profile] --> B

    style A fill:#173F75,color:#fff,stroke:#173F75
    style F fill:#356CCB,color:#fff,stroke:#173F75
    style B fill:#79A7F5,color:#0F2A52,stroke:#356CCB
```

### Screens

| Screen | Class | What it does |
|---|---|---|
| Welcome | `MainActivity` | Branded landing screen with a **Get Started** button |
| Login | `LoginActivity` | Validates credentials and stores the active session |
| Register | `RegisterActivity` | Creates a new local account |
| Forgot / Reset Password | `ForgotPasswordActivity`, `ResetPasswordActivity` | Looks up the email and sets a new password |
| Dashboard | `DashboardActivity` | Six action cards: report, search, browse, reports, profile |
| Report Lost / Found | `ReportLostActivity`, `ReportFoundActivity` | Report forms with gallery/camera photo support |
| Browse Items | `ItemsActivity` | Tabs, live search, drawer, options / context / popup menus |
| Search Items | `SearchItemsActivity` | Search by name and category across all reports |
| My Reports | `MyReportsActivity` | Your own lost and found reports |
| Profile | `ProfileActivity` | Account information and logout |
| List adapter | `ReportAdapter` | Custom `BaseAdapter` with `ViewHolder`, photo, contact and popup menu |

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 11 (source/target compatibility) |
| UI | XML layouts, Material Components (Material 3 `DayNight` theme), ConstraintLayout |
| Lists | `ListView` + custom `BaseAdapter` with `ViewHolder` pattern |
| Navigation | `DrawerLayout` + `NavigationView`, `TabLayout`, Options / Context / Popup menus |
| Storage | `SharedPreferences` + `org.json` (`JSONArray`, `JSONObject`) |
| Images | Gallery picker (`GetMultipleContents`), camera (`TakePicture`) via `FileProvider`, stored in app-private storage |
| Sharing / Contact | Android Intents (`ACTION_SEND`, `ACTION_SENDTO`) |
| Build | Gradle (Kotlin DSL), version catalog, Android Gradle Plugin 9.4.1 |
| SDK | `minSdk 24` · `targetSdk 37` · `compileSdk 37` |

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (a recent version that supports Android Gradle Plugin 9.4.x)
- **Android SDK Platform 37** (installable from the SDK Manager)
- An emulator or a physical Android device running **Android 7.0 (API 24)** or higher

### Run the app

```bash
# 1. Clone the repository
git clone https://github.com/AbdulRehman-developer1/SmartLostAndFound.git

# 2. Open the folder in Android Studio and let Gradle sync finish
# 3. Press ▶ Run on an emulator or connected device
```

Prefer the command line? With a device or emulator connected:

```bash
./gradlew installDebug
```

> The app needs **no special permissions** and **no internet connection**.

---

## 🗄️ Data Storage

The app keeps everything on the device in three `SharedPreferences` files:

| File | Key | Content |
|---|---|---|
| `AllUsers` | `users` | JSON array of registered users (`name`, `email`, `password`) |
| `UserData` | `name`, `email` | The currently signed-in user |
| `ReportsData` | `lostReports_<email>` / `foundReports_<email>` | JSON array of that user's lost / found reports |

<details>
<summary><b>📄 Example report object</b></summary>

```json
{
  "itemName": "Black Backpack",
  "category": "Bags",
  "description": "Black backpack with a blue keychain",
  "location": "Main Library",
  "date": "09-12-2026",
  "ownerEmail": "user@example.com",
  "type": "LOST",
  "imagePaths": ["/data/user/0/com.example.smartlostandfound/files/item_images/lost_123.jpg"],
  "imagePath": "/data/user/0/com.example.smartlostandfound/files/item_images/lost_123.jpg"
}
```

</details>

Photos are copied into the app's private `files/item_images/` folder, and only the file paths are stored in JSON.

---

## 📁 Project Structure

```text
SmartLostAndFound
├── app
│   └── src/main
│       ├── java/com/example/smartlostandfound
│       │   ├── MainActivity.java            # Welcome screen
│       │   ├── LoginActivity.java
│       │   ├── RegisterActivity.java
│       │   ├── ForgotPasswordActivity.java
│       │   ├── ResetPasswordActivity.java
│       │   ├── DashboardActivity.java
│       │   ├── ReportLostActivity.java
│       │   ├── ReportFoundActivity.java
│       │   ├── ItemsActivity.java           # Tabs, drawer, menus, delete
│       │   ├── SearchItemsActivity.java
│       │   ├── MyReportsActivity.java
│       │   ├── ProfileActivity.java
│       │   └── ReportAdapter.java           # Custom BaseAdapter
│       ├── res
│       │   ├── layout/                      # Activity + list item layouts
│       │   ├── menu/                        # Options menu + drawer menu
│       │   ├── drawable/ drawable-night/    # Gradients, cards, inputs
│       │   ├── values/ values-night/        # Light & dark colors / themes
│       │   └── xml/file_paths.xml           # FileProvider paths (camera)
│       └── AndroidManifest.xml
├── gradle/libs.versions.toml                # Version catalog
└── build.gradle.kts
```

---

## 🎨 Design System

The interface uses a calm blue palette with automatic light and dark variants.

| Role | Light | Dark |
|---|---|---|
| Primary | ![#356CCB](https://placehold.co/14x14/356CCB/356CCB.png) `#356CCB` | ![#79A7F5](https://placehold.co/14x14/79A7F5/79A7F5.png) `#79A7F5` |
| Background | ![#F3F6FC](https://placehold.co/14x14/F3F6FC/F3F6FC.png) `#F3F6FC` | ![#121A27](https://placehold.co/14x14/121A27/121A27.png) `#121A27` |
| Surface | ![#FFFFFF](https://placehold.co/14x14/FFFFFF/FFFFFF.png) `#FFFFFF` | ![#1E293B](https://placehold.co/14x14/1E293B/1E293B.png) `#1E293B` |
| Text | ![#173F75](https://placehold.co/14x14/173F75/173F75.png) `#173F75` | ![#FFFFFF](https://placehold.co/14x14/FFFFFF/FFFFFF.png) `#FFFFFF` |
| Secondary text | ![#64748B](https://placehold.co/14x14/64748B/64748B.png) `#64748B` | ![#CBD5E1](https://placehold.co/14x14/CBD5E1/CBD5E1.png) `#CBD5E1` |

Headers use a horizontal gradient from `#173F75` to `#356CCB`.

---

## ⚠️ Known Limitations

This is a learning project built around local storage, so a few things are intentionally simple:

- **Local only** – reports are stored on the device, so users on other devices cannot see them.
- **Passwords are saved as plain text** in `SharedPreferences`. Do not use real passwords.
- **Password reset** only checks that the email exists; there is no email or OTP verification.
- The welcome screen always opens first; the app does not auto-login a returning user.

---

## 🧭 Roadmap

- [ ] Hash passwords and add proper email / OTP verification
- [ ] Cloud backend (for example Firebase) so reports are shared between devices
- [ ] Show the saved name and email on the Profile screen from every entry point
- [ ] Display *My Reports* as formatted cards with photos instead of plain text
- [ ] Migrate the lists to `RecyclerView` and storage to Room
- [ ] Mark reports as **Resolved / Returned**
- [ ] Push notifications for matching lost and found items

---

## 👨‍💻 Author

**Abdul Rehman**
GitHub: [@AbdulRehman-developer1](https://github.com/AbdulRehman-developer1)

Built as a Mobile Application Development project (Assignment 3: Adapters, Data Source, Menus, Tabs and Navigation Drawer).

<div align="center">

<br/>

⭐ If you like this project, give it a star! ⭐

<sub>Find what matters. Return what belongs.</sub>

</div>
