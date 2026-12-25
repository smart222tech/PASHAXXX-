# Development Status

## Current branch
feature/pasha-flix-flicktv-base

## Current state
- Six sources are registered in the source selector.
- Generic HTML catalogue parser supports common lazy-loaded and responsive poster attributes.
- XVideos keeps its previously working embed route.
- Pornhub now opens its official watch page because the forced embed route showed a black player in the user's test.
- Other sources use official watch pages unless a public embed pattern is verified.
- Fire TV remote cursor/navigation support remains in place.
- Build and real-device validation are pending for this cycle.

## Known validation gaps
- XVideos poster extraction must be confirmed against current live markup.
- Pornhub playback must be retested after the official-page change; WebView/device/site compatibility may still prevent playback.
- Pornav.net, YouPorn, RedTube and Tube8 have not yet been confirmed on the user's Fire TV device.
