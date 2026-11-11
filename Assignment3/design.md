# OpenRefine Translate Column — Design Document (A3)

## 1. Overview and relevant code structure

We propose a **Translate column…** option in the OpenRefine column dropdown. Users choose source/target languages and an output column name, inspect a real LibreTranslate preview, then click OK to run a background translation of rows included by active filters/facets. A new column is committed after success. LibreTranslate is installed and started separately, and OpenRefine sends HTTP requests to its local endpoint.

**Proposed components:** column dropdown/dialog (inputs and preview), background translation operation (row selection, progress, cancellation, commit/history), LibreTranslate client (HTTP, timeouts, error classification), configuration (server endpoint).

**Actual changed files, classes, methods:** [Fill in after codebase investigation]

## 2. Diagram (proposed data flow)

```mermaid
flowchart TD
  A[Column dropdown: Translate column] --> B[Translation dialog and sample preview]
  B --> C[LibreTranslate HTTP client]
  C <--> D[Local LibreTranslate server]
  B -->|OK after preview completes| E[Background translation operation]
  E --> C
  E -->|success| F[Commit new output column]
  E -->|cancel or operation failure| G[No partial column]
```

**Actual class/method diagram:** [Update after implementation]

## 3. Design alternatives and rationale

| Approach | Advantages | Tradeoffs | Decision |
|---|---|---|---|
| GREL function | Reuses expression editor and preview | Requires GREL knowledge; slow external calls complicate evaluation and cancellation | Not selected as primary UI |
| Add column by fetching URLs | Existing external-request workflow may offer reusable patterns | Translation API uses POST and returns JSON; interface is unintuitive | Reference for implementation only |
| Dedicated menu operation | Accessible language selectors, purpose-built preview and progress | Requires new UI and operation integration | **Selected** |

**Decision owner and reason:** [Specify who made final choice: you, partner, or agent, and why]

## 4. Proposed user experience

1. User installs and starts LibreTranslate separately (not bundled with OpenRefine).
2. In OpenRefine, choose **Edit column → Translate column…** (exact menu location TBD).
3. Choose source language (auto by default), target language, and output column name.
4. Preview sends real translation requests for a small sample; OK remains disabled while required preview work is pending. Outdated responses are ignored when selections change.
5. Press OK to close dialog and start background translation for applicable filtered rows; display progress and allow cancellation.
6. Commit the new column after success. Cancellation or operation-wide failure produces no partial column.

## 5. Key design decisions

| Decision | Options / tradeoff | Proposed choice | Owner |
|---|---|---|---|
| Deployment | Bundled: easier setup but heavier; separate: extra user setup | Separate local service | [Fill in] |
| Preview | No calls: fast but less useful; real calls: latency | Real translation sample | [Fill in] |
| Scheduling | Sequential: simple/slow; all at once: overload; bounded: balance | Bounded concurrency, tune through testing | [Fill in] |
| Full operation | Dialog-blocking: simpler; background: responsive, more work | Background operation | [Fill in] |
| Failure behavior | Partial column vs atomic commit | Row errors may continue; cancellation/service-wide failure commits nothing | [Fill in] |

## 6. Error handling and edge cases

| Case | Proposed behavior |
|---|---|
| Blank or whitespace-only cell | Preserve blank |
| Unsupported language pair or invalid code | Clear validation/error message |
| Source equals target | Preserve original value |
| Mixed languages, punctuation, emoji, HTML | Attempt translation; document limitations |
| Non-string value | Type-specific error, not a language-detection error |
| Duplicate output name | Use existing OpenRefine validation |
| Server unavailable / invalid endpoint | Explain connection problem; do not commit |
| Row-level translation failure | Mark affected row as error; continue |
| Operation-level failure or user cancel | No partial column |
| Preview request becomes stale | Ignore old response |
| Very long input | [Determine limit/handling] |

## 7. Maintainability, readability, extensibility

Keep UI, operation orchestration, and HTTP client separate; reuse existing OpenRefine operation/history infrastructure where possible. Make errors distinguishable from loading states without relying only on color. Avoid persistent caching in the first version. Future extensions could include additional translation services or an optional GREL wrapper.

## 8. Unresolved implementation questions

- [ ] Exact files/classes/functions changed, including menu registration and operation lifecycle.
- [ ] Existing background/cancellation/progress/history behavior and atomic commit support.
- [ ] LibreTranslate endpoint configuration and supported-language validation.
- [ ] Timeout/retry/concurrency settings and performance measurements.
- [ ] Replay/undo behavior and preview failure threshold.
- [ ] Confirm decision owners and update diagram to match implemented code.
