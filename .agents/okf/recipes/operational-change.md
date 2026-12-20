---
type: recipe
title: "Configuration and automation"
description: "review effective settings and job selection before any operational action."
x-agent-use-when: "change settings, build workflows, delivery inputs, or automation."
x-agent-persona: personas/maintainer
x-agent-domains:
  - domains/project
x-agent-skills:
  - skills/focused-validation
x-agent-optional-skills:
  - skills/configuration-change
  - skills/automation-change
  - skills/security-boundaries
  - skills/test-design
---
# Configuration and automation

1. Identify the target and owning inputs. Read the [configuration](../governance/configuration.md), [automation](../governance/automation.md), and [delivery](../governance/delivery.md) policies that match. Obtain required approval before editing.
2. For settings, identify precedence and compare effective values. For automation, trace affected triggers, permissions, and gates. For delivery, check what artifact the target would receive.
3. Change the defining inputs. Check that other targets retain their intended behavior and no sensitive values appear in the output.
4. Use the [catalog](../commands.md) for a local render, parser check, or safe workflow test. Report remote steps not exercised. Do not publish or deploy as part of local verification.

## Related concepts

- Role: [Maintainer](../personas/maintainer.md).
- Domains: [Project boundaries](../domains/project.md).
- Core procedure: [Focused validation](../skills/focused-validation.md).
- Conditional procedures: [Configuration changes](../skills/configuration-change.md), [Automation changes](../skills/automation-change.md), [Security boundaries](../skills/security-boundaries.md), [Test design](../skills/test-design.md).
