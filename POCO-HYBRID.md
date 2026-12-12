# iDroid 0.6 POCO Hybrid

Based on official v0.6 (bb5e85d) and the complete POCO Stability Plus history (d8f3dc8). This branch retains the official GPU and device support, manual FPS controls, 2x default, cadence matching, battery and network fixes. New changes: correct v0.6 version label, thermal-aware guest boot cap and live panel requests (60 Hz during severe thermal state; lower requested rates preserved), and refresh-rate-only requests on single-resolution displays. The guest's internal cadence cannot change mid-boot; no claim of sustained FPS or battery savings. Android thermal protections remain enabled.

Build: Actions > APK > Run workflow > poco-v06-hybrid. Verify the artifact SHA-256 and signing certificate. A different signing key cannot update the existing installation; do not uninstall or clear data without a verified backup. Source changes are experimental, not device tested.

## Smooth revision

Adds an opt-in Smooth preset (346 pt, 2x, 60 FPS cap), Balanced (390 pt, 2x, 60), experimental High refresh (346 pt, 2x, 120), and Cool (320 pt, 2x, 30). The Smooth preset renders about 21% fewer pixels than 390 pt at the same backing scale. Software fallback presents the latest bitmap on vsync rather than drawing each incoming frame; the zero-copy GPU path is untouched. Main-thread rate changes use the latest thermal/saver state. FPS measurement now accumulates sub-500-ms samples. Do not use force stop routinely: it may prevent a GPU cache flush. Existing settings are not reset. Unit-test source added; full APK build and on-device measurements still required.
