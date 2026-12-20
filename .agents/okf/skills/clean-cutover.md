---
type: skill
title: "Clean cutover"
description: "use only when the user explicitly invokes clean-cutover for a named scope without backward compatibility."
tags:
  - procedure
  - cross-cutting
sources:
  - resource: /governance/agents.md
x-agent-activation: explicit
---
# Clean cutover

Use only when the user explicitly invokes clean-cutover for a named scope without backward compatibility. Never infer this mode from task context.

## Expected result

Check the new behavior through its callers and confirm that obsolete entrypoints no longer have active consumers. Report any consumers outside the verified scope.

## Boundaries

Apply [agents](../governance/agents.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `clean-cutover`.
