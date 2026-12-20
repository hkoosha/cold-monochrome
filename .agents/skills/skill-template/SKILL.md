---
name: skill-template
description: create or revise a reusable agent procedure.
metadata:
  category: guidance
  owner: maintainers
  evidence: .agents/okf/domains/project.md
---
# Author a skill

## Use when

Create or revise a reusable agent procedure.

## Procedure

1. Copy this file to a new directory directly below the skills directory. Set the directory and name to the same lowercase kebab-case identifier of at most 64 characters.
2. Replace the description with a precise trigger and outcome. Set the category, owner, and evidence from actual project files. Use only Agent Skills fields at the top level; keep project metadata under metadata.
3. Replace the body with a specific use case, ordered actions, stop conditions, and a check for the observable result. Link the applicable policy instead of duplicating it.
4. Follow the [contribution guide](../../CONTRIBUTING.md) to register the skill and its activation mode.

## Verify

Run the [framework checks](../../okf/commands.md). Walk one matching and one nonmatching task to confirm that the trigger distinguishes them.

Evidence: [project](../../okf/domains/project.md).
