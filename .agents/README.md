# Stablecoin agent skill tree

Skills live under `skills/`. OKF personas, domains, recipes, and governance start at `okf/index.md`.

Validate local changes from this directory before opening a PR:

```sh
mise exec -- go run ./cmd/skill-tree validate --root .
```

The PR workflow runs the shared validator for `.agents/**` changes.
