# Roadmap

## Current focus — XVideos TV client
1. Verify the next-page selector against live XVideos HTML on Fire TV.
2. Verify category/tag navigation links and add site-provided category totals where publicly exposed.
3. Test multiple pages and deduplication to confirm the catalogue grows beyond the first page.
4. Improve lazy poster extraction based on real current XVideos markup.
5. Test long-list scrolling, focus restoration and remote navigation on Fire TV Stick 4K Max.
6. Add robust retry/loading/empty states and prevent duplicate pagination requests.

## Source policy
- XVideos is the only enabled source because it is the only source confirmed by the user to play reliably on their Fire TV device.
- Do not add another provider unless its catalogue and playback are independently verified on the target device.
