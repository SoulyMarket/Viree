# Viree: visual redesign ("Editorial glass")

Status: approved by the user on 2026-11-29, with two changes (Arial-like font, iOS-like motion), both included below.

## Intent

The app (renamed Viree) currently uses a dark crimson gradient background, cards with 18dp corners and a heavy bold headline style. The user wants it to feel like BMW's and Apple's websites: sleek, minimal, calm, with "liquid glass" surfaces and very smooth edges. This is a restyle of the existing Java + XML app. Behaviour, data, navigation and the TP1 structure do not change.

The user chose direction **C "Éditorial"** from a three-way mockup (A glass everywhere, B matte, C editorial). Mockup file: `scratchpad/bs/home-styles.html` (session scratchpad, not in the repo).

## Goals

1. Flat backgrounds everywhere. The only gradients in the app are on buttons.
2. Glass surfaces: translucent fill, 1dp light edge, a faint top highlight, soft shadow.
3. Very rounded shapes: cards about 28dp, inputs about 20dp, buttons fully pill-shaped.
4. Editorial typography: a large, light headline, small uppercase labels with letter spacing, generous spacing, few elements per screen.
5. Bottom bar becomes a floating glass pill with icons only (labels stay as content descriptions for accessibility).
6. All 18 screens look like one family. The key screens (Home, Login, Alarm, Crash, Live ride, Ride details, Plan a ride) get reworked layouts. The rest inherit the new theme and get spacing fixes.
7. The user's icon set stays. The animation system stays but is retuned to feel like iOS (see Motion).

## Non-goals

- No change to features, fake data, navigation or the Intent flow.
- No new library, no Compose, no Kotlin. TP1 rules stay: Java, XML views, header comment in every file, French texts, fake data.
- No light theme.
- No pixel-copy of BMW or Apple (their fonts are licensed and not available).

## Anti-goals (would be a failure even if it compiles)

- Any gradient remaining outside buttons (backgrounds, cards, the nav bar, headers, the slide track excluded because it is a button).
- Glass that hurts readability: text on glass must keep a contrast ratio of at least 4.5:1.
- Janky scrolling or slow screens on older phones because of heavy blur.
- Screens that look different from each other.

## Constraints

- minSdk 26. Real "blur what is behind" only exists on Android 12+ (API 31) and only for windows. Normal views cannot do it.
- Node is not installed, so the visual companion server is not available. Mockups are plain HTML opened in a browser.
- The app was never run on a device by the assistant. The user runs it in Android Studio and sends screenshots, so the visual result is verified by the user.
- Existing verification must keep passing: `assembleDebug`, 35 unit tests (24 Robolectric smoke tests that open every screen), lint with 0 errors.

## Approaches considered

1. **Restyle through shared parts, then rework key layouts (picked).** Change colour tokens, shape drawables, text styles, toolbar and bottom bar once, so all screens follow, then rework the seven important layouts. Consistent, low risk, reviewable.
2. **Rewrite every layout from scratch.** Most freedom, but slow, easy to break, and screens drift apart.
3. **Theme only.** Fast, but screens would look like the old layouts in new colours, not like mockup C.

The user handed the "how" to the assistant, so option 1 is the assistant's call, not something the user agreed to.

## Design decisions the user made

- Direction C (editorial): large light headline, lots of empty space, pill buttons, icon-only floating bottom bar.
- Sleek and minimal, with liquid glass where possible, very smooth edges and buttons.
- No gradients anywhere, except on the buttons.

## Design (the assistant's calls, marked as such)

**Colour.** Flat page background `#0A0708` (all screens). Alarm and Crash use a flat, slightly crimson-tinted dark (calls: `#12060A` and `#1A060B`) instead of gradients. Crimson `#641220` and powder pink `#D4939E` stay as the identity. Text colours stay.

