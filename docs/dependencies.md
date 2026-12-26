# Dependency updates

The [Dependencies workflow](../.github/workflows/dependencies.yml) runs daily
at 05:23 UTC and can also be started from GitHub Actions on `main`. Its two
jobs run independently. A read-only job runs `make security` against the
current runtime image and JARs. Renovate checks for stable releases and opens
pull requests. The scan can catch a newly disclosed vulnerability even when
there is no version change. Changes to this workflow, the Renovate configuration
or the checksum helper also trigger Renovate on `main`. CI covers the scan
on those pushes.

| What changes | How updates are found |
| --- | --- |
| Scala, libraries and test dependencies | [Renovate](../.github/renovate.json) reads the directives in `project.scala`. Java coordinates use the artifact name as written. Scala `::` dependencies use the `_3` suffix. WartRemover's `:::` requires the full compiler version. |
| Scala CLI | Renovate updates the Maven Central URL in `Dockerfile`. A [fixed helper](../.github/refresh-scala-cli.sh) hashes the new JAR without executing it. |
| Build and runtime images | Renovate tracks the Temurin tags and digests together. Keep the JDK and JRE on matching UBI Minimal releases. |
| Developer tools | Renovate tracks Scalafmt, Scalafix and the pinned Trivy and Renovate images. |
| Actions referenced by workflows | [Dependabot](../.github/dependabot.yml) checks daily. This keeps workflow editing outside Renovate's permissions. |

Run `make renovate-check` after changing the rules. When introducing a new
directive or pin format, verify that Renovate discovers it. A valid configuration
can still miss an unfamiliar format.

## GitHub permissions

Renovate runs only on `main` in `dmyur/anthill`. It uses the job's temporary
`GITHUB_TOKEN` with write access to contents and pull requests. The repository
must allow GitHub Actions to create pull requests under **Settings → Actions →
General → Workflow permissions**. The GitHub setting also covers approvals.
This workflow never approves or merges a PR.

GitHub may hold CI for a PR created or updated with `GITHUB_TOKEN`. Inspect
the proposed changes before selecting **Approve workflows to run**. This
starts validation and leaves the merge decision open.

## Review and merge

Review each update with Codex during a working session. No bot merges updates
automatically.

1. Check the PR author, base branch and latest commit. Inspect the complete
   diff, including workflow permissions, checksums and unrelated file changes.
2. Read upstream release notes and security advisories. Check compatibility
   with Scala, the JVM and related dependencies. For compiler changes, verify
   that WartRemover is published for the new version. For image or action
   changes, confirm the digest or commit against the upstream release.
3. Confirm **Anthill checks** passed for the reviewed revision. This covers
   `make check security`, including the HTTP smoke test and Trivy. If the
   branch changes, review the new diff and wait for fresh results.
4. If the change is safe, squash it into one commit on `main`. Use a title
   such as `Upgrade Cats Effect from 3.7.1 to 3.7.2`. Explain any security
   fix or compatibility change in the body. Delete the merged branch.

Leave failed checks, breaking changes and unresolved security questions open
for discussion. Keep the existing pins until the update passes review.
