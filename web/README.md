# TypeNova Web

**Master Your Speed. Level Up Your Skills.**

This `/web` directory contains the standalone React + TypeScript + Vite web application for TypeNova, cleanly separated from the native Kotlin/Jetpack Compose Android application at the repository root.

## Features Included
- **Home Dashboard**: Live WPM, accuracy, XP level progress bar, daily streak, daily challenge status, achievements, and session history.
- **Typing Speed Test**: 15s / 30s / 60s / 120s countdown timer starting on first keystroke, Easy/Medium/Hard passages, Pause/Resume, Net/Gross WPM, and Printable Practice Certificate (>=90% accuracy).
- **Word-Only Typing Test**: 4 word categories (`Easy Common`, `Medium Everyday`, `Advanced`, `Academic`) with Spacebar submission blocking empty skips.
- **Type Attack & Arcade Hub**: 5 playable HTML5 Canvas games (`Type Attack`, `Word Defender`, `Meteor Typing`, `Speed Challenge`, `Survival`) supporting physical keyboards, touch keys, and mobile IME.
- **Python Coding Academy**: 33 structured modules across Beginner (16), Intermediate (12), and Data Science (5) with English + Hindi explanations, 3-level code typing drills, 3-question quizzes, coding challenges, 9 guided projects, and a safe offline reference simulator.
- **Code Typing & Learn Typing**: Multi-language syntax drills (Python, JS, HTML, CSS, Java) with Tab indentation + color-coded touch-typing drills.
- **Leaderboard, Settings & Backup**: Demo ranks compared against your real local Personal Best, Dark/Light/System themes, sound FX, virtual keyboard toggles, JSON export/import, and local data reset.
- **LocalStorage Persistence**: All web progress persists in browser `localStorage` without requiring backend keys or sign-in.

## Local Development

```bash
cd web
npm install
npm run dev
```

## Production Build Verification

```bash
cd web
npm run build
npm run preview
```

The production static bundle is emitted into `web/dist`.

## Deploy to GitHub + Vercel (Free Plan)

1. Push the repository (including both root Android files and the `web/` folder) to GitHub:
   ```bash
   git add .
   git commit -m "Add TypeNova React + Vite web application"
   git push origin main
   ```
2. Open [Vercel](https://vercel.com/) and select **Add New -> Project**, then import your GitHub repository.
3. Configure the **Project Settings** carefully:
   - **Root Directory**: `web`
   - **Framework Preset**: `Vite`
   - **Build Command**: `npm run build`
   - **Output Directory**: `dist`
   - **Environment Variables**: None required (runs offline-first with `localStorage`).
4. Click **Deploy**. `web/vercel.json` automatically configures SPA fallback rewrites (`/(.*) -> /index.html`) so direct navigation or browser refreshes on nested routes like `/python-academy` or `/arcade` work cleanly without 404s.
