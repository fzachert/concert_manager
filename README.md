# Concerts (Android)

This is a small Android app scaffold (Kotlin + Jetpack Compose) to manage concerts locally using Room.

Highlights:
- Compose UI with a simple calendar placeholder and list of concerts
- Room database (`concerts.db`) with an entity containing attending flag, venue, genre, bands, platform, ticket link, info link
- Android Auto Backup enabled (databases are included via `res/xml/backup_rules.xml`) so backups are saved to the user's Google account
- Manual export/import (JSON) available from the app menu — use this to create an export file or import a previously exported JSON

How to open and run:
1. Open this folder in Android Studio.
2. Let Gradle sync and install required SDKs.
3. Build and run on an emulator or device (minSdkVersion 23).

Next steps you may want me to implement:
- Full calendar month view with per-day markers
- Edit screen, ticket link handling, and external deep links
- Optional Google Drive sync
