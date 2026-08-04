# Veritas Bio

**An offline-first AI assistant for medicine, food & cosmetic safety.**

Veritas Bio scans medicine packaging, matches it against a local drug
database, schedules reminders that survive reboots and Doze mode, and
answers medication questions through an on-device chatbot — all without a
network call for the core flow. Built as a real, working Android Studio
project, not a mockup.

## What works right now

- **Scan → identify → save** — ML Kit OCR reads a medicine package,
  Levenshtein-based fuzzy matching resolves noisy text against a local drug
  list, the result is saved to Room.
- **Reminders that actually fire** — AlarmManager schedules daily
  notifications that survive Doze mode and device reboot (`BootRescheduleReceiver`
  reschedules everything on boot).
- **MediBot** — an on-device chatbot (Gemma 3, via MediaPipe's LLM Inference
  API) that answers questions grounded in your own scanned medication list.
  Runs fully offline once the model is on the device — no API key, no cloud
  call, no quota. System-prompt guardrails keep it scoped to medication
  questions rather than open-ended chat, and it never recommends starting,
  stopping, or changing a dose — it always defers to a doctor or pharmacist
  for that.

## What's next (not built yet)

- Drug interaction checking (cross-referencing a user's full medication list
  for unsafe combinations)
- Alternative Medicine Matrix (cheaper generic suggestions)
- Food and cosmetics modules (ingredient conflict checking, reusing the same
  OCR pipeline)
- A larger, curated drug reference dataset — the current one is ~12
  hand-typed entries for testing

See `Veritas_Bio_Project_Proposal.docx` for the full roadmap and rationale.

## 1. Install Android Studio

1. Download Android Studio (free) from https://developer.android.com/studio
2. Run the installer and let it install the Android SDK when prompted.
3. First launch can take a while — it downloads Gradle and SDK components.

## 2. Open this project

1. Clone or unzip this repo somewhere on your machine.
2. Android Studio → **File → Open** → select the folder containing
   `settings.gradle.kts`.
3. Let Gradle sync. First sync can take 5–15 minutes (Compose, Room, ML Kit,
   CameraX, MediaPipe).

## 3. Run the core flow (scan + reminders)

1. Create a virtual device or plug in a phone with USB debugging enabled.
2. Click ▶ Run.
3. **Scan Medicine** → grant camera permission → photograph any text (a real
   medicine box, or a printed word like "Paracetamol" for testing).
4. If it matches the seed list (`matching/LocalDrugDatabase.kt`), you land on
   the medicine detail screen. Add a reminder, then check **View Reminders**.
5. Set a reminder a minute in the future to confirm notifications fire even
   with the app closed.

## 4. Set up MediBot (on-device chatbot)

MediBot needs a Gemma `.task` model file pushed to the device — it's too
large to bundle in git. Full instructions, including where to download it
and the exact `adb push` command, are in **`MODEL_SETUP.md`**.

Short version:
1. Download `gemma3-1b-it-int4.task` from
   [`litert-community/Gemma3-1B-IT`](https://huggingface.co/litert-community/Gemma3-1B-IT)
   on Hugging Face (accept the Gemma license first).
2. `adb push gemma3-1b-it-int4.task /sdcard/Android/data/com.veritasbio.app/files/`
3. Open the app → **Ask MediBot** from the Home screen.

Model loading is genuinely slow the first time, especially on an emulator —
that's expected, not a bug.

## 5. What's stubbed vs. what's real

**Fully working:**
- On-device OCR (ML Kit)
- Fuzzy matching (Levenshtein) against the seed drug list
- Room database for medicines and reminders
- AlarmManager-based reminders that survive Doze mode and reboot
- MediBot on-device chatbot (Gemma 3 via MediaPipe), grounded in the user's
  scanned medication history

**Stubbed / needs a next pass:**
- `LocalDrugDatabase.kt` has ~12 hand-typed drugs. Replace with a bundled
  NLEM dataset or a build-time RxNorm/openFDA pull (see the project doc's
  §4.4 for sources).
- No drug interaction checker or Alternative Medicine Matrix yet.
- App icon is a placeholder vector.
- `ScanScreen` uses `TakePicturePreview`, which returns a low-resolution
  thumbnail — fine for OCR testing, worth upgrading to a full CameraX
  preview later (the `camera-view` dependency is already included).
- MediBot's small on-device model (1B params) doesn't always hold to the
  "medication questions only" guardrail perfectly — it's a known tradeoff
  of running a small model fully offline. The 4B variant follows
  instructions more reliably if that matters more than load time/footprint.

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
├── chatbot/                      # MediBot: MediaPipe engine + prompt builder
├── viewmodel/                    # MediScanViewModel, MediBotViewModel
└── ui/
    ├── theme/                    # Colors, typography, Material3 theme
    ├── navigation/                # NavGraph
    └── screens/                  # Home, Scan, MedicineDetail, Reminders,
                                   # AddReminder, Chat
```

## License

Not yet decided — pick one before this goes public if it isn't already.