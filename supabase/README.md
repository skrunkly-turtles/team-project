# Online pin setup

Use the same Supabase project for every teammate. Each user signs up/logs in with their own email and password; the app obtains and refreshes their individual session token.

## Database and photos

In the project's Supabase SQL Editor:

1. For a **new, empty project only**, run `001_schema.sql`.
2. Run `002_pin_creation.sql` on both existing and new projects.

The second migration adds atomic pin creation, maps `visible=false` to Friends-only, and creates the private `pin-images` bucket. Apply it before running this version of the app. It changes previously owner-only online pins into Friends-only pins to match the agreed two-audience design.

Photos upload under the authenticated owner's folder. Public-pin photos are available to signed-in users, Friends-only photos to the owner and friends. The app downloads photos using the current session, rather than storing public or expiring download URLs. Deletion and failed creation clean up unreferenced uploads; interrupted requests can leave orphaned uploads for later owner cleanup.

## Run the app

Set these environment variables in IntelliJ's Main run configuration (or the shell used to launch Java):

```text
PERSISTENCE_MODE=supabase
SUPABASE_URL=https://YOUR_PROJECT.supabase.co
SUPABASE_PUBLISHABLE_KEY=sb_publishable_YOUR_PUBLIC_KEY
MAPBOX_ACCESS_TOKEN=YOUR_MAPBOX_TOKEN
```

Use the publishable key, never a service-role/secret key. JSON remains the default when `PERSISTENCE_MODE` is absent. Existing local accounts/pins are not automatically migrated online.

## Verification

`mvn clean test` runs offline request, photo, UI and local lifecycle tests. Tests do not require a live Supabase project.

For live tests, configure two **dedicated test accounts** using `SUPABASE_TEST_EMAIL`, `SUPABASE_TEST_PASSWORD`, `SUPABASE_TEST_EMAIL_B`, and `SUPABASE_TEST_PASSWORD_B`, plus the project URL and publishable key above. Then run:

```bash
mvn -Dtest=SupabaseConnectionTest,SupabaseTwoAccountTest,SupabasePinsVisibilityTest test
```

`tests/pin_creation.sql` checks ID assignment, ownership, word-limit validation, Friends-only reads, and deletion in a rollback-only transaction. Run it only on an isolated test project after both migrations. It inserts reserved test users and assumes their IDs/usernames are unused.

Finally, manually test Add Pin with a photo, restart, log in as another account, accept a friend request, compare Public/Friends-only visibility, and edit/delete the owner's pin. Java transport tests do not prove that hosted database or Storage policies have been deployed correctly.
