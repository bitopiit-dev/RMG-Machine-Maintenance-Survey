# RMG Machine Maintenance Survey

Android survey app for anonymous Maintenance Department service evaluation by the Sewing Department at BGL.

## Current version

- Version: 2.1.2
- Package: `com.bitopibd.rmgsurvey.bgl`
- Platform: Android

## Features

- Anonymous mobile survey participation
- Bangla/English language switch
- Neon-only reference glass UI
- Neon glass cards with cyan borders, circular stats, and animated background
- App share option with share icon, direct APK download link, and QR code
- Compact animated BN/EN toggle and Share side by side
- Present date shown in the survey header
- One scroll page with all questions and one final **Save and Lock** action
- 10 maintenance service rating questions (5 to 1 and N/A)
- Tap a selected answer again to undo it
- Notification tone when an answer is selected or removed
- Voice listen/pause controls for each question
- Spoken confirmation for selected or removed answers
- Common problem selection with selected-problem count
- Best area, improvement area, and suggestion fields
- Optional voice opinion recording with the written opinion
- Overall satisfaction rating
- Full-screen responsive dark UI with entrance, pulse, and selection animations
- Admin panel with participant count, participation date/time, results, and survey unlock/new survey control
- Firebase Realtime Database central submit with offline pending queue
- Local result summary and CSV share/export

No respondent name, employee ID, line number, mobile number, or signature is collected.

## Central submit

The current central-submit backend is Firebase Realtime Database. See `docs/FIREBASE_CENTRAL_SUBMIT.md` for setup notes. The older Supabase document is kept only as legacy reference.

## Privacy

Survey responses are anonymous. Optional voice opinion audio is included only when the respondent records it. Do not put private service keys or admin secrets in the app or repository.

## Developer

K A Rahman

## Copyright

Copyright © 2026 K A Rahman. All rights reserved. See `LICENSE`.

## Web version

- Responsive web version: `web/index.html` (GitHub Pages copy: `docs/index.html`)
- Works on laptop, desktop, tablet, and mobile browsers with auto-adjust layout.
- Uses the same Firebase Realtime Database config, responses, and device install endpoints as the Android app.


## One-time survey codes

Admin can generate one-time survey codes from the admin panel and turn code requirement on/off. Publish the updated `docs/firebase-rtdb-rules.json` rules in Firebase before enabling codes for staff.
