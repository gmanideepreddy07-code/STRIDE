# STRIDE design system — foundation draft

Background #08090A; surface #191C21; text #F5F6F7; secondary text #9098A4 (foundation uses lighter #ADB5C0 for small body copy). Activity #C5FA78; recovery #75C9FF; sleep #B9A0FF; reward #FFBD70.

Editorial hierarchy: short uppercase eyebrow, large headline, generous open space, selective asymmetric surface, content separated by rules. Spacing scale 4/8/12/16/24/32. Touch controls minimum 48dp. Screen gutters 24dp. Brand motif: three orbit points representing equal wellness pillars.

Typography target: licensed Space Grotesk headings, Inter body, JetBrains Mono numerals. Space Grotesk, Inter and JetBrains Mono font assets are now bundled; OFL licenses are in docs/licenses. Use scalable sp units. Avoid single-line constraints on essential text.

Six palette prototypes: Midnight AMOLED, Graphite, Nothing Mono, Ocean, Aurora, Light. Palette switching persists. Contrast audit, custom accents, previews and cosmetic unlocks are pending.

M1 preview adds bounded 180–650 ms fades, entrance motion, chart reveals, navigation emphasis and expandable data notes. No endless animations. Profile includes persistent reduced motion; system animation disabling is observed on resume. Custom Canvas navigation icons replace font glyphs. Haptics and full device accessibility verification remain pending.

Visual acceptance: emulator screenshots for all five destinations at compact and tablet sizes; 1.0/1.5/2.0 font scales; all six themes; accessibility review. Five host-rendered analytics previews have been inspected; see docs/VISUAL_REVIEW.md. Full emulator/device coverage is pending. Do not mark M1 complete.

## Data visualization update — 2026-12-09

Activity uses a smooth seven-point curve with a zero-based 0–10k scale, selected-day marker, subtle area fill and exact values. Scrollable date chips support non-gesture selection. Weekly total and daily average are calculated from the same synthetic dataset.

Sleep uses a segmented ring with independently labeled stage durations. Awake time is shown separately from time asleep; segment durations sum to the in-bed window. Color is supported by text labels. No provider sleep score is invented.

Recovery uses an intentionally unscored empty state with labeled missing metrics. The progression track displays actual zero XP while Google Health integration is pending. Charts do not grant rewards.

Visual checks completed for five actual native Compose host renders for activity, sleep, recovery, light theme and enlarged text. These are not emulator/device tests and do not close the M1 gate for all destinations/themes/sizes.
