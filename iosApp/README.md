# iosApp

SwiftUI app « Ocimio » (bundle id `com.ocimio.courses`, iOS 17+, Swift 6). The UI is native; the state and logic come
from the shared Kotlin code through the static `Shared` framework (SKIE), see `shared/umbrella/README.md`.

## Build and run

Open `iosApp.xcodeproj`, pick the `iosApp` scheme and a simulator, then run. The app has no server: the catalog ships
with the app, and everything lives in the local SQLite database of the shared code.

Firebase is optional (crash reports, and usage statistics with the user's consent). It only starts in Release builds
that contain `iosApp/GoogleService-Info.plist`, downloaded from the Firebase console and never committed; a Debug build
sends nothing. The Swift implementations are in `iosApp/App/Observability/`, and the **Upload dSYM to Crashlytics** build
phase sends the symbols in Release. See « Firebase » in the root README.

The **Compile Kotlin Framework** build phase runs `./gradlew :shared:umbrella:embedAndSignAppleFrameworkForXcode` from
the repository root, before the Swift sources compile. It writes `Shared.framework` to
`shared/umbrella/build/xcode-frameworks/$(CONFIGURATION)/$(SDK_NAME)`, which is the target's `FRAMEWORK_SEARCH_PATHS`.
The phase needs `ENABLE_USER_SCRIPT_SANDBOXING = NO`. The first build downloads the Kotlin/Native toolchain and takes
several minutes.

Command line (same as the CI):

```sh
xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp -configuration Debug -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 17 Pro' -derivedDataPath build/ios-derived build
```

## Configuration

| Build setting | Debug | Release |
|---|---|---|
| `MARKETING_VERSION` | `1.0.0` | `1.0.0` |

**Debug demo screens**: `-DemoScreen <name>` shows one screen with a fake state, without Koin or a session
(`home`, `meta`, `suggested`, `card`, `options`, `gate`, `gateItems` or `gate-items`, `review`, `done`, `list`,
`listEmpty` or `list-empty`, `onboarding-welcome`, `onboarding-household`, `onboarding-diet`, `onboarding-avoid`, `onboarding-essentials`,
`onboarding-recurring`, `onboarding-rhythm`, `onboarding-recap`, `household`; see
`Debug/DemoScreens.swift`, which also holds the SwiftUI previews and follows the data of the mockups). Handy for
screenshots in English (`-AppleLanguages "(en)"`), at large text sizes
(`xcrun simctl ui booted content_size extra-extra-large`) or with « Réduire les animations »
(`xcrun simctl spawn booted defaults write com.apple.Accessibility ReduceMotionEnabled -bool true`, then relaunch).

Signing is automatic without a team, which is enough for the simulator; set your own
`DEVELOPMENT_TEAM` locally to run on a device.

## Layout

The `iosApp/` source folder is a synchronized folder (Xcode 16+ project format): files added there join the target
without editing `project.pbxproj`. `Info.plist` is excluded from the target membership because it is the
`INFOPLIST_FILE`, merged with the generated keys.

- `App/`: `@main` entry point (`doInitKoin` in `init`, with the device language; checks the embedded fonts in Debug),
  `AppConfiguration`, `RootView` (an `AppGateModel` shows the first-run onboarding before the app, then the
  `NavigationStack` with the questionnaire, the list and « Mon foyer »; the catalog and list models live as long as
  the app), and `SwipeBackGesture` (the screens hide the navigation bar, so the edge swipe back is re-enabled; inside a
  step of « Mon foyer » it goes back one step instead, `SwipeBack.isBlocked`).
- `DesignSystem/`: the common charter, shared with Android:
  `Palette` (colors, light only), `Typography` (type scale with `Font.custom(_:size:relativeTo:)`, so it follows
  Dynamic Type), `Metrics` (spacing, radii, shadows), `Icons` (the SF Symbols of the charter and three mockup
  strokes), `Buttons` (primary, secondary, text, icon), `Components` (top bar with « n / 12 », choice tiles,
  chips, checkboxes, the three steppers, hint, field, list blocks, snackbar), `Motion` (the motion tokens of the
  mockup `Motion`: durations, curves, soft spring, and the step, cascade, rolling number, press and pop effects;
  each reads `accessibilityReduceMotion` and becomes a fade), `Illustration` (the Fluent Emoji 3D images of the asset
  catalog `Illustrations/<key>` with their entrance, the disc, the check badge and the drawn check; the fixed keys
  of the screens, `ScreenIllustration`, are generated, since the framework does not
  export the shared `Illustrations`) and `Decor`
  (halos, leaf pattern, the fall of leaves).
- `Features/Home/`: « Accueil » (« Faire le point », « Ma liste » with its counts, « Mon foyer » with the household
  summary, catalog line at the bottom).
- `Features/Onboarding/`: `AppGateModel`, `OnboardingModel` (first launch or « Mon foyer », one per screen), the
  stateless `OnboardingContent` with one view per step (mockups `Onboarding-*` and `Household-Edit`), and
  `HouseholdTexts` (choices and summaries such as « 2 adultes · 1 bébé · 1 chat »).
- `Features/Catalog/`: `CatalogStatusModel` (catalog of the device) and `CatalogStatusFooter`.
- `Features/Questionnaire/`: `QuestionSessionModel` (one per screen) and the stateless `QuestionContent`, which
  renders each `QuestionUiState` (meta questions, T1 list, product cards, gates, gate products, review, done, error).
  `BigChoiceQuestionView` (large choices and boxed stepper) is shared by the meta questions and the onboarding rhythm.
  `SwipeableCard`: right = « Oui », left = « Non », duplicated by buttons and VoiceOver actions.
- `Features/List/`: `ShoppingListModel` and the « Ma liste » screen (sections as blocks, check, swipe to delete with
  a snackbar, add by search or free text, share, « Courses terminées »).
- `Debug/`: fake states for previews and demo screens (Debug only).
- `Resources/`: asset catalog (Basilic accent), `Localizable.xcstrings` (French source, English translation, plural
  variations) and `Fonts/` (Figtree and Bricolage Grotesque, static TTFs registered with `UIAppFonts` in Info.plist,
  with their OFL licenses).

The app stays in light mode (`.preferredColorScheme(.light)` at the root) until the charter has a dark palette.

Each model wraps one shared ViewModel: it is resolved from Koin on the first `observe()` (from `.task`), owned by a
`ViewModelOwner` and cleared in `isolated deinit`. States are switched with SKIE's `onEnum(of:)`.

### Strings

Text in views uses French literals as keys. After adding strings, build, then update the catalog from the
extracted `.stringsdata` files (Xcode does this itself when building in the IDE):

```sh
xcrun xcstringstool sync iosApp/iosApp/Resources/Localizable.xcstrings \
  $(find build/ios-derived -name '*.stringsdata' | sed 's/^/--stringsdata /')
```

and add the English translation of every new key. French typography uses no-break spaces (`\u{00A0}`) before
`?`, `!`, `:` and inside « ».
