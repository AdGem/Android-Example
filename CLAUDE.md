# CLAUDE.md

Guidance for Claude Code when working in this repository.

## What this is

The public AdGem Android example app (`AdGem/Android-Example`, a **public** repository: everything
committed here is visible to publishers). It is the short version of the integration guide: one
`Application` that initializes the SDK and one `Activity` that sets a player, registers the offer
wall callback and shows the wall from a button.

It consumes the **published** `com.adgem:adgem-android` from Maven Central, never a local build of
`Android-SDK`. Its job is to show what a publisher does with the version they can download today.

The `README.md` is the integration guide publishers read. Its snippets and the app's code must
describe the same SDK version and the same API.

## Local setup

- A JDK 17 or later. CI uses 17 (`microsoft` distribution); locally JDK 21 from Homebrew works.
  No `gradle-daemon-jvm.properties` is checked in, so the daemon runs on whatever `JAVA_HOME` is.
- The Android SDK: `ANDROID_HOME` (`$HOME/Library/Android/sdk`) or a gitignored `local.properties`
  with `sdk.dir`. Android Studio writes the latter the first time it opens the project.
- Pull before starting. `master` moves through Dependabot merges, and a stale checkout shows an
  SDK version and API that are no longer the app's.

## Commands

```bash
./gradlew :app:assembleDebug    # the APK that fastlane sends to Firebase
./gradlew :app:test             # what CI runs first; there are no unit tests today
./gradlew :app:lint            # fails on lint errors, not on warnings; report in app/build/reports/
./gradlew :app:clean :app:build # what CI runs second
```

Verified with JDK 21 and `ANDROID_HOME` set: `:app:test :app:assembleDebug :app:lint` succeeds.
Not verified: running the app on an emulator.

## Layout

- `app/src/main/kotlin/com/adgem/example/ExampleApplication.kt`: `AdGem.initialize` with the
  example's App ID (`APP_ID`).
- `app/src/main/kotlin/com/adgem/example/AdGemActivity.kt`: player metadata, the
  `OfferwallCallback`, the show button and the SDK version footer (read from the SDK's own
  `com.adgem.android.BuildConfig`).
- `app/google-services.json`: the Firebase project used for App Distribution. No Google Services
  plugin is applied; it is not read by the build.

## The SDK version, and what it drags in

The SDK version is the `com.adgem:adgem-android` line in `app/build.gradle.kts`, and nowhere else
in code. The SDK's own requirements set the toolchain: 5.x needs AGP 9.1+ and `compileSdk` 37
because of its `androidx.core` dependency. AGP 9 supplies Kotlin itself, so the
`org.jetbrains.kotlin.android` plugin must not come back.

A major SDK bump is an API migration, not a version change: Dependabot opens the PR, but the app
won't compile until `ExampleApplication`, `AdGemActivity` and every README snippet move to the
new API, with an "Upgrading from" note in the README for each removed call.

## CI and release

- `build.yml`: on every non-draft PR, `:app:test` then `:app:clean :app:build`.
- `lint-pr.yml`: the PR title must be a Conventional Commit with one of `build`, `ci`, `docs`,
  `feat`, `fix`, `refactor`, `test`, `style`, `perf`, `deps`. Merges are squash (merge commits
  are disabled), so the title becomes the commit on `master`.
- `release.yml`: on push to `master`, semantic-release tags the version (no `v` prefix) and
  commits `CHANGELOG.md`. With the default analyzer only `feat`, `fix`, `perf` and breaking
  changes cut a release; `deps`, `build`, `ci` and `docs` do not.
- `fastlane-release-and-distribute.yml`: on a published release, builds the debug APK and sends it
  to the Firebase `qa-testers` group, with the release notes.
- `sync-readme-version.yml`: on push to `master` that touches `app/build.gradle.kts`, rewrites the
  SDK version in the README's Gradle and Maven snippets and pushes the commit itself.
- Dependabot: monthly, `deps(gradle-deps)` and `deps(actions-deps)` prefixes, with a cooldown
  (7 days, 30 for majors).

### Files automation owns: do not hand-edit

- `CHANGELOG.md` and the release tags: semantic-release.
- The version in the README's dependency snippets: `sync-readme-version.yml`. Editing it by hand
  in the same PR as the bump is harmless; the workflow finds nothing to change.

`versionCode` and `versionName` in `app/build.gradle.kts` are not kept in step by anything
committed: the fastlane `release` lane sets them only inside the CI run.

## Secrets

`fastlane/gcp/` is written by CI from `FIREBASE_SERVICE_ACCOUNT` and is gitignored. It exists only
on the CI runner; nothing creates it in a local checkout. Nothing else in the repository needs a
secret to build.

`.claude/settings.json` denies `Read` on `fastlane/gcp/**`, `local.properties` and keystores. Read
it as a guard against an accidental read, not as containment: the allowed `grep`, `rg`, `head` and
`tail` reach those paths without a prompt, and no command-prefix rule covers every way to read a
file. Its `allow` list carries no command that writes a file or deletes a branch, though
`gh api` can still call a mutating GitHub endpoint.
