# UI variant architecture — third screenshot review

## Scope

Apply the twelve-image manual review to the runtime variants:

1. adapt the Create/Update tag dialog to the variant surface and field scale;
2. rework the Fields editor to match the Add Contact sheet structure;
3. align Connect header colour and overflow trigger with Fields/Contacts;
4. remove the Fields info entry point;
5. move Connect to the right edge of the bottom navigation;
6. give every primary-tab overflow menu the same leading icons;
7. reorder Settings and make the debug UI variant lab read as a normal section.

## Change list

1. **Tag editor.**
   - Added `TagEditorDialog` as the shared create/update implementation.
   - Uses one required-name block, a live tag preview card (name + hex), the
     themed RGB/hex editor, inline validation, Cancel, and a filled primary
     action.
   - `TagColorEditor` now uses MaterialTheme primary/outline/surface tokens
     instead of baseline violet constants, so Ledger, Canvas, and Console all
     render a coherent slider and hex field.
2. **Fields editor parity.**
   - `EditorAddFieldDialog` and `EditorUpdateFieldDialog` now use
     `SharyModalScaffold`, matching Add Contact: close icon, title, subtitle,
     Required/Category/Group/Optional section labels, full-width selectors, and
     one pinned primary action.
   - The category and group selectors moved out of the title row into labelled
     sections. Alias is now an optional field with helper text.
3. **Connect chrome.**
   - Replaced the shared generic top bar with a Connect header that uses the
     variant page background, the variant headline/label scale, the same
     20/8 dp padding as Fields and Contacts, and no divider.
   - The overflow trigger is borderless instead of a filled surface pill.
   - `PrimaryTabOverflowMenu` now accepts icon container/content colours.
4. **Overflow menus.**
   - Added `PrimaryTabOverflowItems`, shared by Connect, Baseline Fields, and all
     Ledger/Canvas/Console Fields, Contacts, and Requests menus.
   - Every menu now shows Settings, Change password, and Log out with leading
     icons and the same labels.
   - Removed the `Fields info` menu item from every variant and the Ledger info
     icon. The presenter/stats contract remains for tests and future use, but no
     user can reach it.
5. **Bottom navigation.**
   - Order is now Fields, Contacts, Requests, Connect. Connect stays selected on
     its own screen; only its position changed.
6. **Settings.**
   - Display order is Preferences, UI variant lab (debug), Assistant Connectors,
     Vault backup, Recovery secret, Delete cloud account.
   - `Preferences` now has a real section title, and the baseline preferences
     card renders it.
   - `VariantLabSection` is now only the card body; every layout draws its own
     section heading and inserts the lab under Preferences, so it matches the
     surrounding section type, card colour, border, and spacing.
7. **Harness and tests.**
   - Updated Settings presenter expectations and scrolled the Open Connect
     semantics selector into view.
   - Added a Compose test for the tag editor save/validation/error states.
   - Extended the bottom-navigation Compose test to assert Connect is rightmost.

## Plan source

[[docs/backlog/works/2026-12-07/ui-variant-architecture-plan.md#Testing strategy]]
and [[docs/backlog/works/2026-12-09/ui-variant-ui-consistency.md]].

## Viability / complexity

- Tag editor: medium; shared implementation removes duplicated create/update
  code, but the RGB editor is still a custom control.
- Fields editor: medium; complex typed-value state is untouched, only the modal
  shell and grouping changed.
- Connect chrome: low; one host composable and optional menu colours.
- Menus: low; one shared item list replaces nine duplicated blocks.
- Navigation order: low; one row reorder in the shared bar.
- Settings order and lab: low-medium; data order changed in the presenter and
  each variant owns its section wrapper.

## Design decisions

- Keep the tag editor as a dialog. It can open from inside the Add Contact or
  Add Field sheet, so nesting a second bottom sheet would be worse than a
  centred dialog.
- Keep tag colours as content colours. The preview and sliders use the selected
  tag colour, while their chrome/text uses variant theme tokens.
- Keep the Fields stats contract. Removing `Fields info` from the UI avoids the
  dead entry point without deleting domain/presenter behavior covered by tests.
- Treat Connect as a primary tab in its own right: its top bar follows the same
  page background and typography as Fields/Contacts instead of Material's
  elevated surface.

## Validation

- `:app:compileStandardDebugKotlin` and `:app:compileLabDebugKotlin` pass.
- `:app:compileDebugAndroidTestKotlin` passes.
- `:app:testStandardDebugUnitTest` — **443 tests, 0 failures**.
- `:app:testLabDebugUnitTest` — **671 tests, 0 failures**.
- 156 screenshots regenerated under `docs/design/screenshots/2026-12-08/`.
- Emulator checks on the lab build, Canvas variant:
  - Add Field sheet shows Required/Category/Group/Optional sections and one
    pinned Add action, matching Add Contact;
  - Create new tag dialog shows the preview card, themed sliders, hex field, and
    disabled Save until a name is valid;
  - Connect header uses the page background, borderless overflow trigger, and
    the same Settings/Change password/Log out menu with icons;
  - Fields menu has icons and no Fields info;
  - bottom bar order is Fields, Contacts, Requests, Connect;
  - Settings starts with Preferences, the lab card sits directly below it with a
    serif heading and bordered card, and Delete cloud account is last.

## Result summary

The reviewed surfaces now share the same chrome, menu vocabulary, and section
rhythm. Fields and Contacts editors read as one system, Connect no longer looks
like a different app, and Settings follows the requested priority order.

Residual items:

- Tag creation remains a dialog while other editors are bottom sheets; this is
  intentional for nested invocation.
- The `TagColorEditor` slider uses Material's tick styling; a future pass could
  hide ticks at compact widths.
- Fields info remains in the presenter contract but has no UI entry point.
