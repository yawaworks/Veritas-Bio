# Veritas Bio — Phase 1 Project Skeleton

This is a real, working Android Studio project skeleton for the Phase 1 MVP:
**scan a medicine → OCR + fuzzy match → save to local DB → set a reminder →
get notified even if the app is closed.**

Everything here uses the free stack from the project plan: Kotlin, Jetpack
Compose, Room, ML Kit (on-device OCR), and AlarmManager. No paid APIs, no
API keys required to run this skeleton as-is.

## 1. Install Android Studio

1. Download Android Studio (free) from https://developer.android.com/studio
2. Run the installer and let it install the Android SDK when prompted
   (accept the default SDK platform — Android 14/15 — and the emulator
   components if you want to test without a physical phone).
3. First launch can take a while — it downloads Gradle and SDK components.

## 2. Open this project

1. Unzip this folder somewhere on your machine.
2. Open Android Studio → **File → Open** → select the `veritas-bio-app`
   folder (the one containing `settings.gradle.kts`).
3. Let Gradle sync automatically. First sync can take 5–15 minutes as it
   downloads dependencies (Compose, Room, ML Kit, CameraX).
4. If Gradle asks to upgrade the Android Gradle Plugin or Kotlin version,
   it's safe to accept — the versions pinned here were current as of this
   write-up but Google/JetBrains ship new ones often.

## 3. Run it

1. Create a virtual device (**Device Manager → Create Device**) or plug in
   an Android phone with USB debugging enabled.
2. Click the green ▶ Run button.
3. The app installs and opens to the Home screen (empty medicine list).

## 4. Try the core flow

1. Tap **Scan Medicine** → grant camera permission → take a photo of any
   text (a real medicine box, or even a printed word like "Paracetamol"
   works for testing).
2. If it matches something in the seed drug list
   (`matching/LocalDrugDatabase.kt`), you'll land on the medicine detail
   screen.
3. Tap **Add Reminder**, pick a time, save.
4. Check **View Reminders** from the home screen — toggle or delete it.
5. Wait for the scheduled time (or set it a minute in the future to test)
   — a notification should fire even if you close the app.

## 5. What's stubbed vs. what's real

**Fully working:**
- On-device OCR (ML Kit) — no internet needed
- Fuzzy matching (Levenshtein) against the seed drug list
- Room database for medicines and reminders
- AlarmManager-based reminders that survive Doze mode and reboot

**Stubbed / needs your next pass:**
- `LocalDrugDatabase.kt` has ~12 hand-typed drugs. Replace this with a
  bundled dataset from India's NLEM or a build-time RxNorm/openFDA pull
  (see the project doc's Section 4.4 for sources).
- No MediBot chatbot yet (Gemma-on-device via MediaPipe) — this is the
  next Phase 1 piece to add.
- No Alternative Medicine Matrix (cheaper generics) yet.
- App icon is a placeholder vector — swap `ic_launcher_foreground.xml`
  for a real brand mark before any store listing.
- `ScanScreen` uses `TakePicturePreview`, which returns a low-resolution
  thumbnail — fine for testing OCR accuracy on this scaffold, but for a
  polished capture experience, upgrade to a full CameraX preview screen
  later (the `camera-view` dependency is already included for this).

## 6. Recommended next step

Once you've confirmed this runs, the fastest way to keep building is to
install **Claude Code** and point it at this project folder — it can run
Gradle builds directly, catch compile errors, and iterate with you far
faster than copy-pasting files through a chat interface.

## Project structure

```
app/src/main/java/com/veritasbio/app/
├── MainActivity.kt              # Compose entry point
├── VeritasBioApp.kt              # Application class, DB + repo init
├── data/                         # Room entities, DAO, database, repository
├── ocr/                          # ML Kit OCR wrapper
├── matching/                     # Fuzzy matcher + seed drug list
├── reminders/                    # AlarmManager, receivers, notifications
├── viewmodel/                    # MediScanViewModel — binds UI to data
└── ui/
    ├── theme/                    # Colors, typography, Material3 theme
    ├── navigation/                # NavGraph
    └── screens/                  # Home, Scan, MedicineDetail, Reminders, AddReminder
```
