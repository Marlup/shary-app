# Raw order backup — full-app design extension

- Date: 2026-12-07
- Source: direct user instruction in the Shary app agent session
- Language note: the user's text is preserved verbatim; surrounding metadata is
  agent-authored English per repository policy.
- Branch: `feature/full-app-designs` (from `frontend-design-proposals-6-7-8`)

## Verbatim order

> Hemos creado las 3 versions alternativas para el frontend. El alcance fue
> enfocado a las pantallas de Fields. Extiende el trabajo para cubrir todas las
> pantallas de la app y para cada versión. El objetivo es completar los diseños
> para más tarde comenzar con la replicación en Android/Kotlin y los paquetes
> mencionados que tenemos instalados

## Decisions taken

1. Keep the three directions (Ledger, Canvas, Console) and extend each with a
   second twelve-screen page rather than mixing unrelated screens into the
   Fields deep dive.
2. Cover the same screen set for every direction so the comparison remains
   about design language, not scope.
3. Include authentication, contacts, requests, review and delivery, settings,
   connectors, and the matching/cloud-inbox dialogs.
4. Reuse the existing proposal styles by extracting them into
   `assets/ledger.css`, `assets/canvas.css`, and `assets/console.css`, shared by
   each direction's two pages.
5. Do not add new UI libraries. The implementation target remains the installed
   Material 3 1.5, Material 3 Adaptive 1.3, Kotlin 2.4.21, and Compose 1.13.1
   stack.
