# PASHXXX — Android TV / Fire TV

Native Android TV catalogue prototype built in Kotlin for Fire TV and Android TV.

## Current implementation
- Compact TV home screen: video catalogue is the primary content.
- Single compact toolbar: History (clock icon), Refresh (↻), PIN and language icons; source switching shares the same row.
- Removed the search field, redundant Catalog/Favorites navigation, Continue Watching banner, “All videos” chip, catalogue heading, loaded-video counter and poster-cache button.
- XVideos is the only configured source. The redundant source selector is removed from the home screen.
- Category chips are shown only when category links are discovered on the selected source.
- HTML metadata/catalog extraction using Jsoup.
- Native Media3 playback for direct MP4/HLS URLs exposed in public page markup.
- Official site playback fallback in WebView with Fire TV remote cursor and fullscreen handling.
- Landscape TV layout and D-pad focus scaling.
- Poster URL detection prioritizes lazy-loaded attributes and responsive srcset.
- Catalogue pagination follows public next-page links when present; cards accumulate across pages.
- Poster downloads are capped at 8 MiB and decoded as downscaled thumbnails.

## Source compatibility status
- **XVideos:** known working on the user's Fire TV Stick 4K Max.
- **Other sources:** removed because they did not work reliably on the user's Fire TV. Do not re-add without explicit user approval and successful device testing.
- The generic HTML parser may not discover every card on JavaScript-rendered pages. Pagination depends on a public next-page link exposed in the returned HTML.
- No login, DRM, paywall, regional, or age-gate restriction is bypassed.

## Build
From this directory:
`gradle --no-daemon assembleDebug`

GitHub Actions workflow: `.github/workflows/pvul-webview-build.yml`.

## Upstream attribution
The project is being adapted toward TV catalogue patterns found in FlickTV. This implementation is not a full source-code import of FlickTV. Before importing or distributing upstream FlickTV code, retain its GPL-3.0 license and comply with its corresponding source-distribution obligations.


### Home toolbar
- Refresh: enlarged arrow button.
- PIN: labelled, wider button.
- Language: text button; History is not shown on the home toolbar.


## 2026-12-25 — Pagination language fix
- Added localized `load_more` and `loading_more` strings for German, Russian and English.
- Replaced the hard-coded Russian pagination button text with the selected-language dictionary lookup.
- The pagination action and XVideos page-loading behavior are unchanged.


### Branding
- Display name: **Xvideos by PVUL**.
- Launcher icon selection: pending user choice from the ten-concept collage.


### Launcher icon
- Selected design: glossy red chrome X, `Xvideos by PVUL` branding.
- Resource: `app/src/main/res/drawable-nodpi/ic_pvul.jpg`.


## 2026-12-25 — Launcher icon safe area and favorites UI removal
- Added `ic_pvul_safe.xml`, an inset drawable that scales the selected red chrome X artwork inward to prevent edge clipping in launchers that apply icon masks.
- Updated the application icon reference to the safe-inset drawable; the original artwork remains unchanged.
- Removed the per-card Add to Favorites button and the Favorites action from the video details dialog because the feature is not used in the current single-purpose catalogue UI.
- Kept XVideos catalogue, playback, language, PIN and refresh behavior unchanged.
- Build and Fire TV launcher visual validation are pending.
