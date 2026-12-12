# Re-enabling GitHub Actions

Actions are disabled at repository level and `CI_ENABLED` is `false`. Follow these steps in order;
do not skip or reorder them. Record the outcome of each step (PASS / FAIL / BLOCKED).

1. **Verify quota.** Check the account's remaining Actions minutes and storage (Settings → Billing
   → Actions). The `android` job takes roughly 10–20 minutes per run; do not continue if the quota
   cannot absorb a few validation runs.
2. **Update dependencies.** Confirm the pinned action SHAs in `.github/workflows/*.yml` are still
   the intended releases (update SHA and version comment together), and that AGP/Kotlin/Compose in
   `gradle/libs.versions.toml` still match the consuming apps. If anything changed, refresh locks
   (`./gradlew resolveAndLockAll --write-locks`) and the API dump if needed, and commit.
3. **Run local preflight.** `scripts/preflight.sh` must print `PREFLIGHT (all): PASS` on the exact
   commit you will validate. Keep the output.
4. **Confirm secrets.** Today the workflows need no secrets (only the automatic `GITHUB_TOKEN`).
   Verify that no secret is configured that a workflow would unexpectedly use, and that the default
   workflow token permission is read-only (Settings → Actions → General → Workflow permissions).
5. **Set `CI_ENABLED=true`.** Settings → Secrets and variables → Actions → Variables.
6. **Enable Actions.** Settings → Actions → General → allow actions; prefer "Allow select actions"
   limited to `actions/*` and `gradle/actions/*`.
7. **Run one controlled validation.** Trigger `CI` once with `workflow_dispatch` on `candidate` (or
   the validated commit). Do not push experimental commits to provoke runs.
8. **Review results.** Both jobs must have run (not skipped) and passed; compare the test counts and
   API check line with the local preflight output; download the `reports-<run id>` artifact and
   check lint and test reports. On failure: disable Actions again or set `CI_ENABLED=false`,
   reproduce and fix locally, then restart at step 3. On the first run, check in particular that
   the runner's Android SDK provides platform 37 (AGP installs it when licences are accepted).
9. **Configure required checks.** Only after a green run: branch protection / rulesets for `main`
   and `candidate` requiring `Static checks (generator, docs, workflows)` and
   `Build, unit tests, lint, API check, dependency locks`; no force pushes, no deletions.
10. **Enable releases.** Only then use the `Release` workflow: first a run with
    `draft_release=false` to inspect the artifact, then with `draft_release=true`. Publishing a
    draft stays a manual owner action; there is no registry publication.

To suspend CI again: set `CI_ENABLED=false` first (jobs skip immediately), then disable Actions.
