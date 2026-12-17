# JustGiveMeTheRecipe (Android)

**Version:** 1.3.0 (Android Branch) — `targetSdk` 37 (Android 17), `compileSdk` 37.2, `minSdk` 26

A native Android app built with **Kotlin & Jetpack Compose** that turns any recipe webpage or pasted recipe text into a clean, printable recipe card or mobile-friendly cook view.

## Features

- **Share from Chrome & Extract from URL**: Share any recipe webpage directly from Chrome on Android (`Share → JustGiveMeTheRecipe`) or paste a URL in-app to extract structured `JSON-LD` recipe data (title, prep/cook/total times, yield, ingredients, steps with section subheadings, and nutrition) with automatic raw-text fallback.
- **Multiple Card Formats**:
  - **Phone Cook View** (single-column, mobile-first layout)
  - **US Letter** (`8.5" x 11"`, auto-scaled 1-page print layout)
  - **4x6 Index Card** (`6" x 4"`, auto-fit and multi-card auto-split)
  - **3x5 Index Card** (`5" x 3"`, auto-fit and multi-card auto-split)
  - **5x7 Index Card** (`7" x 5"`, auto-fit and multi-card auto-split)
- **7 Color Themes & 7 Bundled Offline Fonts**: Includes `Classic Cream`, `Editorial Clean`, `Soft Oat (Low-Glare)`, `Botanical Sage`, `Heirloom Terracotta`, `Midnight Kitchen`, and `Ink-Saver Mono`, paired with bundled `.ttf` fonts including dyslexia-friendly options (**Atkinson Hyperlegible**, **Lexend**, **Andika**, and **Open Sans**) alongside serif, sans, and slab styles plus a **Dyslexia Spacing Boost** toggle.
- **Theme & Font Gallery**: Compare all 7 fonts or all 7 color themes side-by-side and tap any card to apply it immediately.
- **Saved Recipes**: Save your favorite parsed recipes to local storage, rename them, and organize them neatly into custom folders with warning dialogs for duplicate recipes.
- **Saved Default Style**: Tap **Set Default** to persist your preferred theme, font, format, and dyslexia spacing boost via Android DataStore.
- **Interactive Editor & Auto-Split**: Paste raw or copied PDF text and auto-split into ingredients and instructions, load the sample Flour Tortillas recipe, or edit any field with live preview.
- **Native Print & Save PDF**: Uses Android's `PrintManager` and `PrintedPdfDocument` to print or export paginated US Letter, 4x6, or 3x5 recipe PDFs (automatically converting Midnight Kitchen to ink-saving light colors for print)..

## Project Structure

- `app/src/main/java/com/justgivemetherecipe/app/MainActivity.kt` — Edge-to-edge host activity, Android `ACTION_SEND` Share Sheet handler, and native print launcher
- `app/src/main/java/com/justgivemetherecipe/app/data/` — `RecipeParser` (JSON-LD & raw text auto-split), `RecipeWebFetcher` (Jsoup URL extraction + WebView Anti-Bot fallback), `CardPaginator` (auto-fit & multi-card splitting), `RecipePreferencesRepository` (DataStore), `RecipeStorageRepository` (Local Saved Recipes JSON), and `RecipePrintAdapter` (native PDF printing)
- `app/src/main/java/com/justgivemetherecipe/app/ui/` — Material 3 theme, bundled font families, `RecipeStudioViewModel`, `RecipeCardView`, `StyleControlsSheet`, and adaptive screens (`PreviewTab`, `EditorTab`, `GalleryTab`, `SavedTab`, `StudioScreen`)
- `app/src/main/res/font/` — Bundled offline `.ttf` font files
