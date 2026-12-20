---
type: recipe
title: "Project setup"
description: "adapt the knowledge tree to a project using checked-in evidence."
x-agent-use-when: "install the framework or bring its ownership map, policies, or command catalog up to date."
x-agent-persona: personas/maintainer
x-agent-domains:
  - domains/project
x-agent-skills:
  - skills/focused-validation
x-agent-optional-skills:
  - skills/skill-template
---
# Project setup

1. Read the [maintenance guide](../maintenance.md) and existing project instructions. Preserve local rules. Identify the people who can confirm mandatory approvals and compare the [agent contract](../governance/agents.md) with those requirements.
2. Locate the Cargo manifest for one real task. Check whether the package inherits workspace settings. Record the selected toolchain, package, targets and required features only where supported by the project files. Follow it from its entrypoint through the implementation to an observable result. Record the authoritative inputs, consumers, and review ownership in [project boundaries](../domains/project.md). Record evidence using the source conventions and flag unresolved ownership.
3. Inspect the project's actual task definitions. Add a safe, focused check to the [catalog](../commands.md), including the working directory, prerequisites, effects, and source. Run it if safe and available; identify unverified entries.
4. Add domain pages, policies, or procedures only where the default routes leave a real gap. Register additions in the appropriate indexes. Do not copy credentials or machine-local paths into the guide.
5. Walk the example task from [the bundle index](../index.md) without relying on prior context. Check that its owner, approvals, skill selection, and validation are clear. Run framework validation and report any missing evidence.

## Keep the map current

When a component moves, a command changes, or a policy is revised, revisit the pages that cite it. Check the affected consumers, edit the defining page and its index together, and mark unresolved claims as drafts. Follow [evidence and review rules](../maintenance.md) for meaningful edits, stale claims, and replacements. Re-run the relevant [checks](../commands.md) and walk the updated route.

## Related concepts

- Role: [Maintainer](../personas/maintainer.md).
- Domains: [Project boundaries](../domains/project.md).
- Core procedure: [Focused validation](../skills/focused-validation.md).
- Conditional procedures: [Author a skill](../skills/skill-template.md).
