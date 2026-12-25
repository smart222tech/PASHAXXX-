# Development Status

## Branch
feature/pasha-flix-flicktv-base

## Current implementation
- XVideos is the only configured source. XNXX and RedTube have been removed.
- App opens directly into the XVideos catalogue; the redundant source selector is removed.
- Public category/tag links are discovered from the loaded page and shown as remote-focusable buttons.
- The catalogue parser no longer stops at 48 cards.
- Public next-page links are detected and a Load More button requests the next page.
- Cards are accumulated and deduplicated by video page URL.
- Existing XVideos embed playback path is preserved.

- Toolbar controls are reduced to compact History, Refresh, PIN and language icons; search, Continue Watching, redundant navigation, status counters and cache-clear controls are not shown on the home screen.

## Validation still required
- Confirm pagination selector against live site markup; if no next link is exposed in the static response, additional site-specific page URL handling will be needed.
- Confirm category link selector and whether category totals are present in public markup.
- Confirm poster loading and multi-page browsing on Fire TV Stick 4K Max.
- APK build and device validation are pending for this cycle.


## 2026-12-25 — Compact Fire TV catalogue and experimental sources
- Removed the non-working search UI and redundant navigation/continue-watching/status controls.
- Added compact History, Refresh, PIN and language controls.
- Kept XVideos as the sole source; removed XNXX and RedTube after the user reported they do not work.
- Category chips now appear only when discovered; the redundant “All videos” chip is removed.
\n\n## Single-source reliability fix\n- AdultSources contains XVideos only.\n- The home toolbar no longer displays a source selector.\n- Existing XVideos playback and catalogue pagination are preserved.\n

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
