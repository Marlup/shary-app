# Summary (review & delivery) screen boundary

The field-value review (`SummaryFieldScreen`) and the requested-keys review
(`SummaryRequestScreen`) share one neutral contract and one presenter pipeline.
Only draft resolution, send command, and post-send cleanup differ.

| Path | Responsibility |
|---|---|
| `SummaryFieldScreen.kt` / `SummaryRequestScreen.kt` | Navigation entry points; delegate to their host. Signatures unchanged. |
| `SummaryFieldHost.kt` / `SummaryRequestHost.kt` | Resolve Hilt ViewModels, build the presenter, own snackbars, lifecycle, biometrics, the email share chooser, navigation, and transport submission. |
| `SummaryHostBindings.kt` | Host-layer adapters from ViewModels/Android to the presenter interfaces. |
| `contract/` | Pure variant-facing `SummaryUiState`, `SummaryAction`, `SummaryEffect`. No Android, Compose, Hilt, ViewModel, or domain types. |
| `presentation/SummaryReviewPresenter.kt` | Projects state, owns transient review session (selected method, sensitive unlock, request-status retry), routes actions, emits one-shot effects. |
| `presentation/SummaryReviewFormatting.kt` | Pure projection: rows, privacy copy, CTA label/enablement, receipt and handoff mapping. |
| `presentation/SummaryReviewResolvers.kt` | Field-review and request-draft resolution rules, including "never fall back to contacts" for responses. |
| `presentation/SummaryBindings.kt` | State source / host gateway interfaces, send payload, and presenter snapshot. |
| `ReviewPrivacyCopy.kt` | Channel and privacy disclosure wording (unchanged). |
| `SummaryFieldReviewState.kt` | Response-draft routing rules (unchanged). |
| `variants/baseline/` | Current production layout, expressed through the contract. |
| `variants/ledger/` | Register/receipt layout: paper, monospaced facts, one green accent. |
| `variants/canvas/` | Warm record layout: ivory cards, serif headings, terracotta action. |
| `variants/console/` | Dark transport console: match matrix, lime send, mono meta. |
| `variants/SummaryVariantSupport.kt` | Pure helpers shared by variants (monogram, tone glyph, count label). |

## Why one contract for both screens

The two reviews render the same structure — recipients, rows, method choice,
disclosure, delivery receipt, handoff, primary action. They differ only in
wording (`kind`), sensitive locking (fields only), and request-status labels
(fields-as-response only). Projecting those differences into the contract keeps
four layouts instead of eight and prevents behavioral drift between reviews.

## Rules

1. A variant imports only `contract/`, `core/designsystem`, Compose, existing
   `ui/components`, theme tokens, and pure `variants/` helpers. It must not
   import `viewmodels`, `infrastructure`, `core.domain`, or Hilt.
2. Variants never hold a `FieldDomain`, `UserDomain`, `CloudDeliveryReceipt`, or
   email-share state; they receive display strings and tones.
3. Transport submission, sharing, clipboard, snackbars, and navigation stay in
   the host. The presenter only emits `SummaryEffect.SubmitPrimary` after
   checking sensitive unlock and the CTA preconditions.
4. Privacy copy, channel descriptions, recipient visibility, and "cannot
   confirm sending or delivery" wording must stay sourced from
   `ReviewPrivacyCopy.kt`; never restate delivery claims in a layout.
5. Delivery status must pair a tone with a label/glyph so status never depends
   on colour alone. Interactive rows keep at least 48 dp targets.

## Verification

- Contract/presenter/resolver/formatting tests:
  `.\gradlew.bat :app:testLabDebugUnitTest --tests "com.shary.app.ui.screens.summary.*"`
- Full gate:
  `.\gradlew.bat :app:assembleDebug :app:testLabDebugUnitTest --console=plain --no-daemon -Pkotlin.compiler.execution.strategy=in-process`

Manual checks still required on device/emulator because no Compose screenshot
harness covers these screens yet: biometric unlock relock on stop, email share
sheet handoff, Wi-Fi-only cloud guard, partial/retry receipts, request-status
retry, back behavior, and font-scale layout.
