# Skill-Exchange Android App
### Android App Development using GenAI — Self-Employment Track

A **Barter Economy platform** for rural technicians. Village artisans trade skills
instead of money — 1 service hour = 1 Skill Point.

---

## Quick Setup (5 steps)

### Step 1 — Open in Android Studio
- File → Open → select this folder → wait for Gradle sync (3–5 min)

### Step 2 — Add Firebase
1. Go to [console.firebase.google.com](https://console.firebase.google.com)
2. Create project "SkillExchange"
3. Add Android app with package: `com.skillexchange`
4. Download `google-services.json` → paste into `app/` folder
5. Enable: **Authentication → Phone** and **Firestore → Test mode**

### Step 3 — Add Gemini AI Key
1. Go to [aistudio.google.com/app/apikey](https://aistudio.google.com/app/apikey)
2. Create API key → copy it
3. Open `local.properties` → add:
   ```
   GEMINI_API_KEY=your_key_here
   ```

### Step 4 — Connect Phone
- Settings → About Phone → tap Build Number 7× → USB Debugging ON → plug in

### Step 5 — Run
- Press Ctrl+F9 to build → click green ▶ Play button

---

## Project Structure
```
app/src/main/java/com/skillexchange/
├── data/
│   ├── model/        Models.kt         — User, NeedPost, SwapOffer, ChatMessage
│   └── repository/   UserRepository    — Firestore + Skill Points + Trust Score
│                     NeedPostRepository — Real-time Skill Board with filter
│                     SwapRepository    — Dual-confirm swap + point transfer
│                     GeminiRepository  — AI swap match, skill tag, chat assist
├── di/               AppModule.kt      — Hilt dependency injection
└── ui/
    ├── screens/auth/  Phone OTP login
    ├── screens/board/ Skill Board + Create Post (with AI category)
    ├── screens/swap/  Swap offers + dual-confirm + chat
    └── theme/         Green community theme
```

## Success Criteria (Student Checklist)
- [x] Need Posts filterable by Skill Required (Firestore .where() query)
- [x] Trust Score updates ONLY after both parties confirm (dual-confirm transaction)
- [x] Community-focused, icon-led friendly UI (Jetpack Compose + Material 3)
- [x] Skill Point ledger (1 hr = 1 pt, Firestore atomic transaction)
- [x] GenAI swap suggestions (Gemini 1.5 Flash)

## Tech Stack
| Layer | Technology |
|-------|-----------|
| Language | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Repository |
| Database | Firebase Firestore (real-time) |
| Auth | Firebase Phone OTP |
| Notifications | Firebase Cloud Messaging |
| AI | Google Gemini 1.5 Flash |
| DI | Hilt |
