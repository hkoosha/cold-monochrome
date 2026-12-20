---
type: skill
title: "Focused validation"
description: "select checks for an affected component and report their actual coverage."
tags:
  - procedure
  - testing
sources:
  - resource: /governance/testing.md
x-agent-activation: task
---
# Focused validation

Select checks for an affected component and report their actual coverage. Use only when this trigger matches the task.

## Expected result

Confirm that the intended cases ran, not just that the process exited successfully. Report commands, results, and remaining gaps.

## Boundaries

Apply [testing](../governance/testing.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `focused-validation`.
