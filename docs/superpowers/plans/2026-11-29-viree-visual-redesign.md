# Viree Visual Redesign Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Restyle the Viree Android app into the approved "Editorial glass" look (flat backgrounds, glass surfaces, pill buttons with the only gradients, Arial-like font, iOS-like motion) without changing behaviour.

**Architecture:** Change the shared design system first (colours, dimens, font, shape drawables, toolbar, floating bottom bar, `Motion`), so every screen follows. Then rework the layouts of the seven key screens, then tidy the remaining screens. A JVM rules test guards the "no gradient outside buttons" and "one font family" rules.

**Tech Stack:** Java 17, XML views, AppCompat, androidx.dynamicanimation, Robolectric 4.18.1 (`@GraphicsMode(NATIVE)`, `@Config(sdk=34)`), Gradle 9.9.3 / AGP 9.5.3, minSdk 26.

**Spec:** `docs/superpowers/specs/2026-11-29-viree-visual-redesign-design.md`

## Global Constraints

- Java + XML views only. No Kotlin, no Compose, no new library. Fake data only. Texts stay French (every new string goes in `res/values/strings.xml`).
- **Every Java and XML file keeps the TP1 header comment** (`Projet : Viree`, `Fichier`, `Description`, `Responsable(s) : - Nom Prénom`). A new file gets one in the same format as its siblings; an edited file updates its Description if the role changed.
- Package stays `com.ridecrew.app`; class and theme names (`RideCrewApp`, `Theme.RideCrew`) are not renamed.
- minSdk 26, targetSdk 37, compileSdk 37.2. API-gated calls are guarded by `Build.VERSION.SDK_INT`; lint must stay at 0 errors.
- Colours: page background flat `#0A0708`; Alarm flat `#12060A`; Crash flat `#1A060B`; crimson `#641220`; accent pink `#D4939E`; text `#F4F4F5` / `#A8A8B0`.
- Gradients exist **only** on buttons: vertical `#8E1B30` to `#5C1020` (pressed darker, disabled flat). No gradient in backgrounds, cards, nav bar, headers or dialogs.
- Shape tokens: card 28dp, small card 20dp, input 20dp, button/chip pill, dialog 32dp, bubble 22dp.
- Glass (faux): fill white ~6 to 7% alpha, 1dp stroke white ~11% alpha, 1dp inner top highlight, soft shadow on floating elements. No `RenderEffect` on scrolling content. Real window blur only on dialogs/popups on API 31+, faux fallback below.
- Font: **Arimo** Regular and Bold in `res/font/` (`arimo_regular.ttf`, `arimo_bold.ttf`), one family app-wide; fallback is system `sans-serif`. `material_symbols_outlined.ttf` stays (icon glyphs only).
- Motion: iOS push = new screen slides in from right while old moves left ~30% with slight dim, ~320 ms, `PathInterpolator(0.32, 0.72, 0, 1)`; modals slide up from bottom ~350 ms; tab switch cross-fade ~150 ms; springs damping ratio 0.85 to 1.0, no overshoot interpolators; entrance rise 12dp, 40 ms step, at most 8 items; press scale 0.97; no wiggle. All motion off when `Motion.enabled()` is false.
- Existing checks must keep passing: `JAVA_HOME=C:\Users\souly\devtools\jdk ./gradlew.bat assembleDebug testDebugUnitTest lintDebug`.
- Commit with the scratchpad helper `gc.sh` (it handles git's `safe.directory`); every commit message ends with `Co-Authored-By: Claude Sonnet 5.5 <noreply@anthropic.com>`.

## Review Focus

1. Font scale 200% / small phones (320dp wide): 34sp titles wrap instead of clipping; the icon-only nav still fits (tested by inflating at `fontScale=2.0`).
2. TalkBack: icon-only nav items must keep their `contentDescription` (Rides, Chats, Map, Profile).
3. Animations disabled in system settings: screens appear instantly and fully visible, never stuck at alpha 0.
4. Keyboard open on a screen with the floating nav (Chat, Plan): input stays visible and the nav does not overlap it.
5. Edge-to-edge with the floating bar: the last list item can scroll above the bar (bottom padding), on API 26 (no blur calls crash) and on API 34.

---

### Task 1: Rules test and font swap to Arimo

**Files:**
- Create: `app/src/test/java/com/ridecrew/app/DesignRulesTest.java`
- Create: `app/src/main/res/font/arimo_regular.ttf`, `app/src/main/res/font/arimo_bold.ttf` (download Arimo, Apache 2.0, from the google/fonts repository)
- Delete: `res/font/inter_*.ttf`, `res/font/space_grotesk_*.ttf`, `res/values-v28/styles.xml`
- Modify: `res/values/styles.xml` (all `android:fontFamily` values), `view/SlideToConfirmView.java`, `view/RideMapView.java` (both use `R.font.inter_semibold`)

**Interfaces:**
- Produces: `@font/arimo_regular`, `@font/arimo_bold`; `DesignRulesTest` (reused in Tasks 2 and 3, extended there).

- [ ] **Step 1: Write failing tests** in `DesignRulesTest` (plain JUnit, reads files under `new File("src/main")` since Gradle runs unit tests from `app/`):
  - `onlyArimoFontsAreReferenced`: no file under `src/main/res` or `src/main/java` contains `inter_regular`, `inter_medium`, `inter_semibold`, `space_grotesk`.
  - `arimoFontFilesExist`: both `.ttf` files exist and are larger than 100 KB.
- [ ] **Step 2: Run** `./gradlew.bat testDebugUnitTest --tests "*DesignRulesTest"`. Expected: FAIL on both.
- [ ] **Step 3: Download Arimo** Regular and Bold into `res/font/` (try `https://github.com/google/fonts/raw/main/apache/arimo/` static files; if only a variable font exists, instantiate Regular/Bold from it or use the static release from Google Fonts). If no download works, use the system fallback: set `android:fontFamily` to `sans-serif` (regular) and `sans-serif` with `android:textStyle="bold"` (bold) in `styles.xml`, make the two Java `getFont` calls use `Typeface.create("sans-serif", Typeface.BOLD)`, drop the `arimoFontFilesExist` test, and say so in the commit message.
- [ ] **Step 4: Replace** every `@font/inter_*` and `@font/space_grotesk_*` in `styles.xml` with `arimo_regular` (body, medium, caption) or `arimo_bold` (semi-bold, headings, numbers); delete `values-v28/styles.xml`; change the two Java `ResourcesCompat.getFont` calls to `R.font.arimo_bold`; delete the old font files.
- [ ] **Step 5: Run** `./gradlew.bat assembleDebug testDebugUnitTest`. Expected: BUILD SUCCESSFUL, all tests pass (the 24 smoke tests prove screens still inflate with the new fonts).
- [ ] **Step 6: Commit** `feat: Arimo (Arial-like) as the only app font`.

### Task 2: Flat colours, shape tokens, flat `GradientBackground`

**Files:**
- Modify: `res/values/colors.xml`, `res/values/dimens.xml`, `view/GradientBackground.java`
- Modify: `app/src/test/java/com/ridecrew/app/DesignRulesTest.java`

**Interfaces:**
- Consumes: `DesignRulesTest` from Task 1.
- Produces: colours `bg_page` `#0A0708`, `bg_alarm` `#12060A`, `bg_crash` `#1A060B`, `glass_fill` (white 7%), `glass_edge` (white 11%), `glass_highlight` (white 20%), `btn_top` `#8E1B30`, `btn_bottom` `#5C1020`, `btn_top_pressed` `#6E1526`, `btn_bottom_pressed` `#451019`; dimens `radius_card` 28dp, `radius_card_small` 20dp, `radius_input` 20dp, `radius_button` 100dp, `radius_dialog` 32dp, `radius_bubble` 22dp, `nav_height` 64dp, `nav_margin` 14dp. `GradientBackground.create(Context, int kind): Drawable` keeps its signature and kind constants but returns a flat `ColorDrawable` (DEFAULT → `bg_page`, ALARM → `bg_alarm`, CRASH → `bg_crash`).

- [ ] **Step 1: Write failing tests**: `backgroundsAreFlat` (instantiates `GradientBackground.create` for each kind under Robolectric and asserts `instanceof ColorDrawable` with the expected colour) and `noGradientOutsideButtons` (every `src/main/res/**/*.xml` containing `<gradient` must have a file name matching `bg_button_*`, `bg_toggle*` or `bg_slide*`; and `src/main/java/**/*.java` must not contain `LinearGradient` or `RadialGradient` except in `SlideToConfirmView.java`).
- [ ] **Step 2: Run** them. Expected: FAIL (`GradientBackground` still builds a `PaintDrawable` shader).
- [ ] **Step 3: Implement** the colour and dimen tokens above (keep old names that other files still use until Tasks 3 to 7 remove them), and rewrite `GradientBackground.create` to return the flat drawable; delete its shader code and update its header Description.
- [ ] **Step 4: Run** `testDebugUnitTest`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: flat backgrounds and shape tokens`.

### Task 3: Glass and button drawables

**Files:**
- Modify: `res/drawable/bg_card.xml`, `bg_card_raised.xml`, `bg_card_selected.xml`, `bg_tile.xml`, `bg_chip.xml`, `bg_input.xml`, `bg_dialog.xml`, `bg_notice.xml`, `bg_alert_red.xml`, `bg_bubble_own.xml`, `bg_bubble_other.xml`, `bg_button_primary.xml`, `bg_button_outline.xml`, `bg_button_dashed.xml`, `bg_toggle.xml`, `bg_nav_pill.xml`, `bg_bottom_bar.xml`, `bg_logo_tile.xml`, `bg_circle_accent.xml`
- Create: `res/drawable/bg_glass.xml` (layer-list: translucent fill, 1dp edge, 1dp top highlight inset) used by the card family
- Modify: `res/values/styles.xml` (button styles use `radius_button`, `Widget.RC.Card`), `view/SlideToConfirmView.java` (track painted with the button gradient via a vertical `LinearGradient`; thumb unchanged)

**Interfaces:**
- Consumes: colour and dimen tokens from Task 2.
- Produces: `@drawable/bg_glass` (card family aliases to it), `bg_button_primary` as a state selector (pressed / disabled flat `selected_bg` / normal gradient), pill `bg_chip`, `bg_button_outline` as the ghost button (translucent white fill, 1dp edge, no gradient).

- [ ] **Step 1: Extend `DesignRulesTest`**: `cardFamilyUsesGlassTokens` (each of the card drawables references `glass_fill` or `glass_edge`), `primaryButtonHasPressedAndDisabledStates` (`bg_button_primary.xml` contains `state_pressed` and `state_enabled`).
- [ ] **Step 2: Run**. Expected: FAIL.
- [ ] **Step 3: Rewrite** the drawables per the Global Constraints. Cards and dialogs have no `<gradient>`; only `bg_button_primary`, `bg_toggle` (selected state) and the slide track use the button gradient. Dialog uses `radius_dialog`, bubbles `radius_bubble`.
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest`. Expected: PASS, no aapt errors.
- [ ] **Step 5: Commit** `feat: glass surfaces and gradient pill buttons`.

### Task 4: Toolbar, text styles and floating glass bottom bar

**Files:**
- Modify: `res/values/styles.xml` (`ToolbarTitle`, add `Text.Display34`, `Text.Eyebrow`), `res/layout/view_toolbar.xml`, `res/layout/view_bottom_nav.xml`, `util/BottomNav.java`, `activity/BaseActivity.java`, `res/values/strings.xml`
- Test: `app/src/test/java/com/ridecrew/app/ScreensSmokeTest.java` (add cases)

**Interfaces:**
- Produces: styles `Text.Display34` (Arimo Regular 34sp, letterSpacing -0.03, text primary), `Text.Eyebrow` (11sp, bold, uppercase, letterSpacing 0.12, accent). `view_bottom_nav` keeps its ids (`navRides`, `navChats`, `navMap`, `navProfile`, `*Icon`, `*Label`) so no Java id changes; labels become `gone`. `BottomNav.setup(Activity, int)` keeps its signature. The bar is a floating glass pill: 14dp side margins, `nav_height`, `bg_glass` with radius 32dp, icons 24dp, active icon accent with `bg_nav_pill` highlight. `BaseActivity.applyInsets` reserves bottom padding = nav height + nav margin + system bar inset so content scrolls above the bar.

- [ ] **Step 1: Write failing smoke tests**: `bottomNavKeepsContentDescriptions` (open `HomeActivity`; each of the four nav items has a non-empty `contentDescription` and its label `TextView` is `GONE`); `homeScrollsAboveFloatingNav` (root bottom padding ≥ `nav_height + nav_margin`); `bottomNavFitsAtLargeFontScale` (set configuration `fontScale = 2.0f`, recreate Home, assert no exception and nav width equals screen width minus margins).
- [ ] **Step 2: Run**. Expected: FAIL.
- [ ] **Step 3: Implement** layout and `BaseActivity` changes; `BottomNav.setup` still sets colour filter and the pop on the active icon, now also hides the label.
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS, lint 0 errors.
- [ ] **Step 5: Commit** `feat: light titles and floating glass tab bar`.

### Task 5: iOS-style motion

**Files:**
- Modify: `util/Motion.java`, `res/anim/screen_enter.xml`, `screen_exit.xml`, `screen_pop_enter.xml`, `screen_pop_exit.xml`, `modal_enter.xml`, `modal_exit.xml`, `fade_in.xml`, `fade_out.xml`, `list_item_enter.xml`, `layout_list_stagger.xml`, `res/values/styles.xml` (`Animation.RideCrew*`), `activity/AlarmActivity.java` (remove `Motion.wiggle` call), `util/BottomNav.java` (fade durations)
- Test: `app/src/test/java/com/ridecrew/app/util/MotionTest.java`

**Interfaces:**
- Produces public constants in `Motion`: `PRESS_SCALE = 0.97f`, `SPRING_DAMPING = 0.9f`, `ENTER_RISE_DP = 12`, `ENTER_STEP_MS = 40`, `MAX_STAGGER = 8`. `Motion.wiggle` is deleted. Existing method names (`enter`, `staggerChildren`, `enterScreen`, `pressable`, `pressAll`, `pop`, `popIn`, `pulse`, `countTo`, `layoutChange`, `spring`, `enabled`) keep their signatures. Push animations: `screen_enter` translates X 100% → 0, `screen_exit` 0 → -30% plus alpha to 0.85, mirrored for pop; modals `modal_enter` translates Y 100% → 0 (350 ms), `modal_exit` 0 → 100%; all use `@interpolator` or `PathInterpolator(0.32, 0.72, 0, 1)` defined as `res/interpolator/ios_ease.xml`.

- [ ] **Step 1: Write failing tests** in `MotionTest`: `pressScaleIsSubtle` (touch DOWN on a `Button` after `Motion.pressable`, advance the Robolectric looper, `getScaleX()` approaches `0.97f` and never goes below 0.96f); `staggerNeverAnimatesMoreThanEightChildren` (a vertical `LinearLayout` with 12 visible children, call `staggerChildren`, assert exactly 8 have alpha reset to 0 at call time); `nothingAnimatesWhenAnimatorsDisabled` (shadow `ValueAnimator.areAnimatorsEnabled() == false`; after `enter(view, 0)` and `pop(view)` alpha is 1 and scale is 1); `noOvershootInterpolatorsInAnimXml` (no `res/anim/*.xml` contains `overshoot`).
- [ ] **Step 2: Run**. Expected: FAIL.
- [ ] **Step 3: Implement**: retune constants as in Global Constraints; remove overshoot and wiggle; add `res/interpolator/ios_ease.xml`; rewrite the anim XML files; pulse stays at a lower amplitude (SOS 1.02, alarm clock 1.02).
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: iOS-like motion (push, sheet, springs without bounce)`.

### Task 6: Dialogs, popup menus and real blur on API 31+

**Files:**
- Modify: `res/values/styles.xml` (`Theme.RideCrew.Dialog`, `Theme.RideCrew.Picker`, `Widget.RC.PopupMenu`), `util/Ui.java`
- Test: `app/src/test/java/com/ridecrew/app/util/UiBlurTest.java`

**Interfaces:**
- Produces `Ui.applyWindowBlur(android.app.Dialog dialog)` (no-op below API 31; on API 31+ sets `dialog.getWindow().addFlags(FLAG_BLUR_BEHIND)` and `setBackgroundBlurRadius(40)` guarded by `isCrossWindowBlurEnabled`). Dialog builders in `HomeActivity`, `LiveRideActivity`, `RideDetailsActivity`, `AlarmActivity`, `SettingsActivity` call it after `show()` via a small helper `Ui.show(AlertDialog.Builder): AlertDialog`.

- [ ] **Step 1: Write failing tests**: `blurIsNoOpOnApi26` (`@Config(sdk=26)`: `Ui.applyWindowBlur` on a dialog throws nothing); `blurDoesNotCrashOnApi34` (`@Config(sdk=34)`).
- [ ] **Step 2: Run**. Expected: FAIL (method missing).
- [ ] **Step 3: Implement** helper and style changes (dialog radius 32dp, glass background); switch the dialog call sites to `Ui.show(...)`.
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: glass dialogs with real blur on Android 12+`.

### Task 7: Home and Login (key screens 1 of 3)

**Files:**
- Modify: `res/layout/activity_home.xml`, `res/layout/activity_auth.xml`, `res/layout/item_ride.xml`, `activity/HomeActivity.java`, `activity/AuthActivity.java`, `res/values/strings.xml`
- Create: `res/drawable/bg_route_line.xml` (faint vector route line used as a decorative `ImageView` behind Home and Login)

**Interfaces:**
- Consumes: `Text.Display34`, `Text.Eyebrow`, `bg_glass`, floating nav (Tasks 3 and 4).
- Produces: Home layout per mockup C: greeting `Text.Display34` ("Bonjour."), caption "Votre prochaine sortie démarre …", editorial hero for the next ride (eyebrow date, large title, meta caption, pill "Ouvrir la sortie"), glass invitation cards with pill Accept (gradient) and Decline (ghost), upcoming list, dashed "Planifier" button. Existing ids (`nextCard`, `nextLabel`, `nextTitle`, `nextMeta`, `nextMembers`, `btnOpenRide`, `btnPlan`, `invitationsList`, `upcomingList`, `homeEmpty`) are kept; new ids `homeGreeting`, `homeSubtitle`, `routeArt`.

- [ ] **Step 1: Write failing smoke tests** in `ScreensSmokeTest`: `homeShowsGreetingAndHero` (`homeGreeting` text is not empty and `nextTitle` equals the next ride's title), `authTitleUsesDisplayStyle` (Auth's title view exists and sp size ≥ 30), `authStillSwitchesMode` (clicking `authSwitch` shows `signupFields`).
- [ ] **Step 2: Run**. Expected: FAIL (ids missing).
- [ ] **Step 3: Implement** layouts and the Java binding for `homeGreeting`/`homeSubtitle` (strings `home_greeting`, `home_subtitle` with `%1$s` for the day count via `Fmt`); keep all listeners and the empty state; the route art is `importantForAccessibility="no"`.
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: editorial Home and Login`.

### Task 8: Alarm, Crash, Live ride (key screens 2 of 3)

**Files:**
- Modify: `res/layout/activity_alarm.xml`, `activity_crash.xml`, `activity_live_ride.xml`, `view/CountdownRingView.java` (thinner 6dp stroke), `activity/LiveRideActivity.java`, `activity/CrashActivity.java`, `activity/AlarmActivity.java`, `view/RideMapView.java` (flat map background `bg_page`, thinner routes)

**Interfaces:**
- Consumes: flat Alarm/Crash backgrounds (Task 2), glass drawables, gradient button.
- Produces: Alarm with large `Text.Clock` numbers in Arimo Bold, glass status card, gradient slide track; Crash with a big thin ring and the countdown number centred, SOS and "Envoyer les secours" pill buttons; Live ride with a glass stats row (speed, km left, ETA), glass next-turn banner, glass alert cards, circular glass round buttons for chat/signals/recentre. All existing ids stay.

- [ ] **Step 1: Write failing tests**: `alarmCrashLiveStillOpen` (the three existing smoke cases still pass after layout rewrite, extended to assert `slideConfirm`, `crashSeconds`, `statSpeed` exist), `crashRingStartsAndStops` (`CountdownRingView.start(1000)` then `stop()` leaves `progress` unchanged without exception), `alarmHasNoWiggle` (grep test: `AlarmActivity.java` does not contain `Motion.wiggle`).
- [ ] **Step 2: Run**. Expected: FAIL on `alarmHasNoWiggle`.
- [ ] **Step 3: Implement** the three layouts and small Java adjustments; keep timers, SOS hold logic and sound handling untouched.
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: editorial Alarm, Crash and Live ride`.

### Task 9: Ride details and Plan a ride (key screens 3 of 3)

**Files:**
- Modify: `res/layout/activity_ride_details.xml`, `activity_plan_ride.xml`, `item_member.xml`, `item_mode_tile.xml`, `item_friend_pick.xml`, `item_spinner.xml`, `activity/PlanRideActivity.java` (tile selection uses glass selected state), `activity/RideDetailsActivity.java`

**Interfaces:**
- Consumes: glass and button drawables. All ids stay. The five mode tiles keep `GridLayout` 2 columns, 20dp radius, selected state = glass with accent edge.

- [ ] **Step 1: Write failing tests**: `planModeTilesStillSelectable` (click the third tile; `FakeData`-independent: the clicked tile `isSelected()`, others not), `detailsLeaderControls` (leader ride shows `btnReschedule` and `btnStart`).
- [ ] **Step 2: Run**. Expected: PASS (they pin behaviour that must survive the layout rewrite, so they are regression tests written before the change).
- [ ] **Step 3: Implement** the two layouts (more space between sections, `Text.Eyebrow` section labels, glass cards).
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: editorial Ride details and Plan`.

### Task 10: Remaining screens

**Files:**
- Modify layouts: `activity_chats.xml`, `activity_chat.xml`, `activity_map.xml`, `activity_profile.xml`, `activity_friends.xml`, `activity_contacts.xml`, `activity_permissions.xml`, `activity_settings.xml`, `activity_history.xml`, `activity_route_preview.xml`, `activity_pre_ride_check.xml`, and item layouts `item_contact`, `item_friend`, `item_permission`, `item_route_option`, `item_setting_toggle`, `item_msg_own`, `item_msg_other`, `item_msg_signal`, `item_msg_system`
- Test: `ScreensSmokeTest`

- [ ] **Step 1: Write failing test** `everyScreenOpensWithNewTheme` (already covered by the 24 existing cases; add `noScreenUsesRemovedStyles`: grep that no layout references `Text.Title28`, `Text.Clock84` or other style names deleted during the redesign).
- [ ] **Step 2: Run**. Expected: FAIL only if a removed style is still referenced.
- [ ] **Step 3: Implement**: apply `Text.Display34` titles on tab screens (Chats, Map, Profile), glass cards, pill buttons and spacing; chat bubbles use 22dp radius and the chat input is a glass pill; settings toggles use the new toggle drawable.
- [ ] **Step 4: Run** `assembleDebug testDebugUnitTest lintDebug`. Expected: PASS.
- [ ] **Step 5: Commit** `feat: new look for the remaining screens`.

### Task 11: Final verification and APK

**Files:**
- Modify: `D:\TP android\Viree.apk` (copy of the new build), `docs/superpowers/specs/...` (status line)

- [ ] **Step 1: Run** the full check `./gradlew.bat clean assembleDebug testDebugUnitTest lintDebug`. Expected: BUILD SUCCESSFUL, lint 0 errors.
- [ ] **Step 2: Confirm** `DesignRulesTest` passes (no gradient outside buttons, only Arimo).
- [ ] **Step 3: Copy** `app/build/outputs/apk/debug/app-debug.apk` to `D:\TP android\Viree.apk`.
- [ ] **Step 4: Commit** `chore: Viree redesign build` and ask the user to run the app and send screenshots (Login, Home, Alarm, Crash, Live ride, Plan) for tuning.
