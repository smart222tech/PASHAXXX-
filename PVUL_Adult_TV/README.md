# PASHXXX — Android TV / Fire TV

Native Android TV catalogue prototype built in Kotlin. The application does not present a general-purpose browser UI.

## Current implementation
- Three configured sources only: PornAv, XVideos and Pornhub.
- First-run 18+ confirmation.
- Source tabs and a remote-focusable poster catalogue.
- HTML metadata/catalog extraction using Jsoup.
- Native Media3 playback for direct MP4/HLS URLs exposed in public page markup.
- Landscape TV layout and D-pad focus scaling.
- Poster URL detection supports lazy-loaded and responsive image attributes, including relative URLs and `srcset`.
- Poster downloads are capped at 8 MiB and decoded as downscaled thumbnails to reduce Fire TV memory pressure.
- Poster thumbnails are cached in an in-memory LRU cache.

## Build
From this directory:
`gradle --no-daemon assembleDebug`

GitHub Actions workflow: `.github/workflows/pvul-webview-build.yml`.

## Important compatibility note
The three sites use different page structures and may render catalogues or playback through JavaScript, protected embeds, session-bound URLs or DRM. The current generic parser intentionally does not bypass access controls and only hands direct MP4/HLS URLs to Media3. Site-specific parsing and playback compatibility still require validation against the live pages. A source can therefore show an empty catalogue or a page without a playable direct stream until its adapter is implemented and tested.

## Upstream attribution
The project is being adapted toward the TV catalogue patterns found in FlickTV. This initial native implementation is not a full source-code import of FlickTV. Before importing or distributing upstream FlickTV code, retain its GPL-3.0 license and comply with its corresponding source-distribution obligations.
