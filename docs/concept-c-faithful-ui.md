# Soldiers Duel — Concept C faithful UI pass

## Visual target
Implement the supplied Concept C — Social & Gamified reference board as closely as practical in the native Android Compose app:
- Adventure hub with a bright illustrated castle/forest hero, prominent Play CTA and four feature tiles.
- Dedicated player profile/progression-style header with the existing match record.
- Personalization contained inside Profile, not Home or match setup.
- Persistent Home / Profile bottom navigation.
- Dedicated match setup screen opened from Play.
- Existing gameplay board and HUD retained with the forest / warm wood visual language.

## Existing feature mapping (no invented gameplay)
The concept's illustrative tiles are connected only to existing capabilities:
- Challenges → existing How to Play screen.
- Rewards → existing Statistics screen.
- Friends → existing local 2-player setup.
No online multiplayer, friend system, puzzle mode, rewards currency, XP, achievements or battle pass is implemented or claimed.

## Strict logic boundary
UI/navigation only. Do not modify:
- GameEngine or move generation / validation.
- Minimax AI or difficulty behaviour.
- GameViewModel gameplay methods, turn flow, match timer, result calculation or undo history.
- GameModels / match state schema or settings persistence.
- StatsRepository / StatsTracker calculation.
- Ad SDK setup or ad placement.

The only MainActivity change is presentation navigation between Home hub and the existing match setup screen. The existing ViewModel destination and game state remain authoritative.

## Files changed in this pass
- Add HomeHubScreen with a Compose-drawn adventure illustration and existing-feature shortcuts.
- MainActivity: Home hub / setup presentation state, Home/Profile bottom nav and back behaviour.
- MenuScreen: dedicated match setup header/back affordance; match options and callbacks unchanged.
- ProfileScreen: player identity and existing stats summary; personalization controls remain here.
- Stats and How-to-Play accent colours aligned with Concept C.

## Validation checklist
- [ ] Run unit tests and Android lint.
- [ ] Build debug APK.
- [ ] Verify Home → Play → Setup → Start Game.
- [ ] Verify Home → Challenges (How to Play) → Back.
- [ ] Verify Home → Rewards (Statistics) → Back.
- [ ] Verify Friends opens existing local 2-player setup.
- [ ] Verify Profile personalization persists after navigating away and relaunching.
- [ ] Verify Home/Profile bottom navigation and Android Back.
- [ ] Play both 5×5 and 9×9 games in AI and local 2-player modes.
- [ ] Verify legal moves, captures, chain jumps, undo, hints, pause, restart, results and ads are unchanged.

No app version bump, release build or automatic merge is included.
