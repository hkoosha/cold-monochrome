---
name: automation-change
description: modify task runners, verification workflows, or release automation.
metadata:
  category: operations
  owner: maintainers
  evidence: .agents/okf/governance/automation.md
---
# Automation changes

## Use when

Modify task runners, verification workflows, or release automation.

## Procedure

1. Trace the trigger through filters, dependencies, permissions, and effects. Identify which inputs come from untrusted sources.
2. Confirm the approved scope. Keep reusable behavior in the existing tested entrypoint and preserve protected steps and environment boundaries.
3. Compare the job selection and permission model for ordinary changes, excluded changes, and releases. Ensure a failed prerequisite cannot cause promotion.

## Verify

Run supported local syntax and behavior checks using safe inputs. Report any remote or privileged steps not run. Do not trigger a release to test routing.

Evidence: [automation](../../okf/governance/automation.md).
