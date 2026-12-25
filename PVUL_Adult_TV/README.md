# PASHXXX — Android TV / Fire TV

Native Android TV catalogue prototype built in Kotlin. The application does not present a general-purpose browser UI.

## Current implementation
- Single configured source: XVideos. The app opens directly into its catalogue.
- First-run 18+ confirmation.
- Remote-focusable XVideos catalogue with category links discovered from the public page.
- HTML metadata/catalog extraction using Jsoup.
- Native Media3 playback for direct MP4/HLS URLs exposed in public page markup.
- Landscape TV layout and D-pad focus scaling.
- Poster URL detection prioritizes lazy-loaded attributes (`data-src`, `data-original`, `data-thumb`, etc.), responsive `srcset`, and protocol-relative URLs.
- Catalogue pagination uses the public next-page link when present and exposes a Load More control; cards are accumulated across pages without the previous 48-card parser cap.
- Poster downloads are capped at 8 MiB and decoded as downscaled thumbnails to reduce Fire TV memory pressure.
- Poster thumbnails are cached in an in-memory LRU cache.

## Build
From this directory:
`gradle --no-daemon assembleDebug`

GitHub Actions workflow: `.github/workflows/pvul-webview-build.yml`.

## Important compatibility note
Only XVideos is currently enabled because the other tested sources did not provide reliable Fire TV playback. The app now focuses on XVideos rather than exposing unsupported source tabs. The parser follows a public next-page link where available and category links exposed by the page. Category counts reflect the cards loaded by the app, not the site's global totals. The site may still render additional catalogue content through JavaScript, session-bound requests or dynamic scrolling. The current generic parser intentionally does not bypass access controls and only hands direct MP4/HLS URLs to Media3. Site-specific parsing and playback compatibility still require validation against live pages. Pornhub now opens its official watch page instead of forcing the `/embed/` route that produced a black player on the tested Android TV WebView. XVideos retains its known working embed route. Other sources currently use their official pages unless a documented public embed pattern is verified. No login, DRM, paywall, regional, or age-gate restriction is bypassed.

## Upstream attribution
The project is being adapted toward the TV catalogue patterns found in FlickTV. This initial native implementation is not a full source-code import of FlickTV. Before importing or distributing upstream FlickTV code, retain its GPL-3.0 license and comply with its corresponding source-distribution obligations.
