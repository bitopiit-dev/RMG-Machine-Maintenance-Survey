# RMG Machine Maintenance Survey

Mobile survey app for Maintenance Department service evaluation by Sewing Department.

## Features
- Anonymous mobile survey participation
- Bangla/English language switch
- One-question-per-step survey flow
- 10 maintenance service rating questions (5 to 1 and N/A)
- Common problem selection
- Best area, improvement area, and suggestion fields
- Overall satisfaction rating
- Local result summary with satisfaction percentage and grade
- Admin panel with participant count and participation date/time
- Supabase central submit settings with offline pending queue
- CSV share/export

No respondent name, employee ID, line number, mobile number, or signature is collected.

## Supabase
See `docs/SUPABASE_CENTRAL_SUBMIT.md` for the central submit table setup. Use the Supabase anon key in the app admin settings; never put a service-role key in the app.

## Developer
@2026 K A Rahman
