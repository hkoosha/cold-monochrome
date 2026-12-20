---
type: skill
title: "Implementation invariants"
description: "change executable behavior while preserving domain rules and failure handling."
tags:
  - procedure
  - development
sources:
  - resource: /governance/errors.md
x-agent-activation: task
---
# Implementation invariants

Change executable behavior while preserving domain rules and failure handling. Use only when this trigger matches the task.

## Expected result

Exercise the ordinary path and a rejected input. For stateful work, verify the resulting state and which side effects must not occur.

## Boundaries

Apply [errors](../governance/errors.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `implementation`.
