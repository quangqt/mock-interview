# UI revamp + dashboard (project 3 of 3) - design

Date: 2026-12-12. Status: built 2026-12-12 ("ok lam tiep du an 3 di"; the look is Claude's call).

## Intent
The app now has eight screens (practice setup, session, report, history, notebook, review, reading)
behind a thin top bar, and opens on a form. Quang uses it daily to practise English speaking/reading and
interviews. The home screen should answer one question: what should I practise now? Then let him start
in one click, and show that the habit is building (streak, activity, notebook progress).

Non-goals: new features beyond the dashboard, dark mode, accounts.

## Concept: vở ô li + bút đỏ
Every Vietnamese learner grew up writing in a vở ô li (the small-grid school notebook with a red margin
line), in purple ink (mực tím), corrected by a teacher's red pen. This app is exactly that: a notebook
where an AI teacher corrects you. The visual identity borrows those three things and nothing else.

- Colour
  - page `#F4F7FC` behind panels `#FFFFFF`, sidebar paper `#FCFDFF` (cool whites, not cream)
  - grid `#D9E3F2` (ô li line blue, used for borders and the grid texture)
  - ink `#3D2C8D` (mực tím: primary actions, active nav, activity marks), ink-soft `#EEEAFB`
  - red pen `#D62839` (mistakes, due counts, the margin line in a lighter tint `#F3B3BA`)
  - highlighter `#FFE45C` (things to learn), leaf `#1F8A5B` (correct, mastered)
  - text `#1C1B29`, muted `#67667A`
- Type
  - Be Vietnam Pro (designed for Vietnamese diacritics) for all UI text; scale 13 / 16 / 20 / 25 / 31.
  - Patrick Hand (has Vietnamese glyphs) only where the "teacher" writes: red-pen corrections in the
    feedback card, the streak number and today's note on the dashboard. Nowhere else.
- Layout
  - Left sidebar like the notebook margin: nav on the left, a red margin line as its right edge.
    On narrow screens it becomes a top bar that scrolls horizontally.
  - Content left-aligned, max 920px. Panels get 1px grid-blue borders, 10px radius, no soft shadows.
  - The ô li grid texture appears only on the dashboard "today" panel (full grid: 8px + 32px) and the
    feedback card (32px squares only, lighter, because its text is dense), so it stays meaningful.
- Motion: one moment only. The red-pen strike over a mistake draws in when a feedback card appears.
  Disabled under prefers-reduced-motion.
- Copy rules: sentence case everywhere (drop the all-caps labels), plain verbs.

```
┌ margin ─────┐┃ Chào buổi sáng · Thứ Bảy 12/12
│ Mock Inter. │┃ ┌ today (ô li) ────────────────────────┐ ┌ streak ─┐
│ Trang chủ   │┃ │ 5 mục cần ôn, 1 buổi đang dở          │ │  6      │
│ Luyện tập   │┃ │ [Ôn 5 mục]  [Tiếp tục: Backend Eng.]  │ │ ngày    │
│ Sổ tay      │┃ └───────────────────────────────────────┘ └─────────┘
│ Ôn tập (5)  │┃ Bắt đầu luyện: [Phỏng vấn CV] [Chuyên ngành] [Giao tiếp]
│ Luyện đọc   │┃ 12 tuần qua: ▪▪▫▪▪▪▫ ... (ô li grid, ink marks)
│ Lịch sử     │┃ Sổ tay: 42 đã lưu · 5 cần ôn · 8 đã thuộc   | Gần đây: 5 buổi + điểm
└─────────────┘┃
```

Self-review against generic defaults: no cream/terracotta, no dark+acid accent, no card grid with
gradient washes, no all-caps eyebrows. The one bold element is the notebook identity (margin line,
grid, red pen); everything else stays quiet.

## Data
New `GET /api/v1/dashboard`: streak (consecutive days with at least one answer or review, alive if the
last active day is today or yesterday), today's count, activity per day for 84 days (answers + reviews,
server time zone = the user's machine), notebook stats, the latest in-progress session, 5 recent sessions.
Session list items gain answeredCount / totalTurns (for "continue" progress).

## Routes
`/` = dashboard, `/practice/new?mode=...` = setup (was `/`).
