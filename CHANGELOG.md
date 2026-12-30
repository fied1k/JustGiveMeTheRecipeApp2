# Changelog

All notable changes to **JustGiveMeTheRecipe** (formerly Recipe Card Studio) will be documented in this file.

## [1.3.5-android] - 2026-12-30

### Fixed
- Text was cut off at the bottom of index cards and never continued on the next card. A step, ingredient or note that fits on no single card is now split, and the rest starts the next card with "(cont.)". Page breaks use the real width of the chosen font instead of an estimate.
- Section headings on index cards took more height than planned, and more again with a large system font size.
- Printed cards lost more text than the preview, because printed lines were taller than on screen. Print and preview now use the same line height.
- Phone view printed as a single page, so long recipes ran off the bottom. It now prints in the 8½×11 layout.

### Changed
- A title or times line longer than three lines is shortened on index cards, and its full text goes in the notes.
- Bumped `versionName` to `1.3.5` and `versionCode` to 13.

### Added
- Tests that check that no recipe text is lost on any card size, font or theme.

## [1.3.2-android] - 2026-12-25

### Added
- One workspace with a sidebar for format, Recipe Box, settings, measures and editing. On phones it opens as a drawer.
- Five themes: Blue Enamel, Red Gingham, Lemon Butter, Beet Pink and Chalkboard.
- An on-screen background and sidebar color for each theme, and satin-style buttons.
- Unit conversion for recipes (as written, grams or US volume) and a cooking unit converter.
- Plain-text recipe sharing.
- The last open recipe is restored at launch.
- An update prompt that checks this repository's GitHub releases and tags. Google Play installs skip it.
- 24 unit tests.

### Changed
- Index cards keep a fixed text size and continue on more cards. Before, text could shrink to fit.
- Midnight Kitchen and Chalkboard print in black and white.
- Recipe Box titles are matched without regard to case or extra spaces, and saving a duplicate asks what to do.
- Soft Oat is the default theme.
- Bumped `versionName` to `1.3.2` and `versionCode` to 10. This matches the extension's version; there was no 1.3.1 Android release.

### Removed
- The four-tab layout and the theme and font comparison gallery.
- The dyslexia spacing boost. The dyslexia-friendly fonts remain.
- Moving saved recipes between folders. Existing folder names are kept in storage.
- The Ink-Saver Mono theme. Anyone using it moves to Editorial Clean.

### Fixed
- Cards were cut off above the navigation bar, and wide screens had doubled margins.

## [1.3.0-android] - 2026-12-16

### Added
- **5x7 Index Card** format (`7" x 5"`, landscape) with auto-fit and multi-card auto-split, available in the format cycler and the Style Controls sheet.
- Native print / PDF support for 5x7 using a custom `5000 x 7000` mil media size (Android has no built-in 5x7 constant).

### Changed
- Bumped `versionName` to `1.3.0` and `versionCode` to 8; web preview `package.json` aligned to `1.3.0`.
- Rebuilt the downloadable `public/app-debug.apk`.

## [1.2.4-android] - 2026-12-16

### Fixed
- 4x6 and 3x5 index cards in the preview had different heights because height followed content. Fixed index cards now keep their true paper aspect ratio (6:4 and 5:3), so every card in an auto-split set renders the same size.

### Verified
- On an Android 17 emulator, card spacing is constant across all cards: 4x6 (4 cards) and 3x5 (6 cards).

### Changed
- Bumped `versionName` to `1.2.4` and `versionCode` to 7; web preview `package.json` aligned to `1.2.4`.
- Rebuilt the downloadable `public/app-debug.apk`.

## [1.2.3-android] - 2026-12-16

### Fixed
- Top app bar showed a stale hardcoded "v1.2"; it now reads `versionName` from the installed package so it always matches the build.

### Verified
- Smoke-tested on an Android 17 (API 37) emulator with `targetSdk` 37: launch, edge-to-edge insets, tab navigation, URL recipe extraction, and the system print dialog all work with no crashes.

### Changed
- Bumped `versionName` to `1.2.3` and `versionCode` to 6; web preview `package.json` aligned to `1.2.3`.
- Rebuilt the downloadable `public/app-debug.apk`.

## [1.2.2-android] - 2026-12-16

### Changed
- Raised `targetSdk` to `37` (Android 17) from `36`.
- Raised `compileSdkMinor` to `2` (Android SDK 37.2) from `1`.
- Bumped `versionName` to `1.2.2` and `versionCode` to 5; web preview `package.json` aligned to `1.2.2`.
- Rebuilt the downloadable `public/app-debug.apk` targeting API 37.

## [1.2.1-android] - 2026-12-16

### Changed
- Updated Kotlin Compose plugin to `2.5.0` (was `2.4.21`).
- Updated `androidx.core:core-ktx` to `1.20.0` (was `1.19.1`).
- Updated Compose BOM to `2026.12.00` (was `2026.11.01`).
- Gradle wrapper (`9.9.4`) and Android Gradle Plugin (`9.5.3`) verified at latest stable.
- Web preview `package.json` version aligned to `1.2.1`; installed missing `@vercel/speed-insights` `2.1.1`.
- Rebuilt the downloadable `public/app-debug.apk` with the updated toolchain (`versionName` `1.2.1`, `versionCode` 4).

