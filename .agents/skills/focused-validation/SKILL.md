---
name: focused-validation
description: select checks for an affected component and report their actual coverage.
metadata:
  category: testing
  owner: maintainers
  evidence: .agents/okf/governance/testing.md
---
# Focused validation

## Use when

Select checks for an affected component and report their actual coverage.

## Procedure

1. Map each changed behavior to the nearest check and affected callers. For knowledge changes, include the framework validator and inspect the route from the index.
2. Look up the working directory, toolchain, and side effects in the [command catalog](../../okf/commands.md). For Rust, confirm the Cargo package, test target, enabled features and test filter. Check the reported case count: a filter matching no tests can still exit successfully.
3. Run the narrow checks first. Broaden only for uncovered risks. Separate environment failures from observed behavior and state which checks could not run.

## Verify

Confirm that the intended cases ran, not just that the process exited successfully. Report commands, results, and remaining gaps.

Evidence: [testing](../../okf/governance/testing.md).
