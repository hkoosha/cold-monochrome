---
type: recipe
title: "General change"
description: "deliver an implementation, contract, or documentation change in the owning component."
x-agent-use-when: "change behavior, interfaces, tests, or documentation without a more specific workflow."
x-agent-persona: personas/maintainer
x-agent-domains:
  - domains/project
x-agent-skills:
  - skills/focused-validation
x-agent-optional-skills:
  - skills/implementation
  - skills/test-design
  - skills/security-boundaries
  - skills/skill-template
---
# General change

1. Describe the requested outcome and identify the [owner](../domains/index.md). Check the [agent contract](../governance/agents.md) and matching policies. For code, review [architecture](../governance/architecture.md) and [errors](../governance/errors.md).
2. Trace the affected path. For an interface, identify consumers and compatibility requirements. For documentation, identify the source of truth and any links to the old behavior.
3. Apply the matching [procedures](../composability.md) and update the smallest coherent set of sources, callers, and checks. If settings or automation change too, include the relevant steps from the [configuration and automation recipe](operational-change.md).
4. Exercise the changed behavior through the nearest consumer or walk the edited documentation route. Use the [catalog](../commands.md). Update [affected knowledge](../maintenance.md) when its evidence changes. Report the outcome, affected paths, and limits.

## Related concepts

- Role: [Maintainer](../personas/maintainer.md).
- Domains: [Project boundaries](../domains/project.md).
- Core procedure: [Focused validation](../skills/focused-validation.md).
- Conditional procedures: [Implementation invariants](../skills/implementation.md), [Test design](../skills/test-design.md), [Security boundaries](../skills/security-boundaries.md), [Author a skill](../skills/skill-template.md).
