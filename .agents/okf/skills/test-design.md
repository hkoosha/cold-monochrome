---
type: skill
title: "Test design"
description: "add or revise tests for observable behavior and boundary cases."
tags:
  - procedure
  - testing
sources:
  - resource: /governance/testing.md
x-agent-activation: task
---
# Test design

Add or revise tests for observable behavior and boundary cases. Use only when this trigger matches the task.

## Expected result

Run the focused test in isolation. Check that it would fail for the defect it claims to catch and leaves no shared state behind.

## Boundaries

Apply [testing](../governance/testing.md) and the [skill selection rules](../composability.md). The native Agent Skill is named `test-design`.
