@echo off
echo =========================================================================
echo GradeEngine / Grade App - AI Core Thoughts Log (Full Handoff Document)
echo =========================================================================
echo.
echo =========================================================================
echo INITIAL ARCHITECTURE DECISIONS
echo =========================================================================
echo.
echo 1. Multi-module Kotlin project: ':core' (pure JVM) + ':app' (Android Compose)
echo    - Core is fully decoupled from any UI - can run on desktop, server, mobile.
echo    - App depends on core but core has zero awareness of Android.
echo.
echo 2. Data models use '@Serializable' (kotlinx.serialization) so they
echo    can be saved/loaded to JSON files with no extra dependencies.
echo.
echo 3. Engine returns sealed classes (CalculationResult, WhatIfResult) instead
echo    of throwing exceptions or returning nullable values. This forces callers
echo    to handle all states (Success, Error, Pending) cleanly via 'when' blocks.
echo.
echo 4. GPA scale is configurable (4.0 or 5.0) - toggled live in Settings screen.
echo.
echo =========================================================================
echo UI ARCHITECTURE DECISIONS (Glassmorphism)
echo =========================================================================
echo.
echo 5. AnimatedBackground draws 3 Canvas orbs using InfiniteTransition.
echo    Each orb has a different speed (5000ms/7500ms/10000ms) so they never sync.
echo    Orb colors come from the active GradePalette (driven by the student's grade).
echo.
echo 6. GlassCard was restructured into 3 separate Box layers using matchParentSize:
echo    Layer 1 (bottom): Blurred frosted background  (blur applied HERE only)
echo    Layer 2 (middle): Border/stroke overlay        (unblurred)
echo    Layer 3 (top):    Content - text/icons/etc     (unblurred)
echo.
echo    WHY: Applying Modifier.blur() to a Box that contains children causes those
echo    children to be composited to near-zero alpha over time = BLACK SCREEN BUG.
echo    This was a critical fix after the user reported the screen going black.
echo.
echo 7. Contextual grade-aware background colors:
echo    A (>=90%%) = Emerald/Teal, B (80-89%%) = Blue/Indigo,
echo    C (70-79%%) = Violet/Purple, D (60-69%%) = Amber/Orange, F (<60%%) = Red
echo.
echo =========================================================================
echo BUGS FIXED
echo =========================================================================
echo.
echo BUG 1: formatGpa returned "3,30" on French locale machines.
echo   CAUSE: String.format("%%.2f") uses system locale (comma on French Windows).
echo   FIX:   String.format(Locale.US, "%%.2f", gpa) forces period decimal separator.
echo   PROOF: All 68 tests pass after fix.
echo.
echo BUG 2: App screen went black over time.
echo   CAUSE: Modifier.blur() applied to GlassCard container Box blurred ALL children.
echo   FIX:   Split GlassCard into 3 stacked layers. Blur only on Layer 1 (background).
echo   FILE:  app/src/main/kotlin/com/gradeengine/ui/components/GlassCard.kt
echo.
echo BUG 3: All data wiped when app was closed.
echo   CAUSE: ViewModel only held data in memory, CourseRepository was never auto-called.
echo   FIX:   Migrated to AndroidViewModel, added auto-save on every mutation and
echo          auto-load in init{} using app internal storage path:
echo          /data/data/com.gradeengine/files/current_course.json
echo   FILE:  app/src/main/kotlin/com/gradeengine/ui/viewmodel/GradeViewModel.kt
echo.
echo BUG 4: Gradle toolchain required JDK 17 download but no resolver was configured.
echo   CAUSE: jvmToolchain(17) triggers auto-download which requires toolchain mirrors.
echo   FIX:   Replaced with explicit compilerOptions { jvmTarget.set(JVM_17) } which
echo          uses the installed JDK (OpenJDK 21) without needing a download.
echo.
echo =========================================================================
echo APP RENAME
echo =========================================================================
echo.
echo The app was renamed from "GlassGrade" to "Grade":
echo   - app/src/main/res/values/strings.xml -> app_name = "Grade"
echo   - app/src/main/AndroidManifest.xml    -> android:label = "Grade"
echo   - DashboardScreen.kt header text      -> text = "Grade"
echo   Internal Kotlin class names (GlassGradeTheme, GlassGradeNavHost) are
echo   private code identifiers and are NOT visible to users - no need to rename.
echo.
echo =========================================================================
echo POWERSHELL COMMANDS (adb is NOT on PATH by default)
echo =========================================================================
echo.
echo Use full paths to the Android SDK tools since PowerShell may not find them:
echo.
echo BUILD APK:
echo   .\gradlew.bat :app:assembleDebug
echo.
echo INSTALL ON DEVICE (-r flag = reinstall keeping data):
echo   ^& "C:\Users\NTS\AppData\Local\Android\Sdk\platform-tools\adb.exe" install -r app\build\outputs\apk\debug\app-debug.apk
echo.
echo CREATE EMULATOR (one-time):
echo   ^& "C:\Users\NTS\AppData\Local\Android\Sdk\cmdline-tools\latest\bin\avdmanager.bat" create avd -n test_device -k "system-images;android-34;google_apis;x86_64"
echo.
echo START EMULATOR:
echo   ^& "C:\Users\NTS\AppData\Local\Android\Sdk\emulator\emulator.exe" -avd test_device
echo   ^& "C:\Users\NTS\AppData\Local\Android\Sdk\emulator\emulator.exe" @test_device
echo.
echo INSTALL ON EMULATOR:
echo   ^& "C:\Users\NTS\AppData\Local\Android\Sdk\platform-tools\adb.exe" install app\build\outputs\apk\debug\app-debug.apk
echo.
echo RUN CORE TESTS (NO Android SDK needed):
echo   .\gradlew.bat :core:test
echo   .\gradlew.bat :core:run
echo.
echo =========================================================================
echo ENHANCEMENTS ADDED
echo =========================================================================
echo.
echo FEATURE 1: What-If UI Card
echo   - Expandable glass card added to DashboardScreen.
echo   - Takes target grade, upcoming weight, and total points.
echo   - Displays visual banner (Green=Achievable, Red=Impossible, Amber=Insufficient).
echo.
echo FEATURE 2: Multi-Course Support
echo   - New start destination: CourseListScreen.
echo   - Courses are now stored in separate files at: /data/data/com.gradeengine/files/courses/
echo   - CourseListViewModel handles directory scanning, creation, and deletion.
echo   - GradeViewModel dynamically sets saveFile path based on selected course name.
echo.
echo FEATURE 3: Grade Trend Chart
echo   - Added GradeSnapshot(timestampMs, gradePercentage) to Course model.
echo   - GradeViewModel auto-appends a snapshot on recalculate if the grade changes.
echo   - GradeTrendChart composable uses Canvas to draw a minimal line chart.
echo   - Maps timestamps to X-axis and grade percentage bounds to Y-axis.
echo.
echo =========================================================================
pause
