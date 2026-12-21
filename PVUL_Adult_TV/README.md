# PVUL Adult TV

Android TV / Amazon Fire TV Stick focused browser app with a remote-first interface.

## Build
Open this folder in Android Studio or run:
`gradle assembleDebug`

GitHub Actions builds `app-debug.apk` on pushes to this folder and uploads it as the `PVUL-Adult-TV-debug` artifact.

## Features
- Remote-friendly site bar and native controls (D-pad, OK, Back, media keys).
- WebView with JavaScript, cookies and DOM storage.
- Blocks new-window popups and a small set of common advertising hosts.
- Detects accessible HTML5 video URLs and offers built-in Media3 playback.
- Optional VLC / MX Player handoff when installed; built-in playback is the fallback.
- Phone touchscreen remains supported.

## Limitations
Some sites use DRM, blob URLs, encrypted manifests, or player-specific authentication. Those streams cannot always be extracted or handed to another player. In those cases the video stays in the website's own player. Popup/ad blocking is best-effort and cannot guarantee that every site overlay or redirect is suppressed.
