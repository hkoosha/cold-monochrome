---
name: security-boundaries
description: review a change to permissions, sensitive data flows, or security controls.
metadata:
  category: security
  owner: maintainers
  evidence: .agents/okf/governance/data-security.md
---
# Security boundaries

## Use when

Review a change to permissions, sensitive data flows, or security controls.

## Procedure

1. Map the caller, authority, protected resource, and trust boundary. Confirm approval for changes to controls.
2. Follow sensitive fields through storage, diagnostic output, and public responses. Use synthetic values and allow only intended fields to cross the boundary.
3. Preserve least privilege and enforce checks before data access or mutation. Keep confidential inputs out of reports and examples.

## Verify

Check permitted and denied operations with isolated fixtures. Verify that denial does not change state or reveal private fields.

Evidence: [data security](../../okf/governance/data-security.md).
