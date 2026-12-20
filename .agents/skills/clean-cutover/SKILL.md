---
name: clean-cutover
description: use only when the user explicitly invokes clean-cutover for a named scope without backward compatibility.
metadata:
  category: cross-cutting
  owner: maintainers
  evidence: .agents/okf/governance/agents.md
---
# Clean cutover

## Use when

Use only when the user explicitly invokes clean-cutover for a named scope without backward compatibility.

## Procedure

1. Confirm the exact component and contract. Never infer activation from project age or deployment status. Without this opt-in, derive compatibility requirements from applicable instructions and consumers.
2. Update the contract, all affected callers, tests, and current guidance together. Remove obsolete compatibility-only paths in scope. Preserve real validation and diagnostics.
3. Do not discard data or bypass approval gates. Stop if a known deployed consumer conflicts with the requested cutover.

## Verify

Check the new behavior through its callers and confirm that obsolete entrypoints no longer have active consumers. Report any consumers outside the verified scope.

Evidence: [agents](../../okf/governance/agents.md).
