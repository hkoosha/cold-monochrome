---
type: skill
title: "Security boundaries"
description: "review a change to permissions, sensitive data flows, or security controls."
tags:
  - procedure
  - security
sources:
  - resource: /governance/data-security.md
x-agent-activation: task
---
# Security boundaries

Review a change to permissions, sensitive data flows, or security controls. Use only when this trigger matches the task.

## Expected result

Check permitted and denied operations with isolated fixtures. Verify that denial does not change state or reveal private fields.

## Boundaries

Apply [data security](../governance/data-security.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `security-boundaries`.
