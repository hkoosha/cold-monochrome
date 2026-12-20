---
type: skill
title: "Automation changes"
description: "modify task runners, verification workflows, or release automation."
tags:
  - procedure
  - operations
sources:
  - resource: /governance/automation.md
x-agent-activation: task
---
# Automation changes

Modify task runners, verification workflows, or release automation. Use only when this trigger matches the task.

## Expected result

Run supported local syntax and behavior checks using safe inputs. Report any remote or privileged steps not run. Do not trigger a release to test routing.

## Boundaries

Apply [automation](../governance/automation.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `automation-change`.
