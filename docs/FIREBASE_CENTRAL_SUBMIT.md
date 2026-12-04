# Firebase Realtime Database Central Submit

The app submits survey responses to Firebase Realtime Database under the `survey_responses` path.

## App behavior

- The app stores responses locally first.
- Pending responses are kept in an offline queue when network submission is not completed.
- Optional voice opinion audio is included with the central submission when recorded.
- Admin settings can review central-submit configuration from the app admin panel.

## Firebase setup notes

- Create a Firebase Realtime Database for the survey project.
- Configure database rules so the app can create survey submissions under `survey_responses`.
- Restrict reading, updating, and deleting survey data to authorized admins only.
- For v2.1.3, Firebase Authentication Email/Password and the admin user are configured in Firebase Console. Publish `docs/firebase-rtdb-rules.json` together with the v2.1.3 app/web release so admin reads and `survey_config` writes require that admin account.
- Do not place private service-account keys or admin secrets in the Android app or this repository.
- Test one submission from the app and confirm the new response appears under `survey_responses` before office rollout.
