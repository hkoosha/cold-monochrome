---
type: governance
title: "Architecture"
description: "apply when changing Rust code, dependencies, or public interfaces."
---
# Architecture

Keep behavior near the code that owns it. Follow the crate's existing organization and use the narrowest visibility that serves its callers. Keep test-only helpers and dependencies out of shipped code.

Check the relevant `Cargo.toml` before changing dependencies or features. Account for conditional compilation and public re-exports when identifying affected callers.

For changes to a public interface, identify consumers and the applicable compatibility requirements before choosing a rollout. Record new ownership in the [domain map](../domains/index.md).
