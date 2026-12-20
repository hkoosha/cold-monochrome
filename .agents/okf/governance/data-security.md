---
type: governance
title: "Data security"
description: "apply to identities, permissions, sensitive inputs, outputs, and secrets."
---
# Data security

Use the least privilege required. Do not copy credentials, personal records, private payloads, or live data into source, fixtures, prompts, logs, or reports. Use synthetic examples and refer to secret names, never values. Keep secret material in the approved store and out of command arguments and traces.

Validate access at the trust boundary, including negative cases. Preserve scanning, signing, review gates, and audit controls. Stop and follow the project's incident procedure if sensitive data is exposed; do not repeat the value. Changes to controls require [approval](agents.md).
