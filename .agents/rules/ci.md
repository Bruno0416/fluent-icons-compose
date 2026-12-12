# Local-first CI

- `scripts/preflight.sh` is the gate. It runs exactly what `.github/workflows/ci.yml` runs (the
  workflow calls the same script with `static` / `android`). Run it before handing over any commit.
- GitHub Actions are disabled at repository level and `CI_ENABLED=false`. Jobs are gated by
  `if: vars.CI_ENABLED == 'true'`; a skipped job is never evidence of anything.
- No experimental pushes to "see what CI says". A CI failure is reproduced and fixed locally first.
- Workflow rules (checked by `scripts/check_workflows.py`): every job gated and with
  `timeout-minutes`, top-level `permissions: contents: read`, a `concurrency` group, every action
  pinned to a full commit SHA with the version in a comment, no publication to any registry,
  GitHub releases only as drafts.
- Re-enabling Actions follows [docs/reenable-ci.md](../../docs/reenable-ci.md) step by step.
