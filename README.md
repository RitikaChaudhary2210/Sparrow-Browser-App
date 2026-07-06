# Sparrow Browser App

A modern Android browser application built using **Kotlin**, **MVVM Architecture**, and **Android Jetpack**. The app provides a clean browsing experience with support for multiple tabs, WebView state restoration, tab previews, and a custom start page.

## ✨ Features

- 🌐 Browse websites using Android WebView
- 📑 Multi-tab browsing with a dedicated Tab Switcher
- 💾 WebView state preservation across tab switches
- 🖼️ Tab thumbnail previews
- 🎯 Favicon support for each website
- 🔍 Search or open URLs directly from the address bar
- ⬅️➡️ Back and Forward navigation
- 🔄 Reload and Stop loading controls
- 🏠 Custom browser start page
- ⚠️ Error page with Retry functionality
- 📊 Live tab count updates
- 🎨 Modern Material UI

## 🏗️ Architecture

The project follows **MVVM (Model-View-ViewModel)** architecture.

```
UI (Fragments)
      │
      ▼
ViewModel
      │
      ▼
Repository
      │
      ▼
Data Models
```

### Components

- **BrowserFragment** – Main browser screen and WebView interactions
- **TabSwitcherFragment** – Displays all open tabs
- **BrowserViewModel** – Handles browser state and business logic
- **TabRepository** – Single source of truth for tab management
- **TabAdapter** – Displays browser tabs inside RecyclerView
- **ShortcutsAdapter** – Displays shortcuts on the start page

## 🛠️ Tech Stack

- Kotlin
- Android SDK
- MVVM Architecture
- LiveData
- ViewModel
- Hilt Dependency Injection
- RecyclerView
- WebView
- View Binding
- Material Design Components

## 📱 Browser Features

- Create new tabs
- Switch between tabs
- Close tabs
- Restore previously opened pages
- Preserve scroll position
- Display website favicon
- Display tab preview thumbnail
- Handle loading progress
- Retry failed page loads
- Support browser navigation

## 📂 Project Structure

```
app/
├── data/
│   ├── model/
│   └── repository/
├── ui/
│   ├── browser/
│   ├── tabs/
│   └── start/
├── util/
└── MainActivity
```

## 🚀 Getting Started

1. Clone the repository

```bash
git clone https://github.com/RitikaChaudhary2210/Sparrow-Browser-App.git
```

2. Open the project in Android Studio.

3. Sync Gradle dependencies.

4. Run the application on an emulator or Android device.

5 Demo Link : https://drive.google.com/file/d/1ZfWfcBAHHzMrM-LwWqXWQjQeWS0nq-FZ/view?usp=sharing
