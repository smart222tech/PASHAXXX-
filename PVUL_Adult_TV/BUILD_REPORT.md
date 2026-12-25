# Build Report

## Cycle: 2026-12-25 — XVideos-only reliability fix

### Changes
- Kept the compact toolbar with History, Refresh, PIN and language controls.
- Restricted the app to XVideos and removed the source selector row.
- Added category/tag link discovery from page markup.
- Added public next-page link detection and a Load More control.
- Removed the 48-card parser cap; video cards remain deduplicated by page URL.
- Preserved the known-working XVideos embed playback path.

### Verification
- GitHub source changes committed to feature/pasha-flix-flicktv-base (latest UI commit: `498944528956f8da1ce3dfecc2373891df4be82e`).
- No Android build result or Fire TV device test has been confirmed yet.
- Category totals are intentionally not guessed. The app can show loaded-card totals; exact per-category totals require finding an exposed count in live markup.

### Next
- Check GitHub Actions build.
- Test initial catalogue, next page, category navigation, poster display and video playback on Fire TV Stick 4K Max.


## 2026-12-25 — Compact Fire TV catalogue and experimental sources
- Removed the non-working search UI and redundant navigation/continue-watching/status controls.
- Added compact History, Refresh, PIN and language controls.
- Kept XVideos as the only source; XNXX and RedTube were removed after the user confirmed they do not work.
- Category chips now appear only when discovered; the redundant “All videos” chip is removed.
\n\n## Follow-up fix — single source\n- Updated `AdultSources.all` to contain XVideos only.\n- Removed the now-redundant source selector from the home screen.\n- Build and Fire TV validation are pending; no successful APK is claimed yet.\n

## 2026-12-25 — Final toolbar refinement
- Removed the History button from the home toolbar.
- Replaced the language globe with a clearly labelled `Language` button.
- Kept the `PIN` label and increased its button width and text size.
- Enlarged the Refresh arrow button for easier Fire TV remote selection.
- XVideos-only catalogue and playback flow are unchanged.


## 2026-12-25 — Pagination language fix
- Added localized `load_more` and `loading_more` strings for German, Russian and English.
- Replaced the hard-coded Russian pagination button text with the selected-language dictionary lookup.
- The pagination action and XVideos page-loading behavior are unchanged.


## 2026-12-25 — App rebrand
- Updated the Android launcher/app label to `Xvideos by PVUL` in the main manifest.
- The applicationId and playback implementation are unchanged.
- Ten visual icon concepts were generated for user selection; the launcher icon asset is not replaced until a design is selected.


## 2026-12-25 — Selected launcher icon integrated
- Replaced the previous `ic_pvul.png` resource with the selected glossy red chrome X icon as `drawable-nodpi/ic_pvul.jpg`.
- The existing manifest resource reference `@drawable/ic_pvul` is preserved; Android resolves the JPEG drawable by resource name.
- App display name remains `Xvideos by PVUL`; applicationId and playback code are unchanged.
- Final APK build and Fire TV launcher verification are pending.


## 2026-12-25 — Launcher icon safe area and favorites UI removal
- Added `ic_pvul_safe.xml`, an inset drawable that scales the selected red chrome X artwork inward to prevent edge clipping in launchers that apply icon masks.
- Updated the application icon reference to the safe-inset drawable; the original artwork remains unchanged.
- Removed the per-card Add to Favorites button and the Favorites action from the video details dialog because the feature is not used in the current single-purpose catalogue UI.
- Kept XVideos catalogue, playback, language, PIN and refresh behavior unchanged.
- Build and Fire TV launcher visual validation are pending.
