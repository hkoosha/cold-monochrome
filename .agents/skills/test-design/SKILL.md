---
name: test-design
description: add or revise tests for observable behavior and boundary cases.
metadata:
  category: testing
  owner: maintainers
  evidence: .agents/okf/governance/testing.md
---
# Test design

## Use when

Add or revise tests for observable behavior and boundary cases.

## Procedure

1. Find the nearest tests for the same public surface and use their fixtures, assertions, and naming conventions.
2. In Rust, use module tests for private behavior and integration tests for the public crate interface. Use existing feature gates and test helpers. Check examples as doctests when they are part of the contract.
3. Select an input that distinguishes the intended result from a plausible defect. Control time, randomness, external services, and shared state only where needed.
4. Assert the observable output or state. Include meaningful failure cases without tying assertions to private call order or implementation details.

## Verify

Run the focused test in isolation. Check that it would fail for the defect it claims to catch and leaves no shared state behind.

Evidence: [testing](../../okf/governance/testing.md).
