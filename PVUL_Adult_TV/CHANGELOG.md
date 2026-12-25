# Changelog

## 2026-12-25 — XVideos-only TV catalogue
- Removed Pornhub, Pornav.net, YouPorn, RedTube and Tube8 from the configured source list.
- Removed source-selection tabs; the app starts directly in XVideos.
- Added discovery of category/tag links exposed in the public XVideos page markup.
- Added next-page URL discovery and a Fire TV-friendly Load More control.
- Removed the parser's 48-card hard stop so each loaded page can contribute all matching cards.
- Kept the known-working XVideos embed playback path unchanged.
- Category totals are not fabricated; current UI reports loaded video counts, pending reliable extraction of site-provided per-category totals.


## 2026-12-25 — Compact Fire TV catalogue and experimental sources
- Removed the non-working search UI and redundant navigation/continue-watching/status controls.
- Added compact History, Refresh, PIN and language controls.
- Added source switching for XVideos, XNXX and RedTube; XNXX and RedTube remain unverified experiments pending Fire TV testing.
- Category chips now appear only when discovered; the redundant “All videos” chip is removed.
