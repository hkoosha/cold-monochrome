---
type: governance
title: "Agent contract"
description: "apply to every task, including investigation and documentation."
---
# Agent contract

Work within the requested scope. Distinguish questions from authorization to implement. Keep unrelated work intact and ground decisions in current files. If evidence contradicts a mandatory rule, explain the conflict and obtain a decision rather than silently ignoring the rule.

## Approval boundaries

- Obtain explicit human approval for changes to security controls, critical domain rules, dependencies, automation, and deployment behavior. Name the affected component and expected impact. An explicit request covering that exact change counts; access to a tool does not.
- Committing, pushing, publishing, and deploying require explicit instructions for those actions. Implementing a change does not include releasing it.
- Before a destructive action, identify the target, environment, data at risk, and recovery plan. Obtain separate approval for that action. Never reset unrelated work.
- Ask before starting a virtual display or framebuffer (Xvfb, a headless Weston, Cage or Sway) or launching an IDE in one to test changes. These runs are resource-heavy. Each run needs its own approval, and the display and IDE are stopped as soon as the check ends.

Pause only the affected work when a decision is missing. Report changes, checks and results, remaining risks, and any unverified assumptions. See [validation](testing.md).
