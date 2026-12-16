# Soldiers Duel — Concept C implementation

## Direction
Social & Gamified / adventure-led visual language. The redesign uses a friendly strategy-adventure aesthetic: forest greens, warm ivory surfaces, orange primary actions, lagoon teal secondary accents, soft botanical backgrounds, and rounded high-contrast components.

## Applied in this PR
- Replaced the previous blue/pink Silk & Sky palette with the Concept C forest, orange, teal and cream palette.
- Updated the Material 3 color scheme and typography hierarchy to use a stronger, more contemporary sans-serif for screen headings and controls while retaining the display face for the brand title.
- Restyled the home/setup, in-game HUD and board container, statistics, how-to-play, and shared UI components to use the new visual language.
- Changed the first-run board preset to Forest Grove and first-run player colors to Sienna/Orange and Jade/Green.
- Renamed the former Botanical preset to Forest Grove and Silk & Sky preset to Classic.

## Existing gameplay preserved
This is a visual redesign only. It does not add online multiplayer, friends, leaderboards, challenges, daily rewards, coins, shops, battle passes, or other features shown as illustrative ideas in the concept exploration. Existing supported modes, board sizes, AI levels, move/capture rules, undo, hints, pause, statistics, sound, animations and board customization remain the source of truth.

## Review checklist
- [ ] Build debug APK and run unit tests.
- [ ] Check Home/Profile navigation and Android back behaviour.
- [ ] Confirm personalization controls are available only from Profile, not Home.
- [ ] Check first launch and saved-settings migration.
- [ ] Review 5×5 and 9×9 boards in Forest Grove and other existing board themes.
- [ ] Verify PVP and AI match flows, undo, hints, pause, restart, result overlay.
- [ ] Verify statistics, rules, accessibility labels and small-screen scrolling.
- [ ] Check banner ad placement and safe-area insets after visual changes.

## Scope
No application version bump or release artifact is included. Merge only after visual review and CI validation.
