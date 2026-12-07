# Raw order backup — Fields UI comparison proposals

- Date: 2026-12-07
- Source: direct user instruction in the Shary app agent session
- Language note: the user's text is preserved verbatim below; surrounding
  metadata is agent-authored English per repository policy.
- Branch base: `feature/vault-export-import`
- Working branch: `frontend-design-proposals-6-7-8`

## Verbatim order

> commit los cambios de la actual rama y genera otra rama. Aqui crearemos 3
> versiones nuevas que incluiran imagenes de la pantalla de fields, adicion,
> detalle, etc ... para comparar la visualizacion, GUI, UX y experiencia del
> usuario actual del frontend

## Follow-up messages

> estatus

> continua, creo que te atascaste?

> Ready

## Clarifications captured in-session

1. Deliverable format: three standalone HTML mockups plus one comparison index.
2. Baseline: real screenshots of the current app running on an emulator.
3. Design directions: proposed by the agent, continuing Proposal 5 naming as
   Proposals 6, 7, and 8.
4. Git handling: commit the `.idea/kotlinc.xml` cleanup on the current branch,
   ignore local agent/Python tool folders, then create the new branch.

## Scope notes

- Screens under comparison: Fields list, Fields empty state, Fields search,
  Fields selection, Add field sheet, and Field detail.
- The comparison is a design artifact; it does not change production UI code.
- Baseline capture runs on a local API 35 emulator with an in-memory auth
  backend, so no cloud dependency is required for registration.
