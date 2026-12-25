# Roadmap

## Current focus — compact multi-source TV catalogue
1. Verify the compact one-row toolbar and source selector on Fire TV; ensure the first poster row is immediately visible.
2. Verify category/tag navigation links and add site-provided category totals where publicly exposed.
3. Test multiple pages and deduplication to confirm the catalogue grows beyond the first page.
4. Improve lazy poster extraction based on real current XVideos markup.
5. Test long-list scrolling, focus restoration and remote navigation on Fire TV Stick 4K Max.
6. Add robust retry/loading/empty states and prevent duplicate pagination requests.

## Source policy
- XVideos remains the known-working default source.
- XNXX and RedTube are explicitly experimental options for the user's Fire TV test; remove either if playback or remote navigation fails.


## 2026-12-25 — Compact Fire TV catalogue and experimental sources
- Removed the non-working search UI and redundant navigation/continue-watching/status controls.
- Added compact History, Refresh, PIN and language controls.
- Added source switching for XVideos, XNXX and RedTube; XNXX and RedTube remain unverified experiments pending Fire TV testing.
- Category chips now appear only when discovered; the redundant “All videos” chip is removed.
