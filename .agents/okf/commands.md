---
type: guidance
title: "Command catalog"
description: "choose supported commands by scope, prerequisites, and side effects."
---
# Command catalog

## Rust project checks

Prefer the target project's documented wrapper, toolchain and feature selection. When it uses Cargo directly, run from the directory containing the relevant `Cargo.toml`. These are examples, not claims about an installed workspace. Substitute actual package, target and test names. Omit `-p <package>` when checking a single package outside a workspace.

| Purpose | Example | What to confirm |
| --- | --- | --- |
| Locate the owner | `cargo metadata --no-deps --format-version 1` | Package names, workspace members and targets |
| Check a package | `cargo check -p <package>` | The affected code compiles with the selected features; no tests run |
| Exercise one library case | `cargo test -p <package> --lib <module::test> -- --exact` | The fully qualified test name ran, not zero matching tests |
| Exercise an integration target | `cargo test -p <package> --test <target>` | The target consumes the public interface |
| Check formatting | `cargo fmt -p <package> -- --check` | Formatting is checked without rewriting files |

Cargo may fetch dependencies, update the lockfile, write build output, and execute build scripts or procedural macros. Review inputs before running commands. Respect lockfile policy and check affected feature combinations separately when they are mutually exclusive. Use the project's lint settings rather than inventing a new warning policy.

## Framework checks

These commands check the agent framework, not the host project's Rust code. From `.agents/`, run `./skillator.sh` or `./skillator.sh --ekran` for full validation. The launcher builds the local `skillator` executable when it is missing or older than the script. Cached invocations need neither Cargo nor network access.

Pass `--root DIR` or `--root=DIR` once, anywhere before or after the command. Paths are relative to the caller. For example, `./skillator.sh --root okf review` and `./skillator.sh review --root=okf` are equivalent. Without a root the script selects the appropriate directory beside itself. Direct executable invocations default to the current directory. Validation always uses the executable beside the launcher, never one from a validation target.

| Purpose | Command | Root and coverage |
| --- | --- | --- |
| Check the complete installation | `./skillator.sh` | Host directory containing both trees; runs all three checks |
| Check standalone OKF | `./skillator.sh validate-okf` | Bundle directory; YAML mappings and reserved files |
| Review knowledge | `./skillator.sh review` | Concept ID, status, derived trust, freshness, and replacement |
| Check native Agent Skills | `./skillator.sh validate-skills` | Skills directory; native layout and metadata |
| Lint this framework | `./skillator.sh lint-framework` | Navigation, local targets, routing, and skill agreement |

### Local release build

Run `./skillator.sh --optimize` to force a fresh build without running validation. The default output is `.agents/skillator`; `--root` selects a different existing output directory for this command only. Nothing is installed globally.

Building requires Rust 1.88 or newer, Cargo, and a native linker. The script writes its embedded Rust source, manifest and lockfile into a `mktemp -d` workspace and runs `cargo build --locked --release`. Cargo may download missing crates into its normal cache. The script cleans up the workspace and atomically replaces the executable only after a successful build.

The release profile uses fat LTO, a single code generation unit and the build CPU's instruction set. The binary is Git-ignored. Rebuild on each target machine.

Use the [maintenance guide](maintenance.md) to interpret trust and freshness. Passing a structural check is not verification of a claim.

## Recording project checks

Inspect the owning component's task definitions, build scripts, and automation before selecting a command. Prefer an existing wrapper over reconstructing its underlying steps. If there is no supported check, report the gap rather than substituting framework validation.

Record each confirmed entry with its purpose, working directory, exact invocation, prerequisites, allowed arguments, effects, and [evidence for its definition](maintenance.md). Distinguish local checks from commands that write tracked output, access the network, change data, or publish artifacts. A catalog entry is not [approval](governance/agents.md).

If implementation and documentation disagree, explain the discrepancy and inspect the actual entrypoint before running it. Never include secret values in command examples or reports.
