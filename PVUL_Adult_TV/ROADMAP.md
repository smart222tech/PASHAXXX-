# Roadmap

## Current focus — stable XVideos-only Fire TV catalogue
1. Verify the compact one-row toolbar and source selector on Fire TV; ensure the first poster row is immediately visible.
2. Verify category/tag navigation links and add site-provided category totals where publicly exposed.
3. Test multiple pages and deduplication to confirm the catalogue grows beyond the first page.
4. Improve lazy poster extraction based on real current XVideos markup.
5. Test long-list scrolling, focus restoration and remote navigation on Fire TV Stick 4K Max.
6. Add robust retry/loading/empty states and prevent duplicate pagination requests.

## Source policy
- XVideos is the only enabled source and remains the known-working default.
- Do not add other sites unless the user explicitly asks and playback is verified on the target Fire TV device.


## 2026-12-25 — Compact Fire TV catalogue and experimental sources
- Removed the non-working search UI and redundant navigation/continue-watching/status controls.
- Added compact History, Refresh, PIN and language controls.
- Kept XVideos as the sole source; XNXX and RedTube were removed after failing on the user's Fire TV.
- Category chips now appear only when discovered; the redundant “All videos” chip is removed.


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
