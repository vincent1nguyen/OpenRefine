# OpenRefine Translate Column — Design Document (A3)


## 1. Overview and relevant code structure

We implemented a **Translate column** option in the OpenRefine column dropdown. Users choose source/target languages and an output column name, inspect a real LibreTranslate preview, then click OK to run a background translation of rows included by active filters/facets. A new column is committed after success. LibreTranslate is installed and started separately, and OpenRefine sends HTTP requests to its local endpoint.

## Relevant Code Structure

The translation feature is divided into four main groups based on their responsibilities.

### 1. Frontend — User Interface

**Files:**
- `menu-edit-column.js`
- `add-column-by-translation-dialog.html`
- `translation-en.json`

**Responsibility:** Handles what the user sees and interacts with.

- Adds the **Translate column** menu option.
- Displays the translation dialog with language selectors, output column name, and preview.
- Handles user interactions such as previewing translations and clicking OK.
- Provides English labels and status messages.

### 2. Request Handling — Frontend to Backend

**Files:**
- `controller.js`
- `AddColumnByTranslationCommand.java`
- `PreviewTranslationCommand.java`

**Responsibility:** Connects the frontend to the Java backend.

- Registers the translation commands and operation.
- Receives requests from the frontend.
- Validates request parameters and prepares the appropriate backend action.
- Handles preview requests separately from full translation operations.

### 3. Translation Processing — Core Logic

**Files:**
- `ColumnAdditionByTranslationOperation.java`
- `TranslationInput.java`

**Responsibility:** Determines how cells are processed and how the translated column is created.

- Selects rows based on active filters and facets.
- Determines which cell values should be translated, preserved, or treated as errors.
- Processes translations in batches and tracks progress.
- Handles translation failures and cancellation.
- Commits the translated column through OpenRefine's existing history system, allowing undo.

### 4. LibreTranslate Communication — External Service

**File:**
- `LibreTranslateClient.java`

**Responsibility:** Handles communication between OpenRefine and the local LibreTranslate service.

- Sends HTTP requests containing text and language settings.
- Retrieves supported languages and service limits.
- Receives and validates translation responses.
- Handles connection failures, timeouts, and retries.

## 2. High-Level Diagram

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

## Class Diagram

```mermaid
classDiagram
    direction TB

    class AddColumnByTranslationCommand {
        +createOperation()
    }

    class PreviewTranslationCommand {
        +doPost()
    }

    class ColumnAdditionByTranslationOperation {
        +validate()
        +createProcess()
    }

    class TranslationProcess {
        +run()
        +translateBatch()
        +error()
    }

    class TranslationInput {
        +prepare()
    }

    class LibreTranslateClient {
        +languages()
        +charLimit()
        +translate()
    }

    class HistoryEntry
    class ColumnAdditionChange

    AddColumnByTranslationCommand --> ColumnAdditionByTranslationOperation : creates
    ColumnAdditionByTranslationOperation --> TranslationProcess : creates

    TranslationProcess --> TranslationInput : prepares cells
    TranslationProcess --> LibreTranslateClient : translates batches

    PreviewTranslationCommand --> TranslationInput : prepares samples
    PreviewTranslationCommand --> LibreTranslateClient : previews translations

    TranslationProcess --> HistoryEntry : commits results
    HistoryEntry --> ColumnAdditionChange : records change
```

The translation feature has two main entry points: `PreviewTranslationCommand` and `AddColumnByTranslationCommand`. Both workflows use `TranslationInput` to prepare cell values and `LibreTranslateClient` to communicate with LibreTranslate. The full translation operation uses `TranslationProcess` to process rows in batches and commits the completed results through OpenRefine's existing history system, supporting undo.

## 3. Design alternatives and rationale

| Approach | Advantages | Tradeoffs | Decision |
|---|---|---|---|
| GREL function | Reuses expression editor and preview | Requires GREL knowledge; slow external calls complicate evaluation and cancellation | Not selected as primary UI |
| Add column by fetching URLs | Existing external-request workflow may offer reusable patterns | Translation API uses POST and returns JSON; interface is unintuitive (Was designed to primarily retrieve data from URLs) | Reference for implementation only |
| Dedicated menu operation | Accessible language selectors, purpose-built preview and progress | Requires new UI and operation integration | **Selected** |

