# Set up and maintain the framework

## First installation

Copy the hidden `.agents/` directory into the Rust project root. Merge any existing guidance instead of overwriting it. Keep the target project's own `AGENTS.md` and add this routing instruction there:

> Start at [the knowledge index](.agents/okf/index.md). Adopt the maintainer role and follow the agent contract and applicable policies. Select the narrowest matching recipe. For each active `skills/<name>` concept, read `.agents/skills/<name>/SKILL.md`. Never auto-load an explicit-only skill. Use the command catalog and report which checks ran.

The skills and Markdown work without a build step. [skillator.sh](skillator.sh) contains the Rust validator, Cargo manifest, and dependency lockfile. Copy the script, not the machine-specific executable.

1. Read the host instructions and [knowledge index](okf/index.md). Review the [approval rules](okf/governance/agents.md) with the people responsible for the project. Add local requirements; do not discard stricter existing rules.
2. Follow the [setup recipe](okf/recipes/project-setup.md). Start with one real component and one safe check. Use tracked files as evidence. Do not invent a team, path, command, or release process.
3. Walk through a typical task from the project entrypoint. Can a new contributor find the owner, applicable rules, inputs, and verification command without guessing? Correct gaps, then run the [framework checks](okf/commands.md).

## What travels together

The [OKF 0.3 bundle](okf/index.md) is self-contained. Give a reader the `okf/` directory itself, not a parent containing hidden directories. The host adds [native Agent Skills](https://agentskills.io/specification), the entrypoint and Rust checks. Only the host resolves skill IDs to native procedures. The standalone bundle is not an execution environment.

## Adding knowledge

- Follow the [maintenance guide](okf/maintenance.md) for sources, meaningful edits, review events, freshness, moves, and retirement. Keep unknown fields. A concept ID is the case-sensitive path from the bundle root minus `.md`; do not add a separate ID field.
- Put component facts in [domains](okf/domains/index.md), constraints in [governance](okf/governance/index.md), and ordered work in [recipes](okf/recipes/index.md). Link every new page from its index. Use relative Markdown links to other concepts, not to files outside the bundle. Keep nested indexes and logs free of frontmatter.
- For a new workflow, follow the [change recipe](okf/recipes/change.md). Provide `x-agent-use-when`, one `x-agent-persona`, and lists of `x-agent-domains`, `x-agent-skills`, and `x-agent-optional-skills`. Use canonical concept IDs and mirror each relationship with a Markdown link in the body. Preserve unrelated extensions.
- Follow the [skill template](skills/skill-template/SKILL.md) for the executable instructions. Add a matching [skill description](okf/skills/index.md) at `okf/skills/<name>.md` with the same description and `x-agent-activation: task` or `explicit`. Update [composition](okf/composability.md). Register task skills on the [persona](okf/personas/maintainer.md) in `x-agent-compatible-skills` and matching recipes. Keep explicit skills out of automatic routes.

## Checks

Run `./skillator.sh` from this directory to validate the installation. The first invocation builds the Git-ignored `./skillator` executable using Cargo and Rust 1.88 or newer. Later invocations reuse it until the script changes. Use `./skillator.sh --optimize` to force a rebuild. See the [command catalog](okf/commands.md) for details.

The standalone OKF check accepts optional indexes, ordinary untyped Markdown, extensions and unresolved links. The framework lint additionally requires version 0.3, reachable concepts, resolved local links, and matching host skills. These are local rules, not requirements of the [upstream standard](https://github.com/open-knowledge-format/open-knowledge-format/blob/main/SPEC.md). The review report is advisory and never writes verification events.
