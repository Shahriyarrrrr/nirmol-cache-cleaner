# Nirmol

A storage cleaner for Android that tells you the truth about what it can and cannot do.

Kotlin · Jetpack Compose · Material 3 · minSdk 26 · no third-party libraries, no network, no analytics.

---

## Open it

Android Studio → **Open** → select this folder → let Gradle sync → Run.

Nothing to configure. `applicationId` is `com.shahriyar.nirmol`; change it in
`app/build.gradle.kts` and `namespace` together if you want your own.

---

## The permission reality

This is the part every cache cleaner on the Play Store lies about.

| What | Can a normal app do it? | Why |
|---|---|---|
| Clear its own cache | **Yes** | `context.cacheDir` belongs to you |
| Clear another app's cache | **No** | `CLEAR_APP_CACHE` is `signature\|privileged` since API 23 |
| Read another app's cache size | **Yes, with Usage access** | `StorageStatsManager.queryStatsForPackage` |
| Delete junk in shared storage | **Yes, with files access** | `MANAGE_EXTERNAL_STORAGE` on 11+ |
| Reach `/Android/data/*/cache` | **No on Android 11+** | Blocked even for `MANAGE_EXTERNAL_STORAGE` holders |

So Nirmol runs two engines.

**Delete engine** — junk it is genuinely allowed to remove:
`.tmp` `.temp` `.part` `.crdownload` `~`, `.log` `.stacktrace` `.anr` `.dmp`,
`.thumbdata*` and `.thumbnails/` `cache/` folders in shared storage, empty
directories, top-level folders named after packages that are no longer
installed, stray `.apk` files, and its own cache.

**Report engine** — every installed app's cache size, biggest first, each row a
one-tap deep link into that app's storage page where the system's own Clear
cache button lives.

---

## Safety rules baked in

- `/Android/data` and `/Android/obb` are never walked or deleted.
- `.apk` files and uninstalled-app leftovers start **unchecked** — they are the
  two buckets where a user might actually want to keep something.
- Every bucket expands to a per-file list; any single file can be excluded.
- Freed bytes are measured from what actually deleted, not from what was
  selected, so the final number is real.
- Walk depth is capped and every loop honours coroutine cancellation, so
  "Stop scan" stops immediately.

---

## Structure

```
core/     JunkScanner, AppCacheScanner, Cleaner, StorageInfo, Permissions
vm/       CleanerViewModel — one UiState, five phases
ui/       theme, components (StorageDial, Cards), screens (Home/Scan/Result/Cleaning/Done)
```

## Play Store note

`MANAGE_EXTERNAL_STORAGE` and `QUERY_ALL_PACKAGES` both need a declared use case
and manual review. For personal sideloading, ignore this. To publish, either
fight for the declaration or drop to SAF-scoped cleaning and lose most buckets.
