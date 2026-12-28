# Tallyho

A score keeper for Android, for board and card games with 2 to 12 players. Score a whole round at once (any points
for every player, positive or negative), or a player at a time with big **+1** / **−1** buttons and a keypad.

- **Rounds**: tap **Score round** and enter everyone's points, e.g. the cards left in hand after a round of
  Shanghai rummy. The **Sheet** shows every round; tap one to fix or delete it.
- **How it ends**: an optional target score and/or number of rounds, and **Lowest score wins** for Shanghai rummy,
  golf, Hearts and the like. Presets fill these in (Shanghai rummy: 7 rounds, lowest wins). Tallyho calls the
  winner when the game ends.
- **Undo** takes back the last change; the leader wears a crown and ties share a place.
- **Rematch** zeroes the scores and keeps the table; the last table is filled in for next time.

The game in progress is saved, and the screen stays on while the board is up. No ads, accounts or network access.

## Install

Tallyho runs on Android 8.0 or newer. The easiest way to install and update it is Tallyho's F-Droid repository,
which works in F-Droid, Droid-ify and Neo Store:

1. On the phone, open [jpsutton.github.io/tallyho/fdroid](https://jpsutton.github.io/tallyho/fdroid/) and tap
   **Add to F-Droid**.
2. Install **Tallyho** from that repository. New releases then show up as regular app updates.

To add the repository by hand, use the address `https://jpsutton.github.io/tallyho/fdroid/repo` and check that its
fingerprint is:

```
E93A6CE6E17BFF7E151DA9FB6B42A480813F0A41931B6B02E12839E61F9D5677
```

You can also download `tallyho-<version>.apk` from the
[Releases page](https://github.com/jpsutton/tallyho/releases/latest) and install it directly. Android asks you to
allow installs from your browser the first time.

## Build

Needs JDK 21 and Android SDK platform 37, or Docker:

```bash
./gradlew test lint assembleRelease
scripts/docker-gradle.sh test lint assembleRelease   # same, in a container; no SDK needed
```

## Layout

- `app/src/main/java/io/github/jpsutton/tallyho/game/`: the scoring model, with no Android dependencies (`Match`:
  players, rounds and how the game ends; `MatchCodec`: its saved form). JVM unit tests are in `app/src/test`.
- `.../ui/`: Jetpack Compose screens and the `TallyViewModel`; `.../data/Store.kt`: the saved match and last table.
- `packaging/fdroid/`: F-Droid metadata and icon. `scripts/ci/`: release scripts.

## Branches and releases

Changes go feature branch -> pull request into `staging` -> pull request `staging` -> `release`. Each release is
built exactly once:

- Pull requests into `staging` run only `checks.yml`: shellcheck, actionlint and branch/version rules, in seconds.
  No Gradle. Pushes to `staging` run nothing.
- Opening the `staging` -> `release` pull request (or marking it ready for review) runs the tests, lint and release
  build (`build.yml`) once. Bump `VERSION_NAME` in `gradle.properties` before opening it.
- Pushing more to `staging` while that pull request is open does not rebuild. Its `build-current` check fails
  instead; build the new head once with `gh workflow run build.yml --ref staging` (or close and reopen the pull
  request), then re-run the check.
- Merge it with "Create a merge commit"; `release.yml` then signs that build's APK without rebuilding, tags
  `v<version>`, creates a GitHub release and updates the F-Droid repository on the `gh-pages` branch.

### Release keys

`release.yml` needs these repository secrets (base64 PKCS12 keystores and their passwords):

- `TALLYHO_APK_KEYSTORE`, `TALLYHO_APK_KEYSTORE_PASS`: signs the APK. Android refuses an update signed by a
  different key, so this key must never change or be lost.
- `TALLYHO_FDROID_KEYSTORE`, `TALLYHO_FDROID_KEYSTORE_PASS`: signs the F-Droid index; its fingerprint is what
  clients pin. Alias `tallyho-fdroid`.

## License

MIT, see [LICENSE](LICENSE).
