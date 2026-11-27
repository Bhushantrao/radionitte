NITTE RADIO – HIGH-FIDELITY UI (matches the paper / Balsamiq wireframe 1–8)

01_mobile_home.svg              Wireframe 1 – Home
02_mobile_live_radio.svg        Wireframe 2 – Live Radio (channel chips + listener count)
03_mobile_podcasts.svg          Wireframe 3 – Podcasts (category chips, download + bookmark per row)
04_mobile_episode_detail.svg    Wireframe 4 – Episode detail
05_mobile_playlist_voting.svg   Wireframe 5 – Playlist voting
06_mobile_library.svg           Wireframe 6 – Library (Saved / Downloads / Recent, OFFLINE badges)
07_mobile_full_player.svg       Wireframe 7 – Full player
08_desktop_website.svg          Wireframe 8 – Responsive website (1440 x 900, sticky player)
09_mobile_profile.svg           Extra – Profile tab (notification toggles, storage)

IMPORT INTO FIGMA
1. Create a new Design file.
2. Select all SVG files and drag them onto the canvas (or File > Place image).
3. Select each screen > right-click > "Frame selection" (Ctrl/Cmd+Alt+G), then Ungroup (Shift+Cmd/Ctrl+G) to edit.
4. Text stays editable. If Inter is missing, install it from Google Fonts or swap the font.

MAKE IT A PROTOTYPE (Prototype tab, "On tap → Navigate to")
- Mini-player bar (every screen)      → 07 Full player   (use "Open overlay / Slide in from bottom")
- Bottom nav: Home → 01 · Shows → 03 · Saved → 06 · Profile → 09
- 01: Play on LIVE card → 02 · "See all" → 03 · "Vote now" → 05
- 03: episode row / featured card → 04 · 04: "‹" Back → 03 · "Play episode" → 07
- 06: episode row → 04 · 07: "⌄" → Back
Tip: make the mini-player + nav a Component so it is identical on every screen,
and set them to "Fixed position when scrolling" to show the persistent player.

Colours: purple #49277D · orange #FF9B45 · text #25212D · grey #777184 · light #F1ECF7 · bg #F7F5FA
