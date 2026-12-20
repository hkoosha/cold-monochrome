---
type: guidance
title: "Knowledge maintenance"
description: "record evidence and keep guidance current without inventing verification history."
tags:
  - provenance
  - review
  - lifecycle
sources:
  - {"resource":"https://github.com/open-knowledge-format/open-knowledge-format/blob/527e81aff55992be21507e97004286789126f88c/SPEC.md","title":"Open Knowledge Format 0.3"}
---
# Knowledge maintenance

Start with the [setup recipe](recipes/project-setup.md). Use these rules whenever a command, owner, behavior, or policy changes. Preserve unknown metadata and any root index frontmatter when editing. Keep a concept's identity stable: the ID of [project boundaries](domains/project.md) is `domains/project`, not a separate YAML key.

## Evidence and review

- Cite actual inputs in `sources`. Each entry needs a `resource`: a bundle path, an absolute URL, or a plain-language description of the source population. Use `/` for the bundle root; other paths resolve from the current file. Encode spaces in paths. Do not link to local files outside this tree. For private project files, describe the scope in words and put safe project-relative locations in code spans in the body. Do not copy private data.
- For a claim-specific source, assign the source a short `id` and use that label for a Markdown footnote. Record source authorship or modification times only when known.
- Use `generated.by` for the actual author and `generated.at` for the last meaningful content change, not a whitespace fix. Use a tool/version or an actor such as `human:<id>`, `team:<id>`, or `process:<id>`. Only an identifiable person may use the human scheme.
- Append a `verified` event with `by` and `at` only after checking the claim against its evidence. A parser pass is not a factual review. Retain older events as history. Only events at or after the last meaningful change count; without generation metadata, all complete events count. A current human review outranks machine confirmation. Neither is approval to act.
- Use quoted RFC 3339 timestamps with offsets, or calendar dates for midnight UTC. Leave unknown facts out. Never carry a prior review forward as current after a rewrite.

## Currency and retirement

Use `status: draft` for unfinished guidance. Absent status means stable. Unknown states are not stable. Set `stale_after` only for an agreed review time. At or after that instant, recheck the evidence; the claim is not automatically false. A malformed date is not fresh.

For a move, keep a short page at the old ID with `status: deprecated`, set `superseded_by` to the replacement path, and link the replacement in the text. Update active routes and indexes. Review inbound references before removing anything. For a change history, group entries under newest-first date headings in `log.md` without frontmatter.

## Verification loop

Run the [review report and checks](commands.md). Investigate stale, unverified, or conflicting claims with the relevant owner. Update the source, not just the review date. If evidence is missing, mark uncertainty and keep [approval requirements](governance/agents.md) intact.
