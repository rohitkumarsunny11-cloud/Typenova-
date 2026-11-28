# TypeNova — Typing Mastery & Arcade Gaming Platform

**Tagline:** *Master Your Speed. Level Up Your Skills.*

TypeNova is an offline-first Android typing practice, code-typing, learning academy, and arcade gaming application built in Kotlin and Jetpack Compose with Material Design 3.

## Features Implemented
- **Home Dashboard**: Best WPM, Average WPM, Best Accuracy, Total Words Typed, Practice Time, Daily Streak, XP & Level bar, Daily Challenge, Quick-Start cards, and Recent Activity with a first-launch empty state.
- **Speed Test Engine**: 15s / 30s / 60s / 120s tests across Easy, Medium, and Hard original passages. Timer starts on the first typed character, stops once on expiration, prevents paste-skipping, supports pause/resume/restart, and computes:
  - `Gross WPM = (Correct Characters / 5) / Elapsed Minutes`
  - `Accuracy = (Correct Keystrokes / Total Attempted Keystrokes) × 100`
  - `Net WPM = max(0, Gross WPM − Uncorrected Errors / Elapsed Minutes)`
- **Word-Only Test**: Individual word queue across Easy Common, Medium Everyday, Advanced, and Academic vocabulary banks (no punctuation/numbers). Press `Space` to submit each typed word; empty skips are blocked.
- **TypeNova Arcade (5 Playable Canvas Games)**:
  - **Type Attack** (Spaceship laser combat with Scout, Interceptor, Cruiser, and Boss enemies)
  - **Word Defender** (Barrier defense against incoming drones)
  - **Meteor Typing** (Diagonal meteor shower interception)
  - **Speed Challenge** (45s blitz with bonus time orbs)
  - **Survival** (Endless escalating waves)
- **Learning Academy**: Beginner, Intermediate, and Advanced tracks (Finger Placement, Home Row, Top Row, Bottom Row, Individual Letters, Common Words, Sentences, Accuracy, Speed) with finger-zone learning guidance.
- **Code Typing Lab**: Python, JavaScript, HTML, CSS, and Java snippets (Beginner & Advanced) with preserved indentation, `TAB`, and `ENTER` support.
- **Virtual QWERTY Keyboard**: Responsive on-screen keyboard with expected-key highlight, optional finger-zone color guidance, synthesized `AudioTrack` key/arcade sound effects, and unified physical + touch input handling via `CentralInputManager`.
- **Certificates**: Locally generated PDF **TypeNova Practice Certificate** via Android `PdfDocument` and `PrintManager`, gated behind `>= 90%` test accuracy and labeled *"Practice certificate — not an accredited qualification."*
- **Leaderboard**: Daily, Weekly, and All-Time tabs displaying clearly labeled **DEMO DATA** alongside your local personal best, with `LeaderboardService` ready for optional future cloud sync.
- **Profile, Backup & Settings**: Local username/avatar, achievements, test history, validated JSON export/import via Android Storage Access Framework, Dark/Light/System themes, font sizing, reduced motion, and reset confirmation.

## Build & Test Commands
```bash
# Run unit & Robolectric tests
gradle :app:testDebugUnitTest

# Build debug APK
gradle :app:assembleDebug

# Build release bundle / APK (requires signing env vars or Android Studio Generate Signed App Bundle / APK)
gradle :app:bundleRelease
```
