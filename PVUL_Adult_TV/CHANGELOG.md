# Changelog

## 2026-12-25 — XVideos-only TV catalogue
- Removed Pornhub, Pornav.net, YouPorn, RedTube and Tube8 from the configured source list.
- Removed source-selection tabs; the app starts directly in XVideos.
- Added discovery of category/tag links exposed in the public XVideos page markup.
- Added next-page URL discovery and a Fire TV-friendly Load More control.
- Removed the parser's 48-card hard stop so each loaded page can contribute all matching cards.
- Kept the known-working XVideos embed playback path unchanged.
- Category totals are not fabricated; current UI reports loaded video counts, pending reliable extraction of site-provided per-category totals.


## 2026-12-25 — Compact Fire TV catalogue
- Removed the non-working search UI and redundant navigation/continue-watching/status controls.
- Added compact History, Refresh, PIN and language controls.
- Kept XVideos as the sole configured source; removed XNXX and RedTube after the user confirmed they do not work.
- Removed the source selector from the home screen because only one source remains.
- Category chips now appear only when discovered; the redundant “All videos” chip is removed.
\n\n## 2026-12-25 — Single-source reliability fix\n- Restricted AdultSources to XVideos only.\n- Removed the source-selector row from the Fire TV toolbar.\n- Existing XVideos catalogue, pagination and playback implementation remain unchanged.\n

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
