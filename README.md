# Task Tracker — Example Android App

A modern example Android application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **ViewModel + StateFlow**, and **Navigation 3**.

## Download APK

- **Direct Download (Android 7.0+):** [TaskTracker-v1.0.0.apk](https://github.com/tusharbfm9-ux/task-tracker-android-example/raw/main/releases/TaskTracker-v1.0.0.apk)

## Features

- **Daily Progress Summary:** Real-time completion count and linear progress bar.
- **Task Filtering:** Switch between **All**, **Active**, and **Completed** tasks via Material 3 filter chips.
- **Create Tasks:** Add new tasks with title, optional note, and priority (`Low`, `Medium`, `High`).
- **Task Detail Screen:** Tap any task to view full notes, update priority, toggle completion, or delete it.
- **Delete with Undo:** Deleting a task from the main list shows a Snackbar with an **Undo** action.

## Build & Test Locally

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.
