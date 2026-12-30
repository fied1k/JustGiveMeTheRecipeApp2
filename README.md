# JustGiveMeTheRecipe (Android)

**Version:** 1.3.5 (Android Branch) — `targetSdk` 37 (Android 17), `compileSdk` 37.2, `minSdk` 26

A native Android app built with **Kotlin & Jetpack Compose** that turns any recipe webpage or pasted recipe text into a clean, printable recipe card or mobile-friendly cook view.

## Features

- **Share from Chrome & Extract from URL**: Share any recipe webpage directly from Chrome on Android (`Share → JustGiveMeTheRecipe`) or paste a URL in-app to extract structured `JSON-LD` recipe data (title, prep/cook/total times, yield, ingredients, steps with section subheadings, and nutrition) with automatic raw-text fallback.
- **Multiple Card Formats**:
  - **Phone Cook View** (single-column, mobile-first layout)
  - **US Letter** (`8.5" x 11"`, auto-scaled 1-page print layout)
  - **4x6 Index Card** (`6" x 4"`, fixed text size; long recipes continue on more cards)
  - **3x5 Index Card** (`5" x 3"`, fixed text size; long recipes continue on more cards)
  - **5x7 Index Card** (`7" x 5"`, fixed text size; long recipes continue on more cards)
- **Single Workspace**: Format, Recipe Box, settings, measures and editing are in one sidebar, with the recipe card beside it. On phones the sidebar opens as a drawer.
- **11 Color Themes**: Each theme has its own card colors, sidebar color and on-screen background. Backgrounds do not print.
- **7 Bundled Offline Fonts**: Serif, sans and slab styles, plus four dyslexia-friendly options: **Atkinson Hyperlegible**, **Lexend**, **Andika** and **Open Sans**.
- **Unit Conversion**: Show measurements as written, in grams or in US volume. A separate converter handles single amounts.
- **Recipe Box**: Save, rename and remove recipes in local storage. Saving a title that already exists asks whether to replace it or save a copy.
- **Share as Text**: Send the recipe as plain text to any app.
- **Picks Up Where You Left Off**: The last open recipe comes back at launch.
- **Saved Defaults**: Tap **Make these my defaults** in Settings to keep your theme, font, format and measures.
- **Interactive Editor & Auto-Split**: Paste raw or copied PDF text and auto-split into ingredients and instructions, load the sample Flour Tortillas recipe, or edit any field with live preview.
- **Native Print & Save PDF**: Print or export US Letter, 5x7, 4x6 or 3x5 PDFs with Android's print service. Phone view prints as US Letter. The two dark themes print in black and white to save ink.
- **Update Prompt**: At launch, the app checks this repository on GitHub for a newer version. Google Play installs skip the check.

## Project Structure

- `app/src/main/java/com/justgivemetherecipe/app/MainActivity.kt` — Edge-to-edge host activity, Android `ACTION_SEND` Share Sheet handler, and native print launcher
- `app/src/main/java/com/justgivemetherecipe/app/data/` — `RecipeParser` (JSON-LD & raw text auto-split), `RecipeWebFetcher` (Jsoup URL extraction + WebView Anti-Bot fallback), `UnitConverter` (weight and volume), `CardPaginator` (card splitting), `CardTextMeasurer` (text widths for card splitting), `RecipePreferencesRepository` (DataStore), `RecipeStorageRepository` (Recipe Box and last recipe), `RecipeShareFormatter` (plain-text sharing) and `RecipePrintAdapter` (native PDF printing)
- `app/src/main/java/com/justgivemetherecipe/app/ui/` — `StudioScreen` (adaptive layout), `WorkspaceSidebar`, `RecipeCardView`, `Satin` (buttons and backgrounds), `ThemeSkin` (sidebar color and background per theme), `UpdatePrompt`, `RecipeStudioViewModel` and bundled font families
- `app/src/test/` — Unit tests; run `gradlew testDebugUnitTest`
- `app/src/main/res/font/` — Bundled offline `.ttf` font files
