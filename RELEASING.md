# Releasing

Publishing is done by the [Publish](.github/workflows/publish.yml) workflow. Nothing is published from a local machine.

## Snapshots

Every push to `main` publishes the version in `gradle.properties` (`VERSION_NAME`, which must end in `-SNAPSHOT`) to the Maven Central snapshot repository. To try a snapshot in an app, add the repository and depend on the snapshot version:

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        mavenCentral()
        maven("https://central.sonatype.com/repository/maven-snapshots/")
    }
}
```

```kotlin
// build.gradle.kts
dependencies {
    implementation("io.github.peredaniel:mathexpression:1.0.0-SNAPSHOT")
}
```

Snapshots are not validated by Maven Central and are deleted after about 90 days.

## Releases

A release on Maven Central is permanent: it can't be deleted, replaced or changed. Try the snapshot first.

1. **Prepare the release in a pull request:**
   * In `CHANGELOG.md`, change the heading `### 1.2.3 (unreleased)` to exactly `### 1.2.3`. The workflow uses that section as the release notes, and refuses to release without it.
   * Update the version in the README's installation instructions.
2. **Merge it, then tag the merge commit on `main` and push the tag:**
   ```
   git switch main && git pull
   git tag v1.2.3
   git push origin v1.2.3
   ```
   The workflow checks that the tag has the form `v1.2.3`, points at a commit on `main`, and has a changelog section. Then it runs the tests and checks, publishes and releases version `1.2.3` to Maven Central, and creates the GitHub release. The version comes from the tag, so `gradle.properties` doesn't need to change for the release itself.
3. **Start the next version:** in a pull request, set `VERSION_NAME` in `gradle.properties` to the next version, such as `1.2.4-SNAPSHOT` or `1.3.0-SNAPSHOT`, and add a `### 1.3.0 (unreleased)` section to the top of `CHANGELOG.md`.

A release can take a while to appear on [central.sonatype.com](https://central.sonatype.com) and longer to show up in search.

If the workflow fails before the "Publish and release" step, nothing was published: fix the problem, then delete and push the tag again. If it fails during that step, check the deployment's status on [central.sonatype.com/publishing/deployments](https://central.sonatype.com/publishing/deployments) before trying again.

## Credentials

The workflow uses four repository secrets:

| Secret | What it is |
|:--|:--|
| `MAVEN_CENTRAL_USERNAME`, `MAVEN_CENTRAL_PASSWORD` | A Central Portal user token, generated at [central.sonatype.com/usertoken](https://central.sonatype.com/usertoken). |
| `SIGNING_KEY` | The ASCII-armored private GPG key that signs releases (`gpg --export-secret-keys --armor <KEY_ID>`). |
| `SIGNING_KEY_PASSWORD` | The key's passphrase. |

**When the user token expires**, publishing fails with an authentication error. Generate a new token and replace both `MAVEN_CENTRAL_*` secrets.

**Before the signing key expires**, extend it, send the public key to the keyserver again, and replace `SIGNING_KEY` with the re-exported key, which carries the new expiry date. The key ID and passphrase stay the same:

```
gpg --quick-set-expire <KEY_FINGERPRINT> 2y
gpg --keyserver keyserver.ubuntu.com --send-keys <KEY_ID>
gpg --export-secret-keys --armor <KEY_ID> | gh secret set SIGNING_KEY
```
