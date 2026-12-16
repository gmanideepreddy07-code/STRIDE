# STRIDE design system

Code: `core/design-system/.../StrideTheme.kt` for colours and type, `app/.../Pieces.kt` for shared parts.

**Appearance.** Light, Dark or Same as phone. White or near-black page, ink text, grey fills. Buttons are ink, so colour is left for data.

**Colour carries meaning.** Orange is you. Blue is who you compare with. Grey dots are other friends. The grey band is your usual range. Sleep stages use four steps of one blue, always with labels. The red track appears only on Today. Never add a colour per friend: more than two did not stay distinct for colour-blind readers.

**Type.** Inter, bundled, licence in docs/licenses. Use sp, allow wrapping and check at double text size.

**Data.** One ruler for every stat. The scale starts from everyday limits and widens for outliers. Missing is a gap, a dash or words, never zero. Today is never judged against a full day. Only XP has places. Bars in one group share the same width and start at zero.

**Controls.** At least 48dp. 12dp corners. `SubTabs` change the page, `SectionPicker` changes what a chart shows. Charts can be dragged, tapped and adjusted with TalkBack, and every value is also available as text.

**Motion.** Short reveals only. Reduced motion and the system setting turn them off.

**Checks.** Run `updateDebugScreenshotTest` and look at the images. Light, dark, tablet and double text previews are in `app/src/screenshotTest`.
