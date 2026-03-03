# GlassGrade — User Manual

> **GlassGrade** is a high-precision grade tracking Android app built on the **GradeEngine** core. It supports weighted categories, point-based scoring, GPA conversion (4.0 / 5.0), and a **What-If** calculator that tells you exactly what score you need on your next assignment.

---

## Table of Contents
1. [Getting Started](#getting-started)
2. [Setting Up Your Course](#setting-up-your-course)
3. [Adding Categories](#adding-categories)
4. [Adding Assignments](#adding-assignments)
5. [Reading Your Dashboard](#reading-your-dashboard)
6. [What-If Calculator](#what-if-calculator)
7. [Settings](#settings)
8. [Grading Scale Reference](#grading-scale-reference)
9. [Build & Test Guide (Developers)](#build--test-guide-developers)
10. [Frequently Asked Questions](#frequently-asked-questions)

---

## Getting Started

Install the app on your device in one of two ways:

### Option A — Physical Android Device
1. Connect your Android phone via USB.
2. Enable **USB Debugging** on your phone *(Settings → Developer Options → USB Debugging)*.
3. Build and install with one command from the project folder:
   ```powershell
   .\gradlew.bat :app:assembleDebug
   adb install app\build\outputs\apk\debug\app-debug.apk
   ```

### Option B — Emulator
1. Start an Android emulator (API 24 minimum).
2. Run the same two commands above. The app will appear on the emulator's home screen.

> **Tip:** The Glassmorphism blur effect requires **Android 12+ (API 31)**. On older devices, the glass cards will display as semi-transparent panels — all functionality is identical.

---

## Setting Up Your Course

When you first open GlassGrade, you will see the **Dashboard** with a default course called *"My Course"*.

To rename your course:
1. Tap the **⚙ Settings** icon (top-right of the Dashboard).
2. Scroll to the **Course Name** card.
3. Type your new course name (e.g. "Calculus II").
4. The name updates live — tap the **← back arrow** to return to the Dashboard.

---

## Adding Categories

Categories represent graded buckets in your course (e.g. *Exams*, *Homework*, *Quizzes*).

> **Important:** All category weights must add up to **exactly 100%**. The app will show a running total and warn you if you go over.

**Steps:**
1. From the Dashboard, tap the **+ floating action button** (bottom-right corner).
2. Enter a **Category Name** (e.g. `Exams`).
3. Enter a **Weight %** (e.g. `50` for 50%).
4. Tap **Add Category**. You are returned to the Dashboard automatically.
5. Repeat for all categories. A typical setup might be:

| Category  | Weight |
|-----------|--------|
| Exams     | 60%    |
| Homework  | 40%    |

> **Rule:** If you try to add a category whose weight makes the total exceed 100%, the engine will reject it with a clear error message.

---

## Adding Assignments

Once a category exists, you can log individual graded items.

**Steps:**
1. On the Dashboard, find your target category card.
2. Tap the small **+ button** (right side of the category header).
3. Fill in:
   - **Assignment Name** — e.g. `Midterm Exam`
   - **Score Earned** — e.g. `85`
   - **Total Points** — e.g. `100`
4. Tap **Add Assignment**. The Dashboard grade card updates instantly.

**Rules enforced automatically:**
- Score cannot be **negative**.
- Score cannot **exceed** Total Points.
- Total Points must be **greater than 0**.

To **delete** an assignment, long-press or swipe the tile and use the delete (🗑) icon.

---

## Reading Your Dashboard

The Dashboard has three layers of information:

```
┌────────────────────────────────────┐
│  GlassGrade          ⚙             │  ← Header (course name, settings)
│  My Course                         │
├────────────────────────────────────┤
│         ◯  87.5%  B+               │  ← Grade Arc (animated)
│    GPA 3.30  │  Grade 87.5%  │ B+  │  ← Stat chips
├────────────────────────────────────┤
│  Exams  60% of grade · 87.5% avg  │  ← Category card
│  ├ Midterm Exam   85 / 100  85%    │
│  └ Final Exam     90 / 100  90%    │
│  Homework  40% of grade · 91.7% avg│
│  ├ HW1            100/ 100  100%   │
│  └ ...                             │
└────────────────────────────────────┘
        [+]  ← Add Category FAB
```

### Grade Color Coding
The background gradient automatically shifts to reflect your grade:

| Grade | Color |
|-------|-------|
| A (≥ 90%) | 🟢 Emerald / Teal |
| B (80–89%) | 🔵 Royal Blue / Indigo |
| C (70–79%) | 🟣 Violet / Purple |
| D (60–69%) | 🟠 Amber / Orange |
| F (< 60%) | 🔴 Deep Red / Crimson |

---

## What-If Calculator

The **What-If** feature answers: *"What do I need to score on my next exam to get a B?"*

> This feature is available via the ViewModel API. A dedicated UI card will appear on the Dashboard when triggered programmatically in a future release. Developers can call it via:
> ```kotlin
> viewModel.runWhatIf(
>     targetGrade = 90.0,          // desired final grade %
>     upcomingWeightPercent = 30.0, // upcoming category weight %
>     upcomingTotalPts = 100.0      // total points on that assignment
> )
> ```

**Result types:**
| Result | Meaning |
|--------|---------|
| `Achievable` | Shows the minimum % you need to score |
| `Impossible` | Even a perfect score cannot reach the target |
| `Insufficient` | Not enough data entered yet |

---

## Settings

Access via the **⚙** icon on the Dashboard.

| Setting | What It Does |
|---------|-------------|
| **Frost Blur Intensity** | Slider (0–30 dp) controlling the glass blur. Higher = more frosted. Requires Android 12+. |
| **GPA Scale** | Toggle between **4.0** and **5.0** scales. Recalculates your displayed GPA instantly. |
| **Course Name** | Edit the display name of your current course. |

---

## Grading Scale Reference

GlassGrade uses the standard US academic scale:

| Letter | Min % | GPA (4.0) | GPA (5.0) |
|--------|-------|-----------|-----------|
| A+     | 97%   | 4.0       | 5.0       |
| A      | 93%   | 4.0       | 5.0       |
| A-     | 90%   | 3.7       | 4.7       |
| B+     | 87%   | 3.3       | 4.3       |
| B      | 83%   | 3.0       | 4.0       |
| B-     | 80%   | 2.7       | 3.7       |
| C+     | 77%   | 2.3       | 3.3       |
| C      | 73%   | 2.0       | 3.0       |
| C-     | 70%   | 1.7       | 2.7       |
| D+     | 67%   | 1.3       | 2.3       |
| D      | 63%   | 1.0       | 2.0       |
| D-     | 60%   | 0.7       | 1.7       |
| F      | 0%    | 0.0       | 0.0       |

---

## Build & Test Guide (Developers)

### Requirements
- **JDK 17+** (OpenJDK 21 works — already confirmed on this machine)
- **Android SDK** at `C:\Users\NTS\AppData\Local\Android\Sdk`
- Accept SDK licenses (one-time, run from SDK's `cmdline-tools\latest\bin\`):
  ```powershell
  sdkmanager --licenses
  ```

### Common Commands

> **PowerShell Note:** `adb`, `emulator`, and `avdmanager` may not be recognised unless added to your system PATH. Use the **full-path alternatives** shown below — these always work.

```powershell
# Run all 68 core logic unit tests (no Android SDK required)
.\gradlew.bat :core:test

# Run the terminal demo of the engine
.\gradlew.bat :core:run

# Build the debug APK
.\gradlew.bat :app:assembleDebug

# View test results in browser
start core\build\reports\tests\test\index.html
```

#### Install on Physical Device
```powershell
# Standard (if adb is on PATH):
adb install -r app\build\outputs\apk\debug\app-debug.apk

# ✅ Full-path (always works):
& "C:\Users\NTS\AppData\Local\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
```

#### Create Emulator (AVD) — One-time
```powershell
# Standard:
avdmanager create avd -n test_device -k "system-images;android-34;google_apis;x86_64"

# ✅ Full-path:
& "C:\Users\NTS\AppData\Local\Android\Sdk\cmdline-tools\latest\bin\avdmanager.bat" create avd -n test_device -k "system-images;android-34;google_apis;x86_64"
```

#### Start Emulator
```powershell
# Standard:
emulator -avd test_device

# ✅ Full-path alternatives (both work):
& "C:\Users\NTS\AppData\Local\Android\Sdk\emulator\emulator.exe" -avd test_device
& "C:\Users\NTS\AppData\Local\Android\Sdk\emulator\emulator.exe" @test_device
```

#### Install APK on Running Emulator
```powershell
# Standard:
adb install app\build\outputs\apk\debug\app-debug.apk

# ✅ Full-path:
& "C:\Users\NTS\AppData\Local\Android\Sdk\platform-tools\adb.exe" install app\build\outputs\apk\debug\app-debug.apk
```

### Project Structure
```
emerald-bohr/
├── core/                    ← Pure JVM engine (no Android dependency)
│   ├── model/               ← Assignment, Category, Course, CalculationResult
│   ├── engine/              ← GradeCalculator, GpaConverter, WhatIfAnalyzer, InputValidator
│   └── persistence/         ← CourseRepository (JSON save/load)
└── app/                     ← Android / Jetpack Compose UI
    └── ui/
        ├── components/      ← GlassCard, AnimatedBackground, GradeArcIndicator, AssignmentTile
        ├── screens/         ← DashboardScreen, AddScreens, SettingsScreen
        ├── viewmodel/       ← GradeViewModel + GradeUiState
        ├── navigation/      ← NavHost + Routes
        └── theme/           ← Theme, color palettes, InterFamily typography
```

---

## Frequently Asked Questions

**Q: My weights don't add up to 100% — what happens?**  
A: The engine will return an error state and display a warning. The Dashboard arc will disappear until the weights are corrected.

**Q: Can I have partial credit (score > 0 but < total)?**  
A: Yes. Enter any decimal value — e.g. score `73.5` out of `100`.

**Q: Does the app save my data between app launches?**  
A: The `CourseRepository` handles save/load to JSON files. A persistent auto-save on lifecycle events is on the roadmap.

**Q: The blur doesn't work on my phone.**  
A: The `Modifier.blur()` API requires Android 12 (API 31) or newer. On older devices, cards display as solid semi-transparent panels — functionally identical.

**Q: Can I use a custom grading scale?**  
A: Yes, at the API level. Pass a custom `List<GpaConverter.GradeScale>` to `GpaConverter.toGpa()` or `GpaConverter.toLetter()`. A UI for this is planned.

---

*GlassGrade — v1.0.0 · Built with Kotlin + Jetpack Compose*
