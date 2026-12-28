# Tallyho

A score keeper for Android, for board and card games with 2 to 12 players. Each player gets a card with their total,
big **+1** / **−1** buttons and a keypad for any amount. Quick taps are grouped into one history entry; **Undo**
takes back the last change and **History** lets you delete any one.

- Optional target score: Tallyho calls the winner when someone reaches it.
- **Lowest score wins** for golf, Hearts and the like.
- The leader wears a crown; ties share a place.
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

- `app/src/main/java/io/github/jpsutton/tallyho/game/`: the scoring model, with no Android dependencies (`Match`,
  `MatchCodec`). JVM unit tests are in `app/src/test`.
- `.../ui/`: Jetpack Compose screens and the `TallyViewModel`; `.../data/Store.kt`: the saved match and last table.
- `packaging/fdroid/`: F-Droid metadata and icon. `scripts/ci/`: release scripts.

## Branches and releases

Changes go feature branch -> pull request into `staging` (static checks only, no build) -> pull request
`staging` -> `release`. The `release` pull request runs the tests, lint and release build (`build.yml`). Merge it with
"Create a merge commit" after bumping `VERSION_NAME` in `gradle.properties`; `release.yml` then signs that build's
APK without rebuilding, tags `v<version>`, creates a GitHub release and updates the F-Droid repository on the
`gh-pages` branch.

### Release keys

`release.yml` needs these repository secrets (base64 PKCS12 keystores and their passwords):

- `TALLYHO_APK_KEYSTORE`, `TALLYHO_APK_KEYSTORE_PASS`: signs the APK. Android refuses an update signed by a
  different key, so this key must never change or be lost.
- `TALLYHO_FDROID_KEYSTORE`, `TALLYHO_FDROID_KEYSTORE_PASS`: signs the F-Droid index; its fingerprint is what
  clients pin. Alias `tallyho-fdroid`.

## License

MIT, see [LICENSE](LICENSE).