### Tooling
- Verified on Node.js `26.15.0` and npm `12.2.3`.
- Added `node_modules/`, `releases/`, and `*.zip` to `.gitignore`.

## [1.2-android] - 2026-11-29

### Added
- Local JSON storage for saving, renaming, and deleting recipes.
- "Saved" tab with custom folder organization and duplicate recipe warnings.
- Six-Pointed Yellow Star icon (`SixPointedStar`) in the top app bar and bottom navigation for tracking and saving the current recipe.
- Headless `WebView` anti-bot fallback logic in `RecipeWebFetcher.kt` to successfully extract JSON-LD from websites protected by Cloudflare WAF (HTTP 403 Forbidden).
- Quick Format cycler button in the top app bar (US Letter, 4x6, 3x5, Phone View).

### Changed
- Removed cluttered "Sticky format & style bar" from the Phone App `PreviewTab` to maximize screen real estate for the recipe card view.
- Overhauled the `GalleryTab` ("Themes & Fonts") UI to show a clean set of filter chips for choosing fonts and colors with a single interactive live recipe card preview instead of a massive scrolling grid.

## [1.1-android] - 2026-11-29

### Added
- Native Android app port built with Kotlin, Jetpack Compose, and Material 3 for phones and tablets.
- Android Share Sheet (`ACTION_SEND` `text/plain`) and in-app Recipe URL JSON-LD extractor (`RecipeWebFetcher` + `RecipeParser`).
- Native `PrintManager` / `PrintedPdfDocument` printing & PDF export for US Letter, 4x6, 3x5, and Phone Cook View formats with Midnight Kitchen ink-saver print styling.
- All 7 color themes, 7 bundled offline `.ttf` fonts (including Atkinson Hyperlegible, Lexend, Andika, and Open Sans), Dyslexia Spacing Boost toggle, DataStore **Set Default** persistence, and interactive **Themes & Fonts Gallery**.

## [1.1] - 2026-11-29

### Added
- Added 7 color themes (`Classic Cream`, `Editorial Clean`, `Soft Oat`, `Botanical Sage`, `Heirloom Terracotta`, `Midnight Kitchen`, `Ink-Saver Mono`) in `workspace.html`.
- Added 7 font families including bundled offline dyslexia-friendly fonts (`OpenDyslexic`, `Atkinson Hyperlegible`, `Lexend`, and `Verdana`) in `fonts/` and `workspace.html`.
- Added **Set Default** persistence (`chrome.storage.local` + `localStorage` fallback) in `workspace.js` so users can save their preferred default color theme and font.
- Added `mock-themes.html` standalone theme and font comparison gallery.

### Changed
- Bumped extension version in `manifest.json` from `1.0` to `1.1`.

## [1.0] - 2026-11-29

### Changed
- Reordered installation options in `README.md` so Load Unpacked Extension is Option 1 (Recommended) and `.crx` install is Option 2.
- Bumped extension version in `manifest.json` from `0.9` to `1.0`.

## [0.9] - 2026-11-29

### Changed
- Updated `README.md` to note compatibility with Chrome Browser on Windows and Mac and marked Option 1 (`.crx` install) as Recommended.
- Bumped extension version in `manifest.json` from `0.8` to `0.9`.

## [0.8] - 2026-11-29

### Changed
- Renamed project and extension from `Recipe Card Studio` to `JustGiveMeTheRecipe` in `manifest.json`, `workspace.html`, `README.md`, and `CHANGELOG.md`.
- Bumped extension version in `manifest.json` from `0.7` to `0.8`.

## [0.7] - 2026-11-29

### Changed
- Removed `*.crx` from `.gitignore` (keeping `*.pem` excluded).
- Updated `README.md` to remove the One-Click Web Extraction section and add `.crx` installation instructions.
- Bumped extension version in `manifest.json` from `0.6` to `0.7`.

## [0.6] - 2026-11-29

### Removed
- Removed `scripts/launch-dev.ps1` and `scripts/launch-dev.bat` (branded Chrome 137+ no longer supports `--load-extension`).

### Changed
- Updated `README.md` to reflect manual unpacked installation.
- Bumped extension version in `manifest.json` from `0.5` to `0.6`.

## [0.5] - 2026-11-29

### Added
- Added `scripts/launch-dev.ps1` and `scripts/launch-dev.bat` for one-click Chrome dev testing with `--load-extension`.
- Added `.gitignore` to exclude `*.pem` signing keys and `*.crx` packages.

### Changed
- Updated `README.md` with one-click dev launcher instructions and project structure.
- Bumped extension version in `manifest.json` from `0.4` to `0.5`.

## [0.4] - 2026-11-29

### Added
- Added `README.md` with project overview, features, structure, and installation instructions.
- Added `CHANGELOG.md` to track releases and changes.

### Changed
- Bumped extension version in `manifest.json` from `0.3` to `0.4`.

## [0.3] - 2026-11-29

### Added
- Initial release of Recipe Card Studio (Chrome Manifest V3 extension).
- JSON-LD `Recipe` schema extraction in `background.js` with text fallback.
- Interactive studio workspace (`workspace.html`, `workspace.js`) supporting US Letter, 4x6, 3x5, and Phone Cook View formats with Classic and Editorial themes.
