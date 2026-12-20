---
name: implementation
description: change executable behavior while preserving domain rules and failure handling.
metadata:
  category: development
  owner: maintainers
  evidence: .agents/okf/governance/errors.md
---
# Implementation invariants

## Use when

Change executable behavior while preserving domain rules and failure handling.

## Procedure

1. Describe the observable result, allowed inputs, and invariants. Identify which layer owns validation, time, state changes, and side effects.
2. Follow an existing local implementation for the same kind of operation. Keep external representations at the boundary. Make the invalid path explicit before performing irreversible work.
3. In Rust, follow the crate's ownership and error conventions. Borrow when the caller retains ownership, move when the callee needs it, and avoid cloning merely to satisfy the borrow checker. Express expected failures through the established result type. Preserve the invariants of any affected unsafe code.
4. Update affected callers together. Keep the original cause available for safe diagnostics without exposing private details.

## Verify

Exercise the ordinary path and a rejected input. For stateful work, verify the resulting state and which side effects must not occur.

Evidence: [errors](../../okf/governance/errors.md).
