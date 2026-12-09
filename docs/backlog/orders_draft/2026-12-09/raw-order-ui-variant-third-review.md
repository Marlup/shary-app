# Raw order — UI variant third screenshot review

Captured 2026-12-09 from the user's review message and twelve attached screen
clips.

## Verbatim request

> New changes: - [Image 1] -> design an adapted UI for the Create new Tag screen; - fields [Image 2] and Contacts [Image 3] deviate in style. Rework the one from fields to align it to its style. - [Image 4] and [Image 6] are similar in style and structure, but [Image 5] differs a lot: background color, vert-dots button has a different background color... Align Connect. - disable Fields Info [Image 7] ; - [Image 8] -> Quiero mover 'connect' tab button a la derecha total, nuevo orden es 'fields', 'contactos', 'contacts', 'requests'; - [Image 9] contiene icons en el menu vert-dots y [Image 10] (tanto en fields, contacts y requests) no los tiene. Alinear para que haya iconos en los menus de todas las tabs para este caso. - [Image 11] -> 'Delete cloud account' should be located at the bottom, 'Preferences' at the top, 'UI variant lab' below 'Preferences' (also change 'UI variant lab' [Image 12] so that it aligns to the rest os sections in 'settings') and the remaining non- mentioned sections should be below 'UI variant lab'

## Image map

1. Create new tag dialog with name, previews, RGB sliders, hex field.
2. Add New Field bottom sheet with stacked metadata buttons and footer row.
3. Add Contact bottom sheet with section labels and one full-width action.
4. Fields header and search row.
5. Connect header with lighter background and filled overflow trigger.
6. Contacts header and search row.
7. Fields overflow menu containing `Fields info`.
8. Bottom navigation: Fields, Connect, Contacts, Requests.
9. Connect overflow menu with leading icons.
10. Fields overflow menu without leading icons.
11. Settings with Delete cloud account first and UI variant lab mid-page.
12. UI variant lab as an isolated grey card without a section heading.

## Interpretation decisions

- The bottom-tab list contains a duplicated "contacts" word; because the
  instruction says to move Connect "a la derecha total" (all the way right), the
  implemented order is Fields, Contacts, Requests, Connect.
- "Disable Fields Info" is implemented by removing every Fields entry point
  (menu item and Ledger info icon) while keeping the presenter contract intact.
- All primary-tab overflow menus share one item list with leading icons and a
  consistent `Log out` label.
