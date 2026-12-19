# Insta Ops

Android app to run three Instagram accounts on a fixed posting routine.

- **Today**: the 3 daily slots (15:00, 21:00, 03:00 by default), equivalent times in New York / Los Angeles / London,
  account rotation, per-account checklist (R1/R2 reels + Out), break timer.
- **Reels**: 7 pre-selected videos (compressed, bundled in the app) with score, suggested account + slot, caption,
  sound to use and notes. Buttons: **Share to Instagram** (copies the caption, opens Instagram with the video),
  copy caption, save to gallery, edit, delete. **Import video** adds more from the gallery.
- **Trends**: US trending sounds, formats, dates (Christmas, Boxing Day, New Year) and ready-to-copy captions (snapshot of Dec 19, 2026).
- **Stats**: followers and link clicks per account/slot, best slot, 1,000 / 10,000 milestones, estimated earnings, CSV share.
- **More**: caption generator, settings (names, slots, time zone, reminders, price per click).

Share notes: Instagram ignores captions sent through share intents, so the caption is copied to the clipboard.
For Instagram copies living inside the app cloner, use **Save to gallery** and pick the video from inside that copy.

## Build
Push to GitHub (branch `main`): Actions > *Build APK* > download `insta-ops-debug-apk`.
Or locally: `./gradlew assembleDebug`.
