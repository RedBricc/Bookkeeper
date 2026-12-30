---
name: migrations-and-refactors
description: Plan or carry out a migration or large refactor when multiple callers, stored data, or deployed components must move together or in stages.
---

Begin by re-examining everything in scope, including pinned versions, libraries in use, and the implementation decisions behind the current behavior.
Give priority to anything deprecated, unused, or suspected to be either.

Investigate factual questions before asking the user to decide. Check the repository, upstream sources, or a representative test as appropriate.
If you need IntelliJ MCP to trace usage or SSH to inspect a running VM, explain what you need to verify and ask the user before accessing it.
If verification is blocked, name the exact fact, the check that would establish it, and what prevents that check.
Bring questions of intent, priorities, and acceptable trade-offs to the user.

Discuss each item with the user, one at a time.
Explain in plain terms what it does today, whether anything still depends on it, and why you recommend keeping, updating, removing, or leaving it out of the migration.
Wait for the user's decision before moving to the next item.

Organize the migration into focused changes, ordered by dependency. Give each change one purpose and keep the edits needed to verify it together.
Prefer a separate commit for each logical change.

After each logical change, prefer running IntelliJ MCP's `lint_files` on the edited files. Address findings caused by the migration as part of that change.
By default, remove or replace deprecated usage in the logical step that touches it, even when the fix spans more than a few lines.
If a concrete constraint warrants deferral, explain it during the discussion of that step and agree on the exception with the user.
If incidental cleanup would touch more than a few lines, recommend a separate cleanup commit.

Use [backend-style](../backend-style/SKILL.md) for backend changes.
