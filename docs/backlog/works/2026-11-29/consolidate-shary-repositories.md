# Consolidate Shary repositories under one project container

Date: 2026-11-29
Status: Applied
Owner: Founder (single-owner project)

## 1. Scope

Place the Android application and the Firebase backend under one project
container in `workspace-repos`, using an existing similar folder when available
instead of creating a duplicate.

## 2. What existed before

- Android repository:
  `C:\Users\marsu\AndroidStudioProjects\sharydemo`
- Backend repository:
  `C:\Users\marsu\workspace-repos\main_work\shary-project\shary-backend`
- Existing project container:
  `C:\Users\marsu\workspace-repos\main_work\shary-project`
  containing `shary-backend`, `shary-frontend`, and `web-widget`.

There was no top-level `C:\Users\marsu\workspace-repos\Shary-project` folder. On
Windows the existing lowercase `shary-project` is the same path as
`Shary-project`, so creating a second folder would have produced a duplicate.

## 3. Change list

- Moved the Android repository from
  `C:\Users\marsu\AndroidStudioProjects\sharydemo` to
  `C:\Users\marsu\workspace-repos\main_work\shary-project\shary-app`.
- Left `shary-backend` in its existing
  `C:\Users\marsu\workspace-repos\main_work\shary-project\shary-backend`
  location.
- Removed the now-empty old Android folder after verifying the target Git
  history and working tree.
- Updated `AGENTS.md` repository paths to the consolidated workspace.
- Updated the backend path in `docs/ai/CODEBASE_NAVIGATION.md`.
- Regenerated `tools/codex/session-init.manifest.json` and re-ran
  `tools/codex/session-init.ps1`.

## 4. Design decisions

1. **Use the existing container.** It already held the backend and two related
   projects; creating `workspace-repos\Shary-project` would split the backend
   away from its sibling projects.
2. **Name the Android folder `shary-app`.** This matches the GitHub repository
   name (`Marlup/shary-app`) and distinguishes it from `shary-backend`,
   `shary-frontend`, and `web-widget`.
3. **Do not rename the backend.** Existing relative references and docs assume
   `shary-backend`.
4. **Keep Git repositories separate.** This is a filesystem consolidation, not a
   monorepo merge.

## 5. Validation

- New Android path exists and the old path no longer exists.
- `git status` in the moved Android repository reports the expected branch
  (`feature/vault-export-import`, ahead 5) and only the pre-existing local
  changes (`.idea/kotlinc.xml`, `.omo/`, `__pycache__/`).
- `git log` in the moved repository shows the expected L6 commits.
- `:app:compileDebugKotlin` passes from the new path.
- `tools/codex/session-init.ps1` passes after the manifest update.
- Backend path still exists and its Git worktree is unchanged.

## 6. Result summary

The consolidated layout is:

```text
C:\Users\marsu\workspace-repos\main_work\shary-project\
  shary-app\       (Android repository)
  shary-backend\   (Firebase backend)
  shary-frontend\
  web-widget\
```

Android Studio may need to reopen the project from the new `shary-app` path.