**Decision owner and reason:** Vincent + Ryan + Codex

Reasons:
- More user-friendly than GREL or fetching URLs.
- Allows users to select languages and preview translations.
- Provides better control over translation progress and errors.
- Easier to maintain and extend in the future.

### Translation Service Selection

We considered several translation services, including LibreTranslate, Microsoft Azure Translator, and Google Cloud Translation. Since OpenRefine is commonly used by data scientists, researchers, and developers working with large datasets, we prioritized cost, accessibility, and ease of integration.

| Service | Advantages | Tradeoffs | Decision |
|---|---|---|---|
| LibreTranslate | Free to self-host, open-source, no per-character API charges when running locally | Requires users to install and run the service | **Selected** |
| Microsoft Azure Translator | Cloud-hosted, scalable, supports many languages | Usage-based pricing beyond free allowances; requires API credentials | Not selected |
| Google Cloud Translation | Cloud-hosted, scalable, supports many languages | Usage-based pricing beyond free allowances; requires API credentials | Not selected |

**Decision owners:** Vincent + Ryan + Codex.

**Reasons:**
- OpenRefine users may process large datasets containing thousands of rows.
- Self-hosted LibreTranslate avoids per-character API charges.
- Users can translate data locally without sending it to a commercial cloud translation service.

## 4. Other Key Design Decisions

| Decision | Options / Tradeoffs | Final Choice | Owner |
|---|---|---|---|
| Translation Preview | Showing previews requires extra LibreTranslate API calls but lets users verify translations before committing. | Show sample translations, following OpenRefine's existing preview design. | Vincent + Ryan (Codex) |
| Scheduling | Translating cells individually requires more HTTP requests. Batching reduces requests but requires managing multiple cells together. | Translate 20 cells per HTTP request, processing batches sequentially. | Ryan |
| Failure Handling | Stopping on the first error prevents other rows from being translated. Continuing requires handling failed cells separately. | Continue on row-level errors; stop on operation-wide failures. | Vincent + Ryan (Codex) |

## 5. User experience

1. User installs and starts LibreTranslate separately (not bundled with OpenRefine).
2. In OpenRefine, choose **Edit column → Translate column**.
3. Choose source language, target language, and output column name.
4. Preview sends real translation requests for a small sample; OK remains disabled while required preview work is pending. Outdated responses are ignored when selections change.
5. Press OK to close dialog and start background translation for applicable filtered rows; display progress and allow cancellation.
6. Commit the new column after success. Cancellation or operation-wide failure produces no partial column.

For instructions on setting up and running the feature, see [commands.md](./commands.md).

## 6. Error Handling and Edge Cases

| Case | Current Behavior / Limitation |
|---|---|
| Empty or whitespace-only cells | Skip translation and leave the output blank. |
| Emoji-only or symbol-only cells | Preserve the original value if it contains no letters or digits. |
| Source equals target | Preserve the original value without translating, after validation. |
| Mixed languages | Translates text containing multiple languages |
| Unsupported cell types | Numbers and Booleans are converted to text. Other unsupported types produce a cell error. |
| Invalid or unsupported languages | Validate language selections before execution. Failed automatic detection or unsupported detected pairs produce cell errors. |
| Missing source column or duplicate output name | Reject the operation before translation begins. |
| Server unavailable or connection failure | Preview displays an error and disables OK. During execution, retry failed requests up to two times by default; persistent failures stop the operation. |
| Row-level translation errors | Split failed batches to isolate errors. Depending on user settings, leave the cell blank, store an error, or preserve its original value. |
| Invalid API response | Stop the operation without committing a partial column. |
| Cancellation | Stop processing and discard results without creating a partial column. An active HTTP request may finish before cancellation takes effect. |
| Outdated preview requests | Ignore stale responses when users change translation settings. |
| Very long input | Check each cell against LibreTranslate's character limit before translation. Over-limit cells follow the selected error-handling policy. |
| HTML input | Currently translated as plain text, which may produce incorrect results. HTML-specific handling is not implemented. |
| Emojis mixed with text | LibreTranslate may remove emojis during translation. Emoji preservation is not implemented. |
