# Roadmap

## Next development cycle
1. Validate all six source catalogues on Fire TV Stick 4K Max.
2. Record poster success, catalog count, playback startup, audio/video, remote navigation and stability per source.
3. Add source-specific poster selectors only where live HTML proves they are needed.
4. Diagnose playback errors using official page behavior and WebView media diagnostics; do not bypass DRM or access controls.
5. Add per-source status indicators (catalog loaded / poster availability / playback handoff).
6. Add graceful empty-state messaging and retry controls for temporarily unavailable sources.

## Current source set
- XVideos
- Pornhub
- Pornav.net
- YouPorn
- RedTube
- Tube8

## Acceptance criteria
- Every source can be selected with the Fire TV remote.
- Catalogue cards show title and poster when the public page exposes them.
- Playback is tested independently for each source; a source is not marked working until video and audio are confirmed on-device.