**Glass (call).** Faux glass for all Android versions, as a drawable: fill white at about 6 to 7% alpha, 1dp stroke white at about 11% alpha, a 1dp inner top highlight, and a soft elevation shadow on floating elements. Real window blur is added only for dialogs and popup menus on Android 12+, with the faux style as fallback. No `RenderEffect` on scrolling content.

**Buttons (call).** Primary: pill shape, vertical two-stop gradient from `#8E1B30` to `#5C1020`, a thin light top edge, pressed state darker, disabled state flat. Secondary ("ghost"): translucent white fill with a 1dp edge, no gradient. The slide-to-confirm track and the SOS button use the same gradient.

**Typography (user's change, approved).** One font family across the whole app, as close to the default Arial as possible: **Arimo** (Arial-compatible metrics, Apache 2.0 licence), Regular and Bold, bundled in `res/font/`. Inter, Inter Light and Space Grotesk are no longer used for text, and no font-weight variable-font tricks are needed (fast to load, no API 28 split for weights). Large screen titles use Arimo Regular at about 34sp with tight letter spacing (Arial has no light weight, so size and spacing create the elegance). Section labels are small uppercase pink labels with letter spacing. Numbers (clock, speed, countdown) use Arimo Bold. If Arimo cannot be downloaded, fall back to the system `sans-serif` family (Roboto), which needs no files.

**Motion (user's change, approved): closer to iOS, smooth and fast.** The `Motion` utilities are retuned:
- Screen push: the new screen slides in from the right (full width) while the old one moves left by about 30% with a slight dim. Back is the mirror. About 320 ms with an iOS-style ease-out curve (`PathInterpolator(0.32, 0.72, 0, 1)`).
- Alarm, Crash and other full-screen modals: slide up from the bottom like an iOS sheet (about 350 ms), and slide down on close.
- Bottom tabs: a quick cross-fade (about 150 ms), no slide.
- Springs: critically damped or nearly (damping ratio about 0.85 to 1.0), no cartoon bounce. Entrances rise about 12dp with fade, 40 ms steps, at most 8 items, so lists appear almost at once.
- Press feedback: scale to 0.97 with a quick release, no bounce.
- Removed: the wiggle on the alarm icon, overshoot interpolators, and the 20dp rise. The pulse on SOS and the alarm clock stays but gentler.
- Everything remains off when the user disables animations.

**Shape tokens (call).** Card 28dp, small card 20dp, input 20dp, button pill, chip pill, dialog 32dp, bubble 22dp.

**Bottom bar.** Floating glass pill, inset from the edges, icons only, active icon in pink with a soft pill highlight. Tab screens (Home, Chats, Map, Profile) show the big light title in content; inner screens keep a compact toolbar with the same light font.

**Background art (call, optional).** A faint thin route line behind Home and Login, as a vector drawable. It gives the glass something to sit over. It is a line, not a gradient. It can be dropped if the user finds it noisy.

**Motion.** Keep the existing `Motion` utilities. Glass cards use the same entrance animation.

## Phasing

1. Design system: colours, shape drawables, text styles, Inter Light, toolbar, floating bottom bar, dialog and popup styling, flat `GradientBackground`.
2. Key screens: Home, Login, Alarm, Crash, Live ride, Ride details, Plan a ride.
3. Remaining screens: Chats, Chat, Map, Profile, Friends, Contacts, Permissions, Settings, History, Route preview, Pre-ride check.
4. Verification: build, tests, lint, a scan that no `<gradient>` remains outside button drawables, user screenshots, fixes.

## Success looks like

- The user sees mockup C's feeling on their phone and says it matches.
- No gradient outside buttons (checkable by search).
- `assembleDebug`, tests and lint all pass.
- All 18 screens open without a crash.

## Left to the builder

Exact alpha values, spacing numbers, icon sizes, per-screen layout details, and the order of the remaining screens in phase 3.

## Open risks

- Glass will look subtler over a flat background than in the HTML mockup. The mockup used real blur over a map line.
- Arimo needs one download; if the network blocks it, the system sans-serif font is used.
- Nothing is verified visually until the user sends screenshots.
