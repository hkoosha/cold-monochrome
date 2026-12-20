---
type: governance
title: "Errors and diagnostics"
description: "apply to validation, public errors, retries, and logging."
---
# Errors and diagnostics

Keep expected input failures distinct from internal failures. Preserve the original cause for authorized diagnostics while returning only documented, safe error fields. Do not forward raw exceptions, queries, paths, or third-party response bodies to users.

Retry only failures known to be transient, with a bound and a safe repeat operation. Surface an uncertain result rather than silently treating it as success. Check both the outward error and the absence of sensitive output under the [data policy](data-security.md).
