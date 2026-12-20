---
type: domain
title: "Project boundaries"
description: "identify the authoritative inputs, owners, and consumers for a change."
---
# Project boundaries

## Ownership map

Until local components are documented, trace the changed behavior from its entrypoint to the file that defines it. Check ownership declarations, manifests, generated-file headers, and test locations. Distinguish evidence of technical ownership from authority to approve a change.

| Area | Authoritative inputs | Consumers | Verification |
| --- | --- | --- | --- |
| Guidance | [Policies](../governance/index.md), [recipes](../recipes/index.md) | [Maintainer](../personas/maintainer.md) | [Framework checks](../commands.md) |
| Procedure selection | [Composition](../composability.md), [skill descriptions](../skills/index.md) | Agents and contributors | [Focused validation](../skills/focused-validation.md) |

## Rust ownership

Start at the nearest `Cargo.toml`. A workspace may have a virtual root with no package of its own. Identify the owning package, its library or binary target, and the module that defines the behavior. Check workspace inheritance, path dependencies, feature gates and target-specific dependencies before deciding which consumers need verification. Do not infer a package name from its directory name.

Separate generated artifacts from their inputs. If a build script or procedural macro generates the affected code, locate its inputs and inspect its side effects before building. Record safe, focused [Cargo checks](../commands.md) for the target project.

## Recording a project component

Add a row per independently owned area. Record the defining code and its callers as [evidence](../maintenance.md). Link to the relevant catalog entry. For a larger area, link a separate page covering these questions:

- Which inputs are edited by hand? Which outputs must be regenerated?
- Which interfaces, data, or artifacts cross the boundary? How do consumers pick up a change?
- Who reviews behavior, data access, and releases? Which facts still need confirmation?

Follow the [architecture policy](../governance/architecture.md) when ownership overlaps.
