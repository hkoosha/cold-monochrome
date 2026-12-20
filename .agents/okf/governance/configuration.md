---
type: governance
title: "Configuration"
description: "apply when changing defaults, environment overrides, or feature settings."
---
# Configuration

Edit the owning source, not rendered output. Determine precedence, including the difference between an absent, empty, and explicitly disabled value. Keep settings consistent across intended targets and preserve intentional exceptions. Keep actual secrets out of tracked configuration.

Compare effective values for the intended target and an unaffected target using safe fixtures. A change to a shared default can affect every target even if only one environment is mentioned.
