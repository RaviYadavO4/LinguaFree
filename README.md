# 🦉 LinguaFree — Gamified Language Learning Android App

[![Android CI](https://github.com)](https://github.com)
[![Kotlin](https://shields.io)](https://kotlinlang.org)
[![Jetpack Compose](https://shields.io)](https://android.com)
[![Architecture](https://shields.io)]()
[![License: MIT](https://shields.io)](LICENSE)

**LinguaFree** is a modern, 100% free, zero-backend gamified language learning Android application inspired by Duolingo. Built completely with **Kotlin**, **Jetpack Compose**, **Clean Architecture**, and **MVVM**, it supports **9+ Indian, Asian, European, and US languages** with offline-first capabilities.

---

## 📱 Screenshots

| Learning Path (Dark UI) | Interactive Lesson & Combo | Tap the Pairs (Match Game) |
| :---: | :---: | :---: |
| <img src="screenshots/01_learning_path.png" width="240"/> | <img src="screenshots/02_lesson_quiz.png" width="240"/> | <img src="screenshots/03_match_game.png" width="240"/> |

| AI Roleplay Tutor | Daily Quests & Badges | Home Screen Glance Widget |
| :---: | :---: | :---: |
| <img src="screenshots/04_ai_tutor.png" width="240"/> | <img src="screenshots/05_quests_widget.png" width="240"/> | <img src="screenshots/06_glance_widget.png" width="240"/> |

---

## ✨ Key Features

- **🌍 9+ Supported Languages:** Learn **Hindi 🇮🇳, Marathi 🇮🇳, Tamil 🇮🇳, Japanese 🇯🇵, Korean 🇰🇷, Spanish 🇪🇸, French 🇫🇷, German 🇩🇪, and English (US) 🇺🇸**.
- **🗺️ Gamified Zig-Zag Learning Path:** 5 color-coded Units & 20 interactive chapters with Star, Headphones, Story Book, Treasure Chest, and Trophy nodes + Popover Start Cards.
- **🎯 5 Interactive Learning & Game Modes:**
    - **Multiple Choice (MCQ)** with instant tap-to-pronounce TTS audio.
    - **Word Bank Sentence Builder** with tactile 3D chips.
    - **Mic Speaking Practice** using Android native `SpeechRecognizer`.
    - **Interactive Chat Stories 📖** with TTS dialogues and comprehension quizzes.
    - **Tap the Pairs (Match Madness) ⚡** 60-second timed matching game across all languages.
- **🤖 AI Roleplay Tutor & Live Translator:** Practice real-life cafe conversations with instant TTS audio, quick reply chips, and English hints.
- **✍️ Alphabet & Script Trainer:** Interactive character grids with Romanization and pronunciation for complete Devanagari Varnamala (`अ - ज्ञ`), Japanese Hiragana, Korean Hangul, and Tamil scripts.
- **🔥 Full Gamification Engine:** Real Daily Streaks, 5 Hearts system, Golden Combo Multipliers (`3x COMBO!`), Lesson Celebration Stats, Daily Quests, Achievements/Badges, Leagues Leaderboard, and a **Gems & Streak Freeze ❄️ Shop**.
- **📱 100% Compose Home Screen Widget:** Built with **Jetpack Glance** to display live Streak and XP right on the Android home screen.
- **🔔 Daily Streak Reminders:** Scheduled background notifications powered by **WorkManager**.
- **📴 Offline-First Architecture:** Automatic Room Database word caching, built-in fallback dictionary, and DataStore preferences—works smoothly even without internet.
- **🧪 Automated Testing & CI:** Includes JVM Unit Tests (`testDebugUnitTest`), Compose UI Tests (`connectedDebugAndroidTest`), and GitHub Actions CI workflow.

---

## 🛠️ Tech Stack & Architecture

- **UI Framework:** Jetpack Compose (Material 3, Custom 3D Tactile Buttons, Android 12+ Splash Screen API)
- **Architecture:** Clean Architecture + MVVM (Model-View-ViewModel) + Unidirectional Data Flow (`StateFlow`)
- **Dependency Injection:** Dagger Hilt
- **Networking:** Retrofit 2 & Gson (MyMemory Free Translation API)
- **Local Storage:** Room Database (Offline Wordbook & Caching) + Jetpack DataStore Preferences
- **Audio & Speech:** Android Native `TextToSpeech` (TTS), `SpeechRecognizer`, and `ToneGenerator`
- **Background & Widgets:** Android WorkManager & Jetpack Glance (`AppWidget`)
- **Testing & CI/CD:** JUnit 4, Jetpack Compose UI Test, and GitHub Actions (`master` branch)

---

## 🚀 Getting Started

1. **Clone the repository:**
   ```bash
   git clone https://github.com/RaviYadavO4/LinguaFree.git
   ```
2. **Open in Android Studio:**
    - Open Android Studio (Ladybug or newer recommended).
    - Select **Open** and choose the cloned `LinguaFree` folder.
3. **Build & Run:**
    - Let Gradle sync all dependencies.
    - Run the app on an Android device or emulator (**API 26+** recommended).

---

## 👨‍💻 Author & Credits

**Developed by Ravi Yadav**
- GitHub: [@RaviYadavO4](https://github.com)

### Credits & Open Source Acknowledgments
- **Translation API:** Powered by [MyMemory Translated API](https://translated.net).
- **UI/UX Inspiration:** Inspired by modern gamified language-learning design patterns.
- **Icons:** Material Symbols & Icons by Google.

---

## 📄 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

```text
MIT License

Copyright (c) 2026 Ravi Yadav

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```
