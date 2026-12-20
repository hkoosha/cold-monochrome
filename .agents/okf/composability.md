---
type: guidance
title: "Skill composition"
description: "assign one primary procedure to each activity and load only matching guidance."
---
# Skill composition

Start with the [recipe](recipes/index.md) that describes the dominant change. Its `x-agent-skills` cover the core work. Use `x-agent-optional-skills` only when the task crosses the corresponding boundary. A persona's `x-agent-compatible-skills` list is not an instruction to open every file. For a mixed task, apply each procedure once and retain every applicable [policy](governance/index.md).

The [skill descriptions](skills/index.md) are knowledge, not instructions to execute code. A host can match the final segment of a skill concept ID to a native Agent Skill name. A standalone reader needs no access to the host.

## Task triggers

- [Implementation invariants](skills/implementation.md) — change executable behavior while preserving domain rules and failure handling.
- [Test design](skills/test-design.md) — add or revise tests for observable behavior and boundary cases.
- [Focused validation](skills/focused-validation.md) — select checks for an affected component and report their actual coverage.
- [Security boundaries](skills/security-boundaries.md) — review a change to permissions, sensitive data flows, or security controls.
- [Configuration changes](skills/configuration-change.md) — adjust application settings, defaults, or environment-specific inputs.
- [Automation changes](skills/automation-change.md) — modify task runners, verification workflows, or release automation.
- [Author a skill](skills/skill-template.md) — create or revise a reusable agent procedure.

## Explicit opt-in

[Clean cutover](skills/clean-cutover.md) is never selected by a recipe, inferred from a task, or activated by deployment status. Load it only on explicit user invocation for the specified scope. Its absence establishes neither a compatibility promise nor permission to break compatibility.

## Example

For a Rust bug fix, use implementation guidance to correct the behavior and test design to cover the regression. Use focused validation to select the affected Cargo test target. Add configuration guidance only if a setting changes.
