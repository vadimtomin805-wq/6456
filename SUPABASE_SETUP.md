# Supabase connection (later stage)

Do not paste secret/service-role keys into the Android app or commit them to GitHub.

When ready:
1. Create a Supabase project.
2. Copy the Project URL and publishable/anon key from the project API settings.
3. Configure email authentication and email OTP templates/SMTP as required.
4. Create the database schema and enable RLS on every user-data table.
5. Create private Storage buckets and policies for avatars and attachments.
6. Add the Supabase Kotlin SDK dependencies and a small data layer.
7. Put only the Project URL and publishable key in local build configuration or GitHub Actions secrets. These values are not a substitute for RLS.
8. Test with two separate accounts to prove users cannot access each other's private chats or files.

The project intentionally does not contain placeholder credentials or pretend that cloud messaging is already operational.
