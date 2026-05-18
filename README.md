# 🏆 Kabaddi Arena — Personal Performance Scout

A **GenAI-inspired Android app** that digitizes Kabaddi match statistics, helping rural players get noticed by Pro-Kabaddi scouts through data-driven performance tracking.

---

## 📱 Features

| Feature | Description |
|---|---|
| **Live Logger** | Tap-to-log Raids & Tackles during a live match with undo support |
| **Court Heatmap** | Touch the court to mark where each action happened; visualized as a glow overlay |
| **Performance Card** | Shareable image card: Total Points, Raid %, Tackle %, Super Raids/Tackles |
| **Charts** | Bar chart (event breakdown) + Pie chart (raid vs tackle distribution) |
| **Match History** | All past matches stored in Room DB, filterable with full stats |
| **Video Link** | Attach a YouTube/video URL to commemorate your best raid |
| **Undo** | Instantly undo the last logged event |
| **Dark Theme** | High-contrast sports-dark UI optimized for outdoor & arena use |

---

## 🏗 Architecture

```
KabaddiArena/
├── data/
│   ├── model/          # Match, MatchEvent, EventType, MatchStats
│   ├── db/             # Room Database, DAOs, TypeConverters
│   └── repository/     # KabaddiRepository (single source of truth)
├── ui/
│   ├── home/           # HomeFragment + HomeViewModel
│   ├── match/          # LiveMatchActivity + ViewModel + CourtView + Adapter
│   ├── history/        # HistoryFragment + HistoryViewModel + Adapter
│   └── stats/          # PlayerStatsActivity (Performance Card + Charts)
└── utils/              # Utilities
```

**Stack:** Kotlin • MVVM • Room DB • LiveData • ViewBinding • MPAndroidChart • Navigation Component • Material Design 3

---

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- Android SDK 34
- Kotlin 1.9.x
- Java 17

### Steps

1. **Clone / Extract the project**
   ```bash
   unzip KabaddiArena.zip
   cd KabaddiArena
   ```

2. **Open in Android Studio**
   - File → Open → Select the `KabaddiArena` folder

3. **Add Bebas Neue Font** *(optional but recommended)*
   - Download from https://fonts.google.com/specimen/Bebas+Neue
   - Place `BebasNeue-Regular.ttf` into `app/src/main/res/font/` as `bebas_neue_regular.ttf`

4. **Add JitPack repository** for MPAndroidChart
   
   In `settings.gradle`, your `dependencyResolutionManagement` block already has `mavenCentral()` and `google()`. Add JitPack:
   ```groovy
   repositories {
       google()
       mavenCentral()
       maven { url 'https://jitpack.io' }  // ← Add this
   }
   ```

5. **Sync Gradle** → Build → Run on device/emulator (API 24+)

---

## 🎮 User Flow

```
Splash Screen
    │
    ▼
Home Screen ──────────────────────────┐
    │  [START NEW MATCH]               │  [RESUME MATCH]
    ▼                                  ▼
New Match Dialog              Live Match Activity
  • Player Name                  • Court tap → set position
  • Opponent Team                • Raid buttons: Touch, Bonus, Super, Empty, DoOrDie, Caught
  • Venue                        • Tackle buttons: Tackle, Super Tackle
  • Date picker                  • Live stats strip (Points, Raid%, Tackle%)
    │                             • ↩ Undo last event
    ▼                             • 🏁 End Match
Live Match Activity
    │  [END MATCH]
    ▼
Player Stats Activity
  • Performance Score (0–100)
  • Shareable Performance Card
  • Court Heatmap
  • Bar Chart + Pie Chart
  • 📹 Attach video link
    │
    ▼
History Fragment (via bottom nav)
  • List of all past matches
  • Tap any match to view full stats
```

---

## 📊 Event Types

| Event | Type | Points |
|---|---|---|
| Touch Point | Raid ✅ | +1 |
| Bonus Point | Raid ✅ | +1 |
| Do-or-Die Raid | Raid ✅ | +1 |
| Super Raid | Raid ✅ | +2 |
| Empty Raid | Raid ❌ | 0 |
| Caught (Out) | Raid ❌ | -1 |
| Tackle | Tackle ✅ | +1 |
| Super Tackle | Tackle ✅ | +2 |

---

## 📐 Performance Score Formula

```
Score = totalPoints + (raidSuccessRate × 0.3) + (tackleSuccessRate × 0.2)
Clamped to: 0 – 100

Rating Bands:
  80–100 → ⭐ ELITE
  60–79  → 🔥 STRONG
  40–59  → 💪 GOOD
  20–39  → 📈 DEVELOPING
  0–19   → 🌱 BEGINNER
```

---

## 🎨 Design System

| Token | Value |
|---|---|
| Background | `#0D1117` (GitHub dark) |
| Surface | `#1C2128` |
| Accent Orange | `#F78166` |
| Gold | `#E3B341` |
| Green (success) | `#3FB950` |
| Blue (tackle) | `#58A6FF` |
| Red (miss/out) | `#DA3633` |
| Purple (super) | `#BC8CFF` |

---

## 🧪 Success Criteria Checklist

- [x] **Live Logger** — Undo last tap via ↩ button
- [x] **Performance Card** — Shareable via Android Share Sheet as PNG image
- [x] **Fast UI** — All DB ops on coroutines, UI on main thread; no blocking
- [x] **Court Heatmap** — Canvas-drawn with RadialGradient glow per event type
- [x] **Room DB** — Match-wise history persisted locally
- [x] **Charts** — MPAndroidChart bar + pie charts with animation

---

## 🌾 Impact

> *"Digitizing performance data to bridge the gap between the village ground and the Pro Kabaddi League"*

Kabaddi Arena empowers rural athletes to:
- **Track** their strengths (high raid success) and weaknesses (empty raids)
- **Share** proof of performance on social media to attract scouts
- **Improve** by reviewing historical match trends match-by-match

---

## 📄 License
MIT License — Free for educational and personal use.
