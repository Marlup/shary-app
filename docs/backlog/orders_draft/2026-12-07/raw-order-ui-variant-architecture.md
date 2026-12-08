# Raw order backup — UI variant architecture plan

- Date: 2026-12-07
- Source: direct user instruction in the Shary app agent session
- Language note: the user's text is preserved verbatim; surrounding metadata is
  agent-authored English per repository policy.
- Branch at intake: `feature/full-app-designs`
- Planned epic branch: `feature/ui-variant-architecture`

## Verbatim order

> Ok, let's plan the work by phases. Once written the work in detailed, list the
> current git branches, commit the work and push. Then create a dedicated branch
> for this work

## Preceding context

The user asked whether runtime UI variants could be added without duplicating
business logic or coupling screens, ViewModels, and variants. The reviewed
approach uses a single state/action contract per screen, a presenter/host
boundary, variant layouts, a runtime selector, and architecture guardrails.

The user then set modulability and maintainability as the priority and asked
whether the plan preserves independent management. The plan includes contract,
presenter, host, variant, design-system, dependency-rule, and release-isolation
phases.

## Decisions taken

1. Write the plan under `docs/backlog/works` and back up the raw order under
   `docs/backlog/orders_draft`, then update both indexes.
2. Commit the plan on the current design branch, push the current branch, and
   create `feature/ui-variant-architecture` from it.
3. Treat the current UI as the `BASELINE` variant, alongside Ledger, Canvas, and
   Console.
4. Start with package boundaries and Konsist rules; extract Gradle modules only
   after contracts stabilize.
5. Keep the variant selector debug-only and isolate lab variants from release.
