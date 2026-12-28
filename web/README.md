# TransGuard Web Application (HTML / CSS / JS)

Standalone, responsive web version of **TransGuard: Multi-Parameter Distribution Transformer Heat & Blast Prediction System**.

## Files
- `index.html` — Responsive shell (mobile bottom nav + desktop sidebar), animated splash screen, Safety & Privacy modal, and all 4 views (`Monitor`, `Alerts`, `Contacts`, `ESP32`).
- `styles.css` — Industrial dark/light themes, radial blast risk gauge styles, radar GPS box, and breakpoints.
- `app.js` — ESP32 HTTP polling & WebSocket client, JSON/key=value parser, multi-parameter blast risk scoring, English & తెలుగు (Telugu) live switching, localStorage persistence, and `sms:` broadcast links.

## Running / Hosting
1. **Local / Browser**: Open `index.html` directly in any modern browser, or serve with `npx serve web` / `python3 -m http.server`.
2. **Host directly on ESP32**: Upload `index.html`, `styles.css`, and `app.js` to your ESP32 **LittleFS/SPIFFS** so users connected to the ESP32 Wi-Fi AP open the dashboard directly at `http://192.168.4.1/`.
3. **CORS header (if hosted externally)**: Add `server.sendHeader("Access-Control-Allow-Origin", "*");` on your ESP32 `/data` route.
