---
type: governance
title: "Automation"
description: "apply to build scripts, scheduled tasks, and continuous integration."
---
# Automation

Treat incoming contributions and event data as untrusted. Keep permissions minimal and separate untrusted verification from privileged operations. Retain required checks, protected environments, approval gates, and approved dependency pinning.

Keep reusable behavior in locally testable entrypoints where supported. Check triggers, filters, conditions, and failure propagation. A syntactically valid workflow can still skip a required check or run a privileged step on the wrong input.
