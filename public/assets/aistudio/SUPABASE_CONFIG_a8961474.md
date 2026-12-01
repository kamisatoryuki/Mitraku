# Supabase Android configuration

Project URL (provided): `https://ssuxzlhooxgkbnkpnwyd.supabase.co`

Project ref: `ssuxzlhooxgkbnkpnwyd`

The publishable/anon key has not been supplied in this brief. Obtain it from the target project's API settings; never guess it.

Recommended handling:
- Keep local values in an uncommitted local configuration file or environment/secret facility supported by the build environment.
- Expose only the publishable/anon key to the Android client.
- Do not place a service-role key, secret key, database password, or admin token in the APK.
- Confirm RLS is enabled and policies are correct for every exposed table.
- Confirm the six public tables are exposed through the Data API and have required role grants.

The exact dependency coordinates/versions must be selected from the official Supabase Kotlin installation documentation and matched to the generated project's Kotlin/Gradle versions. The client MVP requires `auth-kt` and `postgrest-kt`; it does not require `realtime-kt` or `storage-kt`.
