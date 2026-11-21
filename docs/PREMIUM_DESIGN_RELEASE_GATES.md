# NISAA CARE — Premium Native Design & Release Gates

Status: design contract; not a claim that the implementation passes.

## Product direction
- Native Android, not web-like dashboards. Calm ivory/rose/plum palette with restrained glass effects; light and dark themes; legible typography, accessible contrast and 48dp touch targets.
- Swahili, English, Arabic with genuine RTL mirroring, localized dates and font testing.
- Home centers a custom biological cycle wheel and a concise status summary. Do not present a predicted fertile window as certainty or contraception.
- Wheel uses a circular day track, clear day divisions, legend, current-day pointer, and accessible equivalent text. Distinguish recorded menstruation from estimated future dates. Show confidence/uncertainty and missing-data states. No diagnostic language.
- Tap a day to open a bottom sheet with phase context, recorded symptoms, notes and editing; maintain visible back navigation.
- Calendar is an alternate full screen view with swipeable months, recorded versus predicted legend, and keyboard/screen-reader navigation.
- Avoid decorative cards everywhere: prefer native sections, bottom sheets, edge-to-edge content, concise top app bars, and carefully limited surface layering.
- Onboarding: privacy first, explicit optional inputs, ability to skip relationship setup, clear informed consent and data deletion/export.
- Islamic context: separate jurisprudential guidance from medical estimates; show verified sources and review status, with no fabricated quotations or universal rulings.
- Spouse sharing: explicit granular opt-in, expiration/revocation, and no access to private notes by default; relationship status never implies consent.
- Notifications are private by default and user-controlled; no sensitive content on lock screen by default.
- Offline-first and encrypted sensitive values; never log sensitive health or relationship data.

## Design tokens and UI checks
- Establish semantic tokens for background, surface, primary, secondary, outline, success, caution, predicted, recorded, text, and focus.
- Use dynamic font scaling, minimum 4.5:1 contrast for normal text, accessible touch sizes, screen-reader descriptions and reduced-motion fallback.
- Test compact 360dp and 412dp widths, tablet, landscape, dark/light, font scale 200%, Arabic RTL and screen reader.
- Motion: subtle wheel transitions only when data changes, short screen transitions, no long boot splash.

## Release acceptance gates
1. Verify Gradle unit tests and assembleDebug on a clean clone.
2. Install and inspect on physical Android device; verify each navigation route and persistence after process death.
3. Validate cycle engine against deterministic edge cases: irregular cycles, missing periods, postpartum or pregnancy exclusion where applicable, and timezone/date boundaries. Ensure uncertainty is surfaced.
4. Verify encrypted storage, permissions, QR/pairing expiration, revocation and relationship isolation.
5. Validate medical and Islamic source provenance; publish only reviewed material.
6. Check localization completeness and Arabic RTL, accessibility, privacy disclosures and data deletion.
7. Test optional ads and consent without disrupting sensitive screens.
8. Sign release build with owner-provided key and perform store-policy review.

No production-ready label until all gates have recorded evidence.
