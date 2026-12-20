---
type: skill
title: "Configuration changes"
description: "adjust application settings, defaults, or environment-specific inputs."
tags:
  - procedure
  - operations
sources:
  - resource: /governance/configuration.md
x-agent-activation: task
---
# Configuration changes

Adjust application settings, defaults, or environment-specific inputs. Use only when this trigger matches the task.

## Expected result

Validate the rendered or parsed result for the target and an unaffected case. Check absent and explicitly disabled values if their semantics differ.

## Boundaries

Apply [configuration](../governance/configuration.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `configuration-change`.
