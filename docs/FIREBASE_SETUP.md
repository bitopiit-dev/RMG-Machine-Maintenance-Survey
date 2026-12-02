# Firebase Central Submit Setup (Realtime Database)

This app submits anonymous survey rows over HTTPS REST, so no Firebase SDK
or google-services.json is needed.

## 1. Firebase project
Project: rmg-maintenance-survey. Realtime Database (asia-southeast1):
https://rmg-maintenance-survey-default-rtdb.asia-southeast1.firebasedatabase.app

## 2. Rules (published)
Write-only rules are published on the database: anonymous users can only
add a new survey_responses entry with all required fields; reads, edits
and deletes are denied. Read/export data from the Firebase console.

## 3. App settings
Admin Panel > Central submit settings:
- Firebase Realtime Database URL: the URL above
- Firebase key: leave empty
- Table name: survey_responses

Offline submissions stay in the pending queue and sync when online.

## 4. Export
Realtime Database > Data > Export JSON, then convert to CSV for reporting.
