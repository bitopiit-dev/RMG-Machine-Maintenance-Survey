## v2.2.10 - 2026-12-07

- Switched the survey interface to Template 05 Industrial Big Touch (first five templates): dark charcoal + safety yellow, flat high-contrast rows, one question at a time with Back/Next navigation (12 steps: 10 questions, problems, overall + comments, then Save & Lock).
- Removed the neon glass look and circular progress ring; progress is now a 12-segment yellow step bar with a bold yellow step label.
- Rating buttons are now 54px full-width rows in best-first order with 20px coloured dots and a right tick when selected.
- Updated in-app share link and QR code to the v2.2.10 APK.

## v2.2.9 - 2026-12-07

- Switched the survey interface to the combined Template 01 Neon Glass + Template 05 Industrial Big Touch: dark neon glass look with very large touch buttons, one question at a time with Back/Next navigation (12 steps: 10 questions, problems, overall + comments, then Save & Lock).
- Added a teal circular progress ring and a 12-segment yellow step bar (web header and app survey widget).
- Selected ratings now highlight yellow with a tick; tap again to undo.
- Updated in-app share link and QR code to the v2.2.9 APK.

## v2.2.8 - 2026-12-07

- Switched the survey interface to Template 04 All-in-One Scroll: light corporate teal/white look, same single-scroll flow and Save & Lock.
- Added a yellow linear progress bar with n/N in the header (web) and survey widget (app).
- Rating chips now use 2-column coloured dots (red to green) in the app and web.
- Updated in-app share link and QR code to the v2.2.8 APK.

## v2.2.6 - 2026-12-05

- Security fixes: period lock, voice privacy, offline auto-sync, rotation fix, backup disabled.
- Updated in-app share link and QR code to the v2.2.6 APK.

## v2.2.5 - 2026-12-05

- Fixed Android startup crash caused by a manifest activity-name mismatch.
- Updated web app version markers.

## v2.2.2 - 2026-12-05

- Hardened Android startup, voice init, clock tick, and config refresh against crashes.
- Fixed the default survey period to use the current half-year.
- Updated web app version markers.

## v2.2.1 - 2026-12-05

- Restored the known-good v2.1.6 Android startup base and re-applied the device period lock with a local admin unlock audit log to fix the keeps-stopping crash.

## v2.2.0 - 2026-12-05

- Rebuilt the Android app with a safer Java 8 bytecode target and Throwable startup fallback to fix the keeps-stopping crash.

## v2.1.9 - 2026-12-05

- Fixed app startup crash handling with a safe fallback screen.
- Delayed device install registration and config fetch until after the first screen loads.

## v2.1.8 - 2026-12-04

- Removed the one-time code system.
- Added device/browser period lock: one submission per device/browser per survey period.
- Repeat submissions in the same period are blocked.
- Admin unlock now writes an audit log with admin, time, period, and device hash.
- Updated Firebase RTDB rules draft for `device_locks` and `admin_audit`.

## v2.1.7 - 2026-12-04

- Added optional one-time survey code system for Android and web.
- Admin can generate one-time codes and turn code requirement on/off from the admin panel.
- Codes are stored in Firebase as hashes and can be used only once.
- Updated Firebase RTDB rules draft for `survey_codes` claim protection.

# Changelog

## v2.1.6

- Added a Start New Survey button on the locked screen so the next person can start a fresh survey on the same phone/browser without admin login.

## v2.1.5

- Fixed the v2.1.4 APK install compatibility metadata so Android accepts the update on current phones.

## v2.1.4

- Set the new RMG Survey launcher icon with the sewing machine, rating faces, and RMG Survey text.
- Added a bottom Logout & Back to User Interface button in the web admin dashboard so logout is visible after scrolling.
- Added web audio-opinion recording in the comments section with record, play, and delete controls; recorded audio is included in central submit.

## v2.1.3 (built locally, not released)

- Replaced local/default admin password login with Firebase Auth email/password admin login.
- Admin central reads and survey-config writes now use Firebase Auth tokens.
- Removed local password-change and monitor-code controls; admin password changes belong in Firebase Console.
- Added draft RTDB rules for admin-only central reads and survey-config writes; publish them together with the v2.1.3 app/web release.

## v2.1.2

- Added admin Logout and Back to User Interface controls in the app and web admin dashboard.

## Web

- Added a responsive web version for laptop and desktop use with auto-adjust layout.

## v2.1.1

- Added a visible Admin button in the header for easier admin login access.

## v2.1.0

- Added an expanded admin interface with dashboard graph, device install count, dated results, question/title/design controls, monitor access, password change, and weekly CSV/PDF reports.

## v2.0.2

- Locked voice playback to Bangla or English only on every device.

## v2.0.1

- Changed the share QR code and link to start the APK download directly.

## v2.0.0

- Removed Day mode and matched the neon reference glass UI with circular stats and period switch.

## v1.9.11

- Replaced vibrant Day mode styling with decent official survey colors; Neon mode remains unchanged.
- Made BN/EN and DY/NE single animated sliding toggle buttons.

## v1.9.10

- Changed BN/EN and DY/NE header controls to single tap-to-switch toggle buttons.

## v1.9.9

- Changed header controls to compact BN/EN, DY/NE, and Share buttons side by side.

## v1.9.8

- Removed Night mode; only Day and Neon modes remain.
- Added app share option with share icon, copyable download link, and QR code.

## v1.9.7

- Added neon mode inspired by glowing navy reference cards.
- Added Day/Night/Neon theme toggle with neon borders, buttons, inputs, and animated background.

## v1.9.6

- Added colourful vibrant day mode with a Day/Night toggle.
- Added bright animated day background, light vibrant cards, and readable day text/input styling.

## v1.9.5

- Removed the Koda text from the survey header.
- Added present date display in the survey header.
- Added tap-again undo for rating answers and overall satisfaction.
- Added notification tone for answer selection and undo.
- Updated survey progress immediately after select/undo.
- Completed repository documentation and copyright files.

## v1.9.4

- Improved full-screen auto-adjust spacing.
- Added smooth card entrance, pulse, and selection pop animations.
