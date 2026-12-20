---
name: configuration-change
description: adjust application settings, defaults, or environment-specific inputs.
metadata:
  category: operations
  owner: maintainers
  evidence: .agents/okf/governance/configuration.md
---
# Configuration changes

## Use when

Adjust application settings, defaults, or environment-specific inputs.

## Procedure

1. Identify the defining input, overrides, target environments, and precedence. Determine which owner controls promotion.
2. Compare the effective configuration before and after using non-sensitive examples. Keep deployment changes within approved scope.
3. Update the minimum necessary layer. Preserve intentional differences and use secret references rather than values.

## Verify

Validate the rendered or parsed result for the target and an unaffected case. Check absent and explicitly disabled values if their semantics differ.

Evidence: [configuration](../../okf/governance/configuration.md).
