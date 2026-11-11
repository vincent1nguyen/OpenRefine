# Codex conversation

## User

\models

## User

\model

## User

$grill-me Help me plan this feature. Translate Column Feature

This feature should appear underneath “Add columns from reconciled values” in “Edit Columns”.  It should open up a popup similar to the other Add column features. This should NOT be implemented as a GREL function. This needs to create a new column rather than modifying an existing one. 

This feature uses a local installation of LibreTranslate to translate text from one language to another. There are two main parameters for this feature: the source and target language. These should use ISO 639-1 language abbreviation standards, just like in the DetectLanguage GREL function. If source language is specifically “auto”, auto-detect source language using pre-existing function to get the source language. Autopopulate dropdown for source and target languages based on initial /language call to LibreTranslate api.

Just like the other Add Column features

* This should have a popup.  
* Users should be able to choose what they want to do on Error.  
  * Empty, Error message, copy message from original column.

However, history, starred, and help should not be shown tabs like they are for GREL. Only preview. Preview continues to show only the columns currently shown to user. 

Store LibreTranslate port and other related parameters in refine.ini. 

| Errors | Handling |
| :---- | :---- |
| Cannot detect language | Show error message; other rows continue. |
| LibreTranslate crashes midway through | Unique error description stating that connect o |
| Invalid endpoint (via URL) | Show connection error before committing changes |
| What if column name already exists.  | OpenRefine already has existing column-name validation |

| Different Failures | Handling |
| :---- | :---- |
| Row-level failure: | Mark that cell as an error and continue |
| Operation-level failure | LibreTranslate is unavailable. Alert user that something is wrong with LibreTranslate server and do not create a column |
| User cancellation | Discard translation and do not create a column. |

How are requests sent?

TBD

| Edge Cases/Things to Consider | Handling |
| :---- | :---- |
| Whitespace only | Leave blank |
| Blank cell | Leave blank |
| Exceed max limit of characters? | At very beginning, check charLimit of LibreTranslate server using api call to front-end settings. (along the lines of curl \-X GET "http\://localhost:5000/frontend/settings" \\ings" \\      \-H "accept: application/json" ) |
| Mixed Languages? | Let LibreTranslate attempt the translation; document what happens |
| Source lang \= target lang | Just copy over, still have to check cell by cell |
| Should the button be greyed out until finished with all translation calls? | Yes |
| Language abbreviation standard  | Same as DetectLanguage function. The official name of this is ISO 639-1. |
| Special, Numbers Characters | Just send them through the LibreTranslate api. It already handles this. |
| The language for a cell is auto-detected and is a valid language that is not currently supported/installed in LibreTranslate server. | Preview tab shows error with appropriate error message.  Use standard error message similar to : Auto-detected language as \_\_\_, but x to y  package not installed.  |
| How are requests sent? | Batch requests sent asynchronously. |
| Should we translate with active facets? | Should translate only filtered cells. |
| What is the placeholder value that shows when things are currently being translated? | Appear as grey, similar to errors. |
| Text contains HTML tags or links? | Send them through LibreTranslate anyway.  |
| What happens if LibreTranslate is not installed. |  No values popup in preview. No error messages are shown in preview and the okay button is greyed out entirely. A main error message is shown outside that LibreTranslate server is not detected.  |
| Should LibreTranslate be installed alongside OpenRefine? | Installations should be separate. Installing LibreTranslate alongside installation with this thing is definitely bloatware. For reference, OpenRefine’s total size is \~264 MB. An empty installation of LibreTranslate is \~250 MB. This is not a tool that everyone will need, so doubling the size of the installation is not exactly a good tradeoff. Better to treat this as an optional dependency instead. As a result, do not edit any of the refine build, clean, and other installation stuff.  |
| Should user cancellation preserve the already translated reviews? | No, discard all translations and create no columns. No caching. |
| How should not installed languages be handled? | Error message that x-\>y package is not installed. The only way to handle this is to install packages and restart the local LibreTranslate server. |
| Where should LibreTranslate local endpoint be stored? | If LibreTranslate has a default port, can just default to this. Store this in refine.ini if appropriate. This doesn’t use any API keys, so don’t need .env.  |

## Assistant

I’ll use the grilling skill and check the existing column workflows and language detection code so the questions target real design decisions.

## Activity

    $ cat /home/ryan/.agents/skills/grilling/SKILL.md
    ---
    name: grilling
    description: Grill the user relentlessly about a plan, decision, or idea. Use when the user wants to stress-test their thinking, or uses any 'grill' trigger phrases.
    ---
    
    Interview the user relentlessly until you reach a shared understanding. Map this as a **design tree**: every decision branches into the decisions that hang off it.
    
    Work the tree in **rounds**. The **frontier** is every decision whose prerequisites are already settled: the questions you can ask _now_ without guessing at answers you haven't heard yet. Ask the whole frontier in one round: number each question and give your recommended answer. Then wait for the user's answers before the next round.
    
    Format a round like so:
    
    ```
    ❓ **Q1** - **<question title>**: <question body, might be multiple paragraphs, including multiple choices>
    
    ➡️ <your recommended answer>
    
    ---
    
    ❓ **Q2** - **<question title>**: <question body, might be multiple paragraphs, including multiple choices>
    
    ➡️ <your recommended answer>
    ```
    
    Word each question so "yes" accepts your recommended answer.
    
    Each round the user answers reshapes the tree: settled decisions push the frontier outward and unblock questions that depended on them. Recompute the frontier and ask the next round. A question whose answer depends on another question still open in this round belongs to a _later_ round, not this one.
    
    Finding _facts_ is your job, never the user's. When a frontier question needs a fact from the environment (filesystem, tools, etc.), dispatch a sub-agent with a fresh context window to find it; don't ask the user for anything you could look up yourself. Don't block on it: a running exploration is an unsettled prerequisite, so only the questions downstream of it wait for the sub-agent to report; ask the rest of the frontier now. The _decisions_ are the user's: put each to them and wait.
    
    The session is done when the frontier is empty: every branch of the design tree visited, nothing left silently assumed. Do not act on it until the user confirms you have reached a shared understanding.
    ✓ • 0ms

## Activity

    • Started `/root/repo_facts`

## Activity

    • Finished waiting
      └ No agents completed yet

## Activity

    • Completed `/root/repo_facts`

## Activity

    • Finished waiting
      └ No agents completed yet

## Assistant

I found the existing Add Column dialog, filtered row operation, and language detection utility. The current preview samples loaded rows; the full operation processes filtered rows. These are the first decisions that affect the rest of the design. Please answer each with “yes” to accept my recommendation, or give a change.

❓ **Q1 — Where should requests run?** Should OpenRefine’s Java backend send the asynchronous batches to the local LibreTranslate server, while the browser handles the dialog and preview? This keeps translation work in the cancellable project operation.

➡️ **Yes.**

---

❓ **Q2 — What should preview do?** Should preview translate a sample of the currently visible rows, then translate all filtered rows only after the user clicks OK? Preview results would be discarded and could be translated again during the operation.

➡️ **Yes.** This matches the existing Add Column preview and your no-caching rule.

---

❓ **Q3 — What happens at the character limit?** If one cell exceeds LibreTranslate’s reported `charLimit`, should that cell become a row error while other cells continue? An unavailable or invalid limit response would be treated as a server setup error before OK is enabled.

➡️ **Yes.** Truncating text would silently change the result.

---

❓ **Q4 — Which cell values qualify?** Should blank and whitespace-only cells produce blank output, text cells be sent as written, and non-text values produce row errors? In particular, should numbers and booleans be converted to text first?

➡️ **Recommendation:** Convert numbers and booleans to text; leave blank cells blank; report errors for structured values that lack a clear text representation.

---

❓ **Q5 — How should a server failure during translation be classified?** If LibreTranslate becomes unreachable after the operation starts, should OpenRefine discard the entire pending column and show an operation error? Individual HTTP translation errors for specific cells would still follow the selected row-error behavior.

➡️ **Yes.** This makes “server crashed” distinct from a cell that could not be translated.

## User

Q1
Yes

Q2
Yes

Q3
Yes, that cell should become a row error while other cells continue.

Q4.
Follow recommendation. 

Q5.
Discard the entire pending column. It does not make sense to add a half-finished column.

## Assistant

That settles the operation boundary: a server outage or cancellation discards the pending column. I’ll check the LibreTranslate API details before asking about batching and language support.

## Activity

    • Interacted with `/root/repo_facts`

## Activity

    • Finished waiting
      └ No agents completed yet

## Activity

    • Completed `/root/repo_facts`

## Assistant

The API check exposed one conflict: LibreTranslate can advertise language codes that are not ISO 639-1. It also accepts arrays of text, but its `source=auto` behavior does not detect each item independently. Here is the next decision frontier.

❓ **Q6 — Which languages appear in the dropdowns?** Should the dialog show only ISO 639-1 codes returned by `/languages`, plus `auto` as a source option? This would hide any LibreTranslate language whose code falls outside your stated standard.

➡️ **Yes.** Show the server’s supported source-to-target pairs within that set.

---

❓ **Q7 — How should `auto` batches work?** Should OpenRefine detect each cell’s language with the existing detection utility, then group texts by detected source language before sending batches to LibreTranslate? Detection failures would become row errors.

➡️ **Yes.** This preserves per-cell detection.

---

❓ **Q8 — What if a language pair is unavailable?** Should the target dropdown offer only targets supported for a manually chosen source? With `auto`, should the user be able to choose any advertised target, with an unsupported detected pair becoming a row error that names the detected source and target?

➡️ **Yes.**

---

❓ **Q9 — What fills rows excluded by facets?** The new column still needs a cell position for every project row. Should rows outside the current filter have blank cells, while only matching rows are translated?

➡️ **Yes.**

---

❓ **Q10 — Where may the configured server run?** Should `refine.ini` accept a loopback URL such as `http://127.0.0.1:5000`, with the host and port configurable, and reject non-local hosts? That follows your requirement for a local LibreTranslate installation.

➡️ **Yes.**

---

❓ **Q11 — How should the error choices apply?** For a row error, should **Empty** leave the new cell blank, **Error message** put a cell error with the specific reason, and **Copy original** copy the source cell’s value? The preview would still identify the underlying failure regardless of which output choice is selected.

➡️ **Yes.**

## User

Q6.
Yes. Users should not install packages while they use the feature.

Q7.
Yes

Q8
I mean only one dropdown should be going down at once. If source dropdown is selected first, change contents of target dropdown appropriately. And vice-versa.

Q9.
Yes

Q10.
Yes

Q11.
Don’t take my earlier said strings word-for-word. Use the same strings used in other Add column popup.

## Assistant

I’ll use the existing Add Column error option labels. Your Q8 answer also makes the language selectors bidirectional; the remaining choice is how they behave when a selection makes the other value invalid.

❓ **Q12 — How should the two dropdowns interact?** When either language changes, should the other dropdown show compatible choices? If its current value is no longer compatible, should it reset to an unselected placeholder and require a new choice?

➡️ **Yes.** Keep `auto` available as a source for any advertised target.

---

❓ **Q13 — What happens when both languages match?** For an explicitly selected source and the same target, should OpenRefine copy each eligible cell without sending it to LibreTranslate? It would still apply the blank, value-type, and character-limit checks cell by cell.

➡️ **Yes.**

---

❓ **Q14 — How large should a translation batch be?** Should OpenRefine use a configurable maximum batch size, with a conservative default of 20 cells per request, grouping cells by source and target language? The dialog would not expose this setting.

➡️ **Yes.**

---

❓ **Q15 — How much parallel work should run?** Should OpenRefine limit concurrent requests to one per project operation initially? The requests would still run asynchronously so the UI remains responsive and cancellation works.

➡️ **Yes.** We can raise concurrency later based on measured need.

---

❓ **Q16 — What should happen after a request times out or receives HTTP 429?** Should OpenRefine retry a limited number of times with a delay, then treat repeated failures as an operation failure and discard the column? Other HTTP errors tied to a particular text would remain row errors where LibreTranslate identifies them.

➡️ **Yes; default to two retries.**

---

❓ **Q17 — When should language availability be fixed?** Should the dialog load `/languages` when opened and keep that list for its lifetime? The operation would validate the selected pair again before starting, so a server restart or package change between preview and OK yields a clear error without creating a column.

➡️ **Yes.**

## User

Q12
Yes, recommended.

Q13
Yes

Q14
Yes

Q15
Yes

Q16
Yes

Q17
Yes, this sounds appropriate.

## Assistant

The main execution choices are settled. I’m moving to failure attribution and cancellation, where batching can otherwise produce ambiguous results.

## Assistant

❓ **Q18 — What if one item makes a batch fail?** LibreTranslate may return one error for an entire batch without naming the offending text. Should OpenRefine split a failed batch into smaller batches, down to individual cells, so it can mark only the failing rows? Connection loss and repeated 429 responses would still fail the whole operation as agreed.

➡️ **Yes.**

---

❓ **Q19 — What should cancellation look like?** Should the dialog allow cancelling a preview, and should the running translation appear in OpenRefine’s process panel with its normal cancel control after OK? Cancellation at either stage discards pending results.

➡️ **Yes.**

---

❓ **Q20 — What happens if the dialog closes during preview?** Should closing it cancel outstanding preview requests and discard preview results, with no project change?

➡️ **Yes.**

---

❓ **Q21 — How should an unavailable server appear?** Should the dialog show a single prominent connection message, leave preview empty, disable OK, and offer a **Retry connection** action? This covers a server that starts after the dialog opens without requiring users to close and reopen it.

➡️ **Yes.**

---

❓ **Q22 — What should the column history record?** Should a completed translation create one undoable history entry containing the chosen source and target, filter, and error option, with no stored translation cache?

➡️ **Yes.**

---

❓ **Q23 — Where should mixed-language behavior be explained?** Should a short note in the dialog say that a cell containing multiple languages is sent as one text and results depend on LibreTranslate, with fuller detail in feature documentation?

➡️ **Yes.**

## User

Q18
Yes, batch split on error.

Q19
Yes

Q20
Yes

Q21
Yes

Q22
Yes

Q23
Sure

## Assistant

A few boundary choices remain before I can turn this into a precise plan.

❓ **Q24 — Should the same language always be selectable?** If LibreTranslate’s `/languages` response does not list a language as its own target, should the dropdown still allow that source and target to match, using the local copy behavior you approved?

➡️ **Yes.**

---

❓ **Q25 — What exactly may preview display?** Should preview keep the current Add Column layout and show only columns currently visible in the data grid, alongside the proposed translation column? Hidden columns would stay hidden.

➡️ **Yes.**

---

❓ **Q26 — Which settings belong in `refine.ini`?** Should the configurable settings be the loopback LibreTranslate URL, maximum batch size, request timeout, and retry count? The agreed defaults would be `http://127.0.0.1:5000`, 20 cells, 30 seconds, and two retries.

➡️ **Yes.** Keep the single concurrent request fixed for this version.

---

❓ **Q27 — What if the settings endpoint fails?** If `/languages` succeeds but `/frontend/settings` fails or does not provide a usable character limit, should the dialog treat the server as unavailable, show the connection/setup message, and disable OK?

➡️ **Yes.** The up-front character-limit check is part of readiness.

---

❓ **Q28 — Should translation respect the filter at commit time?** If the user changes facets after opening the dialog, should clicking OK translate the rows matching the filter *as it stands then*, with the filter recorded in history?

➡️ **Yes.** The preview should refresh when the filter changes.

## User

Yes to all.

## Assistant

The design tree is settled. Here is the plan I would implement:

- Add **Translate column** beneath **Add columns from reconciled values**. Its dialog has a preview, with no GREL history, starred, or help tabs. It uses the existing Add Column error option labels and column-name validation.
- Load languages and the character limit from the configured local LibreTranslate server. The source and target dropdowns constrain each other; `auto` detects each cell with the existing utility. Preview shows visible columns and sampled visible rows.
- On OK, run a cancellable backend operation over the rows matching the current filter. Send grouped batches of up to 20 cells, one request at a time. Split failed batches to identify row errors. A server outage or cancellation discards the entire pending column; successful completion creates one undoable history entry.
- Put the loopback URL, batch size, timeout, and retry count in `refine.ini`. Treat LibreTranslate as an optional separate installation and document mixed-language behavior.

**Does this capture the shared understanding?** Once you confirm, the feature plan is ready; I have not started implementation.

## User

I confirm. Implement this.

## Assistant

I’ll implement the confirmed design in the existing Add Column flow. I’ll inspect the dialog, operation, and launcher config first, then wire the backend and UI together.

## Activity

    $ rg -n "add-column-by-reconciliation|add-column-dialog|class ColumnAdditionOperation|class ColumnAdditionByFetchingURLsOperation|REFINE_PORT|DetectLanguageUtils" main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js main/webapp/modules/core/scripts/dialogs main/src refine modules/grel/src/main/java | head -100
    refine:98:    URL="http://${REFINE_HOST_INTERNAL}:${REFINE_PORT}/"
    refine:185:    URL="http://${REFINE_HOST_INTERNAL}:${REFINE_PORT}/command/core/create-project-from-upload"
    refine:384:    CYPRESS_RUN_CMD="yarn run cypress run --spec "$CYPRESS_SPECS" --browser $CYPRESS_BROWSER  --headless --quiet --reporter list --env DISABLE_PROJECT_CLEANUP=1,OPENREFINE_URL=http://$REFINE_HOST_INTERNAL:$REFINE_PORT"
    refine:480:    if [ "$REFINE_PORT" ] ; then
    refine:481:        add_option "-Drefine.port=$REFINE_PORT"
    refine:581:    -p) ((i+=1)); REFINE_PORT="${args[i]}"; continue;;
    refine:642:    if [ -z "$REFINE_PORT" ] ; then
    refine:643:        REFINE_PORT="3333"
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:54:        DOM.loadHTML("core", "scripts/views/data-table/add-column-dialog.html")
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:610:        id: "core/add-column-by-reconciliation",
    main/webapp/modules/core/scripts/dialogs/add-column-by-reconciliation.js:42:  this._dialog = $(DOM.loadHTML("core", "scripts/views/data-table/add-column-by-reconciliation.html"));
    main/webapp/modules/core/scripts/dialogs/add-column-by-reconciliation.js:193:        '<div bind="progressPanel" class="add-column-by-reconciliation-progress"><img src="images/large-spinner.gif" /></div>');
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:83:public class ColumnAdditionByFetchingURLsOperation extends EngineDependentOperation {
    modules/grel/src/main/java/com/google/refine/util/DetectLanguageUtils.java:19:public class DetectLanguageUtils {
    main/src/com/google/refine/operations/column/ColumnAdditionOperation.java:72:public class ColumnAdditionOperation extends EngineDependentOperation {
    modules/grel/src/main/java/com/google/refine/expr/functions/strings/DetectLanguage.java:15:import com.google.refine.util.DetectLanguageUtils;
    modules/grel/src/main/java/com/google/refine/expr/functions/strings/DetectLanguage.java:36:                        Optional<LdLocale> lang = DetectLanguageUtils.detect(text); // detect the language
    ✓ • 0ms

## Activity

    $ sed -n '1,260p' main/src/com/google/refine/operations/column/ColumnAdditionOperation.java
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.operations.column;
    
    import java.io.Serializable;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;
    import java.util.Optional;
    import java.util.Properties;
    import java.util.Set;
    
    import com.fasterxml.jackson.annotation.JsonCreator;
    import com.fasterxml.jackson.annotation.JsonProperty;
    import org.apache.commons.lang.Validate;
    
    import com.google.refine.browsing.Engine;
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.browsing.FilteredRows;
    import com.google.refine.browsing.RowVisitor;
    import com.google.refine.expr.Evaluable;
    import com.google.refine.expr.ExpressionUtils;
    import com.google.refine.expr.MetaParser;
    import com.google.refine.expr.ParsingException;
    import com.google.refine.expr.WrappedCell;
    import com.google.refine.history.Change;
    import com.google.refine.history.HistoryEntry;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Cell;
    import com.google.refine.model.Column;
    import com.google.refine.model.ColumnsDiff;
    import com.google.refine.model.Project;
    import com.google.refine.model.Row;
    import com.google.refine.model.changes.CellAtRow;
    import com.google.refine.model.changes.ColumnAdditionChange;
    import com.google.refine.operations.EngineDependentOperation;
    import com.google.refine.operations.ExpressionRenamingUtils;
    import com.google.refine.operations.OnError;
    import com.google.refine.operations.OperationDescription;
    
    public class ColumnAdditionOperation extends EngineDependentOperation {
    
        final protected String _baseColumnName;
        final protected String _expression;
        final protected OnError _onError;
    
        final protected String _newColumnName;
        final protected int _columnInsertIndex;
    
        @JsonCreator
        public ColumnAdditionOperation(
                @JsonProperty("engineConfig") EngineConfig engineConfig,
                @JsonProperty("baseColumnName") String baseColumnName,
                @JsonProperty("expression") String expression,
                @JsonProperty("onError") OnError onError,
                @JsonProperty("newColumnName") String newColumnName,
                @JsonProperty("columnInsertIndex") int columnInsertIndex) {
            super(engineConfig);
    
            _baseColumnName = baseColumnName;
            _expression = expression;
            _onError = onError;
    
            _newColumnName = newColumnName;
            _columnInsertIndex = columnInsertIndex;
        }
    
        @Override
        public void validate() {
            super.validate();
            Validate.notNull(_baseColumnName, "Missing base column name");
            Validate.notNull(_expression, "Missing expression");
            try {
                MetaParser.parse(_expression);
            } catch (ParsingException e) {
                throw new IllegalArgumentException(String.format("Invalid expression '%s': %s", _expression, e.getMessage()), e);
            }
            Validate.notNull(_onError, "Missing 'on error' behaviour");
            Validate.notNull(_newColumnName, "Missing new column name");
            Validate.isTrue(_columnInsertIndex >= 0, "Invalid column insert index");
        }
    
        @JsonProperty("newColumnName")
        public String getNewColumnName() {
            return _newColumnName;
        }
    
        @JsonProperty("columnInsertIndex")
        public int getColumnInsertIndex() {
            return _columnInsertIndex;
        }
    
        @JsonProperty("baseColumnName")
        public String getBaseColumnName() {
            return _baseColumnName;
        }
    
        @JsonProperty("expression")
        public String getExpression() {
            return _expression;
        }
    
        @JsonProperty("onError")
        public OnError getOnError() {
            return _onError;
        }
    
        @Override
        protected String getBriefDescription(Project project) {
            return OperationDescription.column_addition_brief(_newColumnName, _columnInsertIndex, _baseColumnName, _expression);
        }
    
        protected String createDescription(Column column, List<CellAtRow> cellsAtRows) {
            return OperationDescription.column_addition_desc(_newColumnName, column.getName(), cellsAtRows.size(), _expression);
        }
    
        @Override
        public Optional<Set<String>> getColumnDependenciesWithoutEngine() {
            try {
                Evaluable evaluable = MetaParser.parse(_expression);
                return evaluable.getColumnDependencies(Optional.of(_baseColumnName));
            } catch (ParsingException e) {
                return Optional.empty();
            }
        }
    
        @Override
        public Optional<ColumnsDiff> getColumnsDiff() {
            return Optional.of(ColumnsDiff.builder().addColumn(_newColumnName, _baseColumnName).build());
        }
    
        @Override
        public AbstractOperation renameColumns(Map<String, String> newColumnNames) {
            Optional<String> renamedExpression = ExpressionRenamingUtils.renameExpressionIfNeeded(
                    _expression,
                    Optional.of(_baseColumnName),
                    newColumnNames);
            if (renamedExpression.isEmpty()) {
                return this;
            }
            return new ColumnAdditionOperation(
                    getEngineConfig().renameColumnDependencies(newColumnNames),
                    newColumnNames.getOrDefault(_baseColumnName, _baseColumnName),
                    renamedExpression.get(),
                    _onError,
                    newColumnNames.getOrDefault(_newColumnName, _newColumnName),
                    _columnInsertIndex);
        }
    
        @Override
        protected HistoryEntry createHistoryEntry(Project project, long historyEntryID) throws Exception {
            Engine engine = createEngine(project);
    
            Column column = project.columnModel.getColumnByName(_baseColumnName);
            if (column == null) {
                throw new Exception("No column named " + _baseColumnName);
            }
            if (project.columnModel.getColumnByName(_newColumnName) != null) {
                throw new Exception("Another column already named " + _newColumnName);
            }
    
            List<CellAtRow> cellsAtRows = new ArrayList<CellAtRow>(project.rows.size());
    
            FilteredRows filteredRows = engine.getAllFilteredRows();
            filteredRows.accept(project, createRowVisitor(project, cellsAtRows));
    
            String description = createDescription(column, cellsAtRows);
    
            Change change = new ColumnAdditionChange(_newColumnName, _columnInsertIndex, cellsAtRows);
    
            return new HistoryEntry(
                    historyEntryID, project, description, this, change);
        }
    
        protected RowVisitor createRowVisitor(Project project, List<CellAtRow> cellsAtRows) throws Exception {
            Column column = project.columnModel.getColumnByName(_baseColumnName);
    
            Evaluable eval = MetaParser.parse(_expression);
            Properties bindings = ExpressionUtils.createBindings(project);
    
            return new RowVisitor() {
    
                int cellIndex;
                Properties bindings;
                List<CellAtRow> cellsAtRows;
                Evaluable eval;
    
                public RowVisitor init(int cellIndex, Properties bindings, List<CellAtRow> cellsAtRows, Evaluable eval) {
                    this.cellIndex = cellIndex;
                    this.bindings = bindings;
                    this.cellsAtRows = cellsAtRows;
                    this.eval = eval;
                    return this;
                }
    
                @Override
                public void start(Project project) {
                    // nothing to do
                }
    
                @Override
                public void end(Project project) {
                    // nothing to do
                }
    
                @Override
                public boolean visit(Project project, int rowIndex, Row row) {
                    Cell cell = row.getCell(cellIndex);
                    Cell newCell = null;
    
                    ExpressionUtils.bind(bindings, row, rowIndex, _baseColumnName, cell);
    
                    Object o = eval.evaluate(bindings);
                    if (o != null) {
                        if (o instanceof Cell) {
                            newCell = (Cell) o;
                        } else if (o instanceof WrappedCell) {
                            newCell = ((WrappedCell) o).cell;
                        } else {
                            Serializable v = ExpressionUtils.wrapStorable(o);
                            if (ExpressionUtils.isError(v)) {
                                if (_onError == OnError.SetToBlank) {
                                    return false;
                                } else if (_onError == OnError.KeepOriginal) {
                                    v = cell != null ? cell.value : null;
                                }
                            }
    
                            if (v != null) {
    ✓ • 0ms

## Activity

    $ sed -n '1,180p' main/src/com/google/refine/commands/column/AddColumnCommand.java
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.commands.column;
    
    import javax.servlet.http.HttpServletRequest;
    
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.commands.EngineDependentCommand;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Project;
    import com.google.refine.operations.cell.TextTransformOperation;
    import com.google.refine.operations.column.ColumnAdditionOperation;
    
    public class AddColumnCommand extends EngineDependentCommand {
    
        @Override
        protected AbstractOperation createOperation(Project project,
                HttpServletRequest request, EngineConfig engineConfig) throws Exception {
    
            String baseColumnName = request.getParameter("baseColumnName");
            String expression = request.getParameter("expression");
            String newColumnName = request.getParameter("newColumnName");
            int columnInsertIndex = Integer.parseInt(request.getParameter("columnInsertIndex"));
            String onError = request.getParameter("onError");
    
            return new ColumnAdditionOperation(
                    engineConfig,
                    baseColumnName,
                    expression,
                    TextTransformOperation.stringToOnError(onError),
                    newColumnName,
                    columnInsertIndex);
        }
    
    }
    ✓ • 0ms

## Activity

    $ sed -n '580,630p' main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
    /*
     * Create global menu
     */
      MenuSystem.appendTo(menu, [ "core/edit-column" ], [
          {
            id: "core/split-column",
            label: $.i18n('core-views/split-into-col'),
            icon: 'images/operations/split-columns.svg',
            click: doSplitColumn
          },
          {
            id: "core/join-column",
            label: $.i18n('core-views/join-col'),
            icon: 'images/operations/join-columns.svg',
            click : doJoinColumns
          },
          {},
          {
            id: "core/add-column",
            label: $.i18n('core-views/add-based-col'),
            icon: 'images/operations/add.svg',
            click: doAddColumn
          },
          {
            id: "core/add-column-by-fetching-urls",
            label: $.i18n('core-views/add-by-urls'),
            icon: 'images/operations/fetch-urls.svg',
            click: doAddColumnByFetchingURLs
          },
          {
            id: "core/add-column-by-reconciliation",
            label: $.i18n('core-views/add-col-recon-val'),
            icon: 'images/operations/data-extension.svg',
            click: doAddColumnByReconciliation
          },
          {},
          {
            id: "core/rename-column",
            label: $.i18n('core-views/rename-col'),
            icon: 'images/operations/rename.svg',
            click: doRenameColumn
          },
          {
            id: "core/remove-column",
            label: $.i18n('core-views/remove-col'),
            icon: 'images/operations/delete.svg',
            click: doRemoveColumn
          },
          {},
          {
            id: "core/move-column-to-beginning",
    ✓ • 0ms

## Activity

    $ sed -n '1,155p' main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
     * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
     * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
     * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
     */
    
    DataTableColumnHeaderUI.extendMenu(function(column, columnHeaderUI, menu) {
      var columnIndex = Refine.columnNameToColumnIndex(column.name);
      var doTextTransform = function(columnName, expression, onError, repeat, repeatCount, callbacks) {
          callbacks = callbacks || {};
            Refine.postCoreProcess(
              "text-transform",
              {
                columnName: columnName,
                onError: onError,
                repeat: repeat,
                repeatCount: repeatCount
              },
              { expression: expression },
              { cellsChanged: true, rowIdsPreserved: true },
              callbacks
            );
          };
    
      var doAddColumn = function() {
        var frame = $(
            DOM.loadHTML("core", "scripts/views/data-table/add-column-dialog.html")
            .replace("$EXPRESSION_PREVIEW_WIDGET$", ExpressionPreviewDialog.generateWidgetHtml()));
    
        var elmts = DOM.bind(frame);
        elmts.dialogHeader.text($.i18n('core-views/add-col-col')+" " + column.name);
    
        elmts.or_views_newCol.text($.i18n('core-views/new-col-name'));
        elmts.or_views_onErr.text($.i18n('core-views/on-error'));
        elmts.or_views_setBlank.text($.i18n('core-views/set-blank'));
        elmts.or_views_storeErr.text($.i18n('core-views/store-err'));
        elmts.or_views_copyVal.text($.i18n('core-views/copy-val'));
        elmts.okButton.html($.i18n('core-buttons/ok'));
        elmts.cancelButton.text($.i18n('core-buttons/cancel'));
    
        var level = DialogSystem.showDialog(frame);
        var dismiss = function() { DialogSystem.dismissUntil(level - 1); };
    
        var o = DataTableView.sampleVisibleRows(column);
        var previewWidget = new ExpressionPreviewDialog.Widget(
          elmts,
          column.cellIndex,
          o.rowIndices,
          o.values,
          null
        );
    
        elmts.cancelButton.on('click',dismiss);
        elmts.form.on('submit',function(event) {
          event.preventDefault();
          var columnName = jQueryTrim(elmts.columnNameInput[0].value);
          if (!columnName.length) {
            alert($.i18n('core-views/warning-col-name'));
            return;
          }
    
          Refine.postCoreProcess(
            "add-column",
            {
              baseColumnName: column.name,
              newColumnName: columnName,
              columnInsertIndex: columnIndex + 1,
              onError: $('input[name="create-column-dialog-onerror-choice"]:checked')[0].value
            },
            { expression: previewWidget.getExpression(true) },
            { modelsChanged: true, rowIdsPreserved: true, recordIdsPreserved: true },
            {
              onDone: function(o) {
                dismiss();
              }
            }
          );
        });
      };
    
      var doAddColumnByFetchingURLs = function() {
        var frame = $(
            DOM.loadHTML("core", "scripts/views/data-table/add-column-by-fetching-urls-dialog.html")
            .replace("$EXPRESSION_PREVIEW_WIDGET$", ExpressionPreviewDialog.generateWidgetHtml())
            .replace("$HTTP_HEADERS_WIDGET$", HttpHeadersDialog.generateWidgetHtml())
            );
    
        var elmts = DOM.bind(frame);
        elmts.dialogHeader.text($.i18n('core-views/add-col-fetch')+" " + column.name);
    
        elmts.or_views_newCol.text($.i18n('core-views/new-col-name'));
        elmts.or_views_throttle.text($.i18n('core-views/throttle-delay'));
        elmts.or_views_milli.text($.i18n('core-views/milli'));
        elmts.or_views_onErr.text($.i18n('core-views/on-error'));
        elmts.or_views_setBlank.text($.i18n('core-views/set-blank'));
        elmts.or_views_storeErr.text($.i18n('core-views/store-err'));
        elmts.or_views_cacheResponses.text($.i18n('core-views/cache-responses'));
        elmts.or_views_httpHeaders.text($.i18n('core-views/http-headers'));
        elmts.or_views_urlFetch.text($.i18n('core-views/url-fetch'));
        elmts.okButton.html($.i18n('core-buttons/ok'));
        elmts.cancelButton.text($.i18n('core-buttons/cancel'));
    
        var level = DialogSystem.showDialog(frame);
        var dismiss = function() { DialogSystem.dismissUntil(level - 1); };
    
        var o = DataTableView.sampleVisibleRows(column);
        var previewWidget = new ExpressionPreviewDialog.Widget(
          elmts,
          column.cellIndex,
          o.rowIndices,
          o.values,
          null
        );
    
    
        elmts.cancelButton.on('click',dismiss);
        elmts.form.on('submit',function(event) {
          event.preventDefault();
          var columnName = jQueryTrim(elmts.columnNameInput[0].value);
          if (!columnName.length) {
            alert($.i18n('core-views/warning-col-name'));
            return;
          }
          let delay = Number.parseInt(elmts.throttleDelayInput[0].value);
          if (Number.isNaN(delay) || delay < 0) {
            alert($.i18n('core-views/warning-throttle-delay-input'));
            return;
          }
    ✓ • 0ms

## Activity

    $ cat main/webapp/modules/core/scripts/views/data-table/add-column-dialog.html
    <div class="dialog-frame" style="min-width: 700px;">
      <div class="dialog-border">
        <div class="dialog-header" bind="dialogHeader"></div>
        <form bind="form">
        <div class="dialog-body" bind="dialogBody">
          <div class="grid-layout layout-normal layout-full"><table role="presentation" cols="2" style="width: 700px">
            <tr>
              <td width="1%" style="white-space: pre;"><label for="columnNameInputId" bind="or_views_newCol"></label></td>
              <td><input bind="columnNameInput" id="columnNameInputId" size="40" /></td>
            </tr>
            <tr>
              <td width="1%" style="white-space: pre;" bind="or_views_onErr"></td>
              <td>
                <input type="radio" name="create-column-dialog-onerror-choice" value="set-to-blank" checked id="$add-column-error-set-to-blank" />
                  <label for="$add-column-error-set-to-blank" bind="or_views_setBlank"></label>
                <input type="radio" name="create-column-dialog-onerror-choice" value="store-error" id="$add-column-error-store-error" />
                  <label for="$add-column-error-store-error" bind="or_views_storeErr"></label>
                <input type="radio" name="create-column-dialog-onerror-choice" value="keep-original" id="$add-column-error-keep-original" />
                  <label for="$add-column-error-keep-original" bind="or_views_copyVal"></label></td>
            </tr>
            <tr><td colspan="2">$EXPRESSION_PREVIEW_WIDGET$</td></tr>
          </table></div>
        </div>
        <div class="dialog-footer" bind="dialogFooter">
          <button class="button button-primary" type="submit" bind="okButton"></button>
          <button class="button" bind="cancelButton"></button>
        </div>
      </form>
      </div>
    </div>
    ✓ • 0ms

## Activity

    $ sed -n '1,150p' main/src/com/google/refine/commands/column/AddColumnByFetchingURLsCommand.java
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.commands.column;
    
    import java.util.Arrays;
    import java.util.List;
    
    import javax.servlet.http.HttpServletRequest;
    
    import com.fasterxml.jackson.databind.ObjectMapper;
    
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.commands.EngineDependentCommand;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Project;
    import com.google.refine.operations.cell.TextTransformOperation;
    import com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation;
    import com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation.HttpHeader;
    
    public class AddColumnByFetchingURLsCommand extends EngineDependentCommand {
    
        @Override
        protected AbstractOperation createOperation(Project project,
                HttpServletRequest request, EngineConfig engineConfig) throws Exception {
    
            String baseColumnName = request.getParameter("baseColumnName");
            String urlExpression = request.getParameter("urlExpression");
            String newColumnName = request.getParameter("newColumnName");
            int columnInsertIndex = Integer.parseInt(request.getParameter("columnInsertIndex"));
            int delay = Integer.parseInt(request.getParameter("delay"));
            String onError = request.getParameter("onError");
            boolean cacheResponses = Boolean.parseBoolean(request.getParameter("cacheResponses"));
            ObjectMapper mapper = new ObjectMapper();
            List<HttpHeader> headers = Arrays.asList(mapper.readValue(request.getParameter("httpHeaders"), HttpHeader[].class));
    
            return new ColumnAdditionByFetchingURLsOperation(
                    engineConfig,
                    baseColumnName,
                    urlExpression,
                    TextTransformOperation.stringToOnError(onError),
                    newColumnName,
                    columnInsertIndex,
                    delay,
                    cacheResponses,
                    headers);
        }
    
    }
    ✓ • 0ms

## Activity

    $ sed -n '1,130p' modules/grel/src/main/java/com/google/refine/util/DetectLanguageUtils.java
    
    package com.google.refine.util;
    
    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;
    
    import com.google.common.base.Optional;
    import com.optimaize.langdetect.LanguageDetector;
    import com.optimaize.langdetect.LanguageDetectorBuilder;
    import com.optimaize.langdetect.i18n.LdLocale;
    import com.optimaize.langdetect.ngram.NgramExtractors;
    import com.optimaize.langdetect.profiles.LanguageProfile;
    import com.optimaize.langdetect.profiles.LanguageProfileReader;
    import com.optimaize.langdetect.text.CommonTextObjectFactories;
    import com.optimaize.langdetect.text.TextObject;
    import com.optimaize.langdetect.text.TextObjectFactory;
    
    public class DetectLanguageUtils {
    
        private static List<LanguageProfile> languageProfiles = new ArrayList<>();
    
        public static Optional<LdLocale> detect(String text) throws IOException {
    
            // load the language profiles
            if (languageProfiles.isEmpty()) {
                languageProfiles = new LanguageProfileReader().readAllBuiltIn();
            }
    
            // build language detector
            LanguageDetector languageDetector = LanguageDetectorBuilder.create(NgramExtractors.standard()).withProfiles(languageProfiles)
                    .build();
    
            // create a text object factory
            TextObjectFactory textObjectFactory = CommonTextObjectFactories.forDetectingOnLargeText();
    
            // query the text for detection
            TextObject textObject = textObjectFactory.forText(text);
            Optional<LdLocale> lang = languageDetector.detect(textObject);
    
            return lang;
        }
    }
    ✓ • 0ms

## Activity

    $ sed -n '80,420p' main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java
    import com.google.refine.process.Process;
    import com.google.refine.util.HttpClient;
    
    public class ColumnAdditionByFetchingURLsOperation extends EngineDependentOperation {
    
        public static final class HttpHeader {
    
            @JsonProperty("name")
            final public String name;
            @JsonProperty("value")
            final public String value;
    
            @JsonCreator
            public HttpHeader(
                    @JsonProperty("name") String name,
                    @JsonProperty("value") String value) {
                this.name = name;
                this.value = value;
            }
        }
    
        final protected String _baseColumnName;
        final protected String _urlExpression;
        final protected OnError _onError;
    
        final protected String _newColumnName;
        final protected int _columnInsertIndex;
        final protected int _delay;
        final protected boolean _cacheResponses;
        final protected List<HttpHeader> _httpHeadersJson;
        private Header[] httpHeaders = new Header[0];
        private HttpClient _httpClient;
    
        @JsonCreator
        public ColumnAdditionByFetchingURLsOperation(
                @JsonProperty("engineConfig") EngineConfig engineConfig,
                @JsonProperty("baseColumnName") String baseColumnName,
                @JsonProperty("urlExpression") String urlExpression,
                @JsonProperty("onError") OnError onError,
                @JsonProperty("newColumnName") String newColumnName,
                @JsonProperty("columnInsertIndex") int columnInsertIndex,
                @JsonProperty("delay") int delay,
                @JsonProperty("cacheResponses") boolean cacheResponses,
                @JsonProperty("httpHeadersJson") List<HttpHeader> httpHeadersJson) {
            super(engineConfig);
    
            _baseColumnName = baseColumnName;
            _urlExpression = urlExpression;
            _onError = onError;
    
            _newColumnName = newColumnName;
            _columnInsertIndex = columnInsertIndex;
    
            _delay = delay;
            _cacheResponses = cacheResponses;
            _httpHeadersJson = httpHeadersJson;
    
            List<Header> headers = new ArrayList<Header>();
            if (_httpHeadersJson != null) {
                for (HttpHeader header : _httpHeadersJson) {
                    if (!isNullOrEmpty(header.name) && !isNullOrEmpty(header.value)) {
                        // TODO: Should we be checking headers against a whitelist here?
                        headers.add(new BasicHeader(header.name, header.value));
                    }
                }
            }
            httpHeaders = headers.toArray(httpHeaders);
            _httpClient = new HttpClient(_delay);
    
        }
    
        @Override
        public void validate() {
            super.validate();
            Validate.notNull(_baseColumnName, "Missing base column name");
            Validate.notNull(_urlExpression, "Missing URL expression");
            try {
                MetaParser.parse(_urlExpression);
            } catch (ParsingException e) {
                throw new IllegalArgumentException(String.format("Invalid expression '%s': %s", _urlExpression, e.getMessage()), e);
            }
            Validate.notNull(_onError, "Missing 'on error' behaviour");
            Validate.notNull(_newColumnName, "Missing new column name");
            Validate.isTrue(_columnInsertIndex >= 0, "Invalid column insert index");
        }
    
        @JsonProperty("newColumnName")
        public String getNewColumnName() {
            return _newColumnName;
        }
    
        @JsonProperty("columnInsertIndex")
        public int getColumnInsertIndex() {
            return _columnInsertIndex;
        }
    
        @JsonProperty("baseColumnName")
        public String getBaseColumnName() {
            return _baseColumnName;
        }
    
        @JsonProperty("urlExpression")
        public String getUrlExpression() {
            return _urlExpression;
        }
    
        @JsonProperty("onError")
        public OnError getOnError() {
            return _onError;
        }
    
        @JsonProperty("delay")
        public int getDelay() {
            return _delay;
        }
    
        @JsonProperty("httpHeadersJson")
        public List<HttpHeader> getHttpHeadersJson() {
            return _httpHeadersJson;
        }
    
        @JsonProperty("cacheResponses")
        public boolean getCacheResponses() {
            return _cacheResponses;
        }
    
        @Override
        protected String getBriefDescription(Project project) {
            return OperationDescription.column_addition_by_fetching_urls_brief(_newColumnName, _columnInsertIndex, _baseColumnName,
                    _urlExpression);
        }
    
        protected String createDescription(Column column, List<CellAtRow> cellsAtRows) {
            return OperationDescription.column_addition_by_fetching_urls_desc(_newColumnName, cellsAtRows.size(), column.getName(),
                    _urlExpression);
        }
    
        @Override
        public Optional<Set<String>> getColumnDependenciesWithoutEngine() {
            try {
                Evaluable evaluable = MetaParser.parse(_urlExpression);
                return evaluable.getColumnDependencies(Optional.of(_baseColumnName));
            } catch (ParsingException e) {
                return Optional.empty();
            }
        }
    
        @Override
        public Optional<ColumnsDiff> getColumnsDiff() {
            return Optional.of(ColumnsDiff.builder().addColumn(_newColumnName, _baseColumnName).build());
        }
    
        @Override
        public ColumnAdditionByFetchingURLsOperation renameColumns(Map<String, String> newColumnNames) {
            Optional<String> renamedExpression = ExpressionRenamingUtils.renameExpressionIfNeeded(
                    _urlExpression,
                    Optional.of(_baseColumnName),
                    newColumnNames);
            if (renamedExpression.isEmpty()) {
                return this;
            }
            return new ColumnAdditionByFetchingURLsOperation(
                    _engineConfig.renameColumnDependencies(newColumnNames),
                    newColumnNames.getOrDefault(_baseColumnName, _baseColumnName),
                    renamedExpression.get(),
                    _onError,
                    newColumnNames.getOrDefault(_newColumnName, _newColumnName),
                    _columnInsertIndex,
                    _delay,
                    _cacheResponses,
                    _httpHeadersJson);
        }
    
        @Override
        public Process createProcess(Project project, Properties options) throws Exception {
            Engine engine = createEngine(project);
            engine.initializeFromConfig(_engineConfig);
    
            Evaluable eval = MetaParser.parse(_urlExpression);
    
            return new ColumnAdditionByFetchingURLsProcess(
                    project,
                    engine,
                    eval,
                    getBriefDescription(null),
                    _cacheResponses);
        }
    
        public class ColumnAdditionByFetchingURLsProcess extends LongRunningProcess implements Runnable {
    
            final protected Project _project;
            final protected Engine _engine;
            final protected Evaluable _eval;
            final protected long _historyEntryID;
            protected int _cellIndex;
            protected LoadingCache<String, Serializable> _urlCache;
    
            public ColumnAdditionByFetchingURLsProcess(
                    Project project,
                    Engine engine,
                    Evaluable eval,
                    String description,
                    boolean cacheResponses) {
                super(description);
                _project = project;
                _engine = engine;
                _eval = eval;
                _historyEntryID = HistoryEntry.allocateID();
                _urlCache = null;
                if (cacheResponses) {
                    _urlCache = CacheBuilder.newBuilder()
                            .maximumSize(2048)
                            .expireAfterWrite(10, TimeUnit.MINUTES)
                            .build(
                                    new CacheLoader<String, Serializable>() {
    
                                        public Serializable load(String urlString) throws Exception {
                                            Serializable result = fetch(urlString, httpHeaders);
                                            if (result == null) {
                                                // the load method should not return any null value
                                                throw new Exception("null result returned by fetch");
                                            }
                                            return result;
                                        }
                                    });
                }
            }
    
            @Override
            protected Runnable getRunnable() {
                return this;
            }
    
            @Override
            public void run() {
                Column column = _project.columnModel.getColumnByName(_baseColumnName);
                if (column == null) {
                    _project.processManager.onFailedProcess(this, new Exception("No column named " + _baseColumnName));
                    return;
                }
                if (_project.columnModel.getColumnByName(_newColumnName) != null) {
                    _project.processManager.onFailedProcess(this, new Exception("Another column already named " + _newColumnName));
                    return;
                }
    
                List<CellAtRow> urls = new ArrayList<CellAtRow>(_project.rows.size());
    
                FilteredRows filteredRows = _engine.getAllFilteredRows();
                filteredRows.accept(_project, createRowVisitor(urls));
    
                int count = urls.size();
                List<CellAtRow> responseBodies = new ArrayList<CellAtRow>(count);
                int i = 0;
                for (CellAtRow urlData : urls) {
                    String urlString = urlData.cell.value.toString();
    
                    Serializable response = null;
                    if (_urlCache != null) {
                        response = cachedFetch(urlString);
                    } else {
                        response = fetch(urlString, httpHeaders);
                    }
    
                    if (response != null) {
                        CellAtRow cellAtRow = new CellAtRow(
                                urlData.row,
                                new Cell(response, null));
    
                        responseBodies.add(cellAtRow);
                    }
    
                    _progress = i++ * 100 / count;
    
                    if (_canceled) {
                        break;
                    }
                }
    
                if (!_canceled) {
                    HistoryEntry historyEntry = new HistoryEntry(
                            _historyEntryID,
                            _project,
                            _description,
                            ColumnAdditionByFetchingURLsOperation.this,
                            new ColumnAdditionChange(
                                    _newColumnName,
                                    _columnInsertIndex,
                                    responseBodies));
    
                    _project.history.addEntry(historyEntry);
                    _project.processManager.onDoneProcess(this);
                }
            }
    
            Serializable cachedFetch(String urlString) {
                try {
                    return _urlCache.get(urlString);
                } catch (Exception e) {
                    return null;
                }
            }
    
            Serializable fetch(String urlString, Header[] headers) {
                try { // HttpClients.createDefault()) {
                    try {
                        return _httpClient.getAsString(urlString, headers);
                    } catch (IOException e) {
                        return _onError == OnError.StoreError ? new EvalError(e) : null;
                    }
                } catch (Exception e) {
                    return _onError == OnError.StoreError ? new EvalError(e.getMessage()) : null;
                }
            }
    
            RowVisitor createRowVisitor(List<CellAtRow> cellsAtRows) {
                return new RowVisitor() {
    
                    int cellIndex;
                    Properties bindings;
                    List<CellAtRow> cellsAtRows;
    
                    public RowVisitor init(List<CellAtRow> cellsAtRows) {
                        Column column = _project.columnModel.getColumnByName(_baseColumnName);
    
                        this.cellIndex = column.getCellIndex();
                        this.bindings = ExpressionUtils.createBindings(_project);
                        this.cellsAtRows = cellsAtRows;
                        return this;
                    }
    
                    @Override
                    public void start(Project project) {
                        // nothing to do
                    }
    
                    @Override
                    public void end(Project project) {
                        // nothing to do
                    }
    
                    @Override
    ✓ • 0ms

## Activity

    $ rg -n 'refine.ini|REFINE_.*URL|add_option "-Drefine' refine | head -70
    31:    -c <path>                     Path to refine.ini file. Default: ./refine.ini.
    306:    add_option "-Drefine.headless=true"
    307:    add_option "-Drefine.socket=/tmp/openrefine_test.sock"
    356:    add_option "-Drefine.headless=true"
    357:    add_option "-Drefine.autoreload=false"
    384:    CYPRESS_RUN_CMD="yarn run cypress run --spec "$CYPRESS_SPECS" --browser $CYPRESS_BROWSER  --headless --quiet --reporter list --env DISABLE_PROJECT_CLEANUP=1,OPENREFINE_URL=http://$REFINE_HOST_INTERNAL:$REFINE_PORT"
    461:        add_option "-Drefine.autoreload=true" "-Dbutterfly.autoreload=true"
    469:        add_option "-Drefine.data_dir=$REFINE_DATA_DIR"
    473:        add_option "-Drefine.webapp=$REFINE_WEBAPP"
    477:        add_option "-Drefine.socket=$REFINE_SOCKET"
    481:        add_option "-Drefine.port=$REFINE_PORT"
    485:        add_option "-Drefine.interface=$REFINE_INTERFACE"
    489:        add_option "-Drefine.host=$REFINE_HOST"
    493:        add_option "-Drefine.autosave=$REFINE_AUTOSAVE_PERIOD"
    565:  REFINE_INI_PATH=refine.ini
    639:add_option "-Drefine.max_form_content_size=$REFINE_MAX_FORM_CONTENT_SIZE"
    697:add_option "-Drefine.verbosity=$REFINE_VERBOSITY"
    ✓ • 0ms

## Activity

    $ rg -n 'AddColumnCommand|ColumnAdditionByFetchingURLsOperation|add-column-by-fetching-urls' main/src main/webapp/modules/core/scripts | head -80
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:110:        DOM.loadHTML("core", "scripts/views/data-table/add-column-by-fetching-urls-dialog.html")
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:157:        "add-column-by-fetching-urls",
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:604:        id: "core/add-column-by-fetching-urls",
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:83:public class ColumnAdditionByFetchingURLsOperation extends EngineDependentOperation {
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:114:    public ColumnAdditionByFetchingURLsOperation(
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:233:    public ColumnAdditionByFetchingURLsOperation renameColumns(Map<String, String> newColumnNames) {
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:241:        return new ColumnAdditionByFetchingURLsOperation(
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:363:                        ColumnAdditionByFetchingURLsOperation.this,
    main/src/com/google/refine/commands/column/AddColumnCommand.java:45:public class AddColumnCommand extends EngineDependentCommand {
    main/src/com/google/refine/commands/column/AddColumnByFetchingURLsCommand.java:48:import com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation;
    main/src/com/google/refine/commands/column/AddColumnByFetchingURLsCommand.java:49:import com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation.HttpHeader;
    main/src/com/google/refine/commands/column/AddColumnByFetchingURLsCommand.java:67:        return new ColumnAdditionByFetchingURLsOperation(
    ✓ • 0ms

## Activity

    $ rg -n 'add-column-by-fetching-urls|AddColumnByFetchingURLsCommand|registerOperation.*ColumnAddition|ColumnAdditionByFetchingURLsOperation.class' main modules | head -60
    main/src/com/google/refine/commands/column/AddColumnByFetchingURLsCommand.java:51:public class AddColumnByFetchingURLsCommand extends EngineDependentCommand {
    main/tests/server/src/com/google/refine/operations/column/ColumnAdditionOperationTests.java:77:        OperationRegistry.registerOperation(getCoreModule(), "column-addition", ColumnAdditionOperation.class);
    main/tests/server/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperationTests.java:130:                ColumnAdditionByFetchingURLsOperation.class);
    main/tests/server/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperationTests.java:144:        TestUtils.isSerializedTo(ParsingUtilities.mapper.readValue(json, ColumnAdditionByFetchingURLsOperation.class), json);
    main/tests/server/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperationTests.java:149:        AbstractOperation op = ParsingUtilities.mapper.readValue(json, ColumnAdditionByFetchingURLsOperation.class);
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:110:        DOM.loadHTML("core", "scripts/views/data-table/add-column-by-fetching-urls-dialog.html")
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:157:        "add-column-by-fetching-urls",
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:604:        id: "core/add-column-by-fetching-urls",
    main/webapp/modules/core/MOD-INF/controller.js:111:  RS.registerCommand(module, "add-column-by-fetching-urls", new Packages.com.google.refine.commands.column.AddColumnByFetchingURLsCommand());
    main/webapp/modules/core/MOD-INF/controller.js:171:  OR.registerOperation(module, "column-addition", Packages.com.google.refine.operations.column.ColumnAdditionOperation);
    main/webapp/modules/core/MOD-INF/controller.js:181:  OR.registerOperation(module, "column-addition-by-fetching-urls", Packages.com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation);
    ✓ • 0ms

## Activity

    $ rg -n 'postCoreProcess|postCoreCommand|/command/core/|Refine.get' main/webapp/modules/core/scripts/dialogs/add-column-by-reconciliation.js main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js | head -45
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:38:        Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:89:      Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:156:      Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:218:    Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:251:        Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:282:    Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:369:      Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:422:          Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:470:        Refine.postCoreProcess(
    ✓ • 0ms

## Activity

    $ sed -n '1,130p' main/src/com/google/refine/commands/EngineDependentCommand.java; sed -n '1,110p' main/src/com/google/refine/commands/Command.java; sed -n '1,100p' main/src/com/google/refine/process/LongRunningProcess.java; sed -n '420,455p' main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java; rg -n 'sendResponse\(|respond\(' main/src/com/google/refine/commands/column | head
    sed: can't read main/src/com/google/refine/commands/EngineDependentCommand.java: No such file or directory
    sed: can't read main/src/com/google/refine/commands/Command.java: No such file or directory
    sed: can't read main/src/com/google/refine/process/LongRunningProcess.java: No such file or directory
                    @Override
                    public boolean visit(Project project, int rowIndex, Row row) {
                        Cell cell = row.getCell(cellIndex);
                        Cell newCell = null;
    
                        ExpressionUtils.bind(bindings, row, rowIndex, _baseColumnName, cell);
    
                        Object o = _eval.evaluate(bindings);
                        if (o != null) {
                            if (o instanceof Cell) {
                                newCell = (Cell) o;
                            } else if (o instanceof WrappedCell) {
                                newCell = ((WrappedCell) o).cell;
                            } else {
                                Serializable v = ExpressionUtils.wrapStorable(o);
                                if (ExpressionUtils.isNonBlankData(v)) {
                                    newCell = new Cell(v.toString(), null);
                                }
                            }
                        }
    
                        if (newCell != null) {
                            cellsAtRows.add(new CellAtRow(rowIndex, newCell));
                        }
    
                        return false;
                    }
                }.init(cellsAtRows);
            }
        }
    
    }
    ✓ • 0ms

## Activity

    $ rg --files | rg '/(EngineDependentCommand|LongRunningProcess|Command)\.java$|refine\.ini' | head -30
    refine.ini
    modules/core/src/main/java/com/google/refine/commands/Command.java
    modules/core/src/main/java/com/google/refine/commands/EngineDependentCommand.java
    modules/core/src/main/java/com/google/refine/process/LongRunningProcess.java
    ✓ • 0ms

## Assistant

The existing URL-fetch column operation gives us the cancellable, atomic history pattern this needs. I’m using that pattern and adding a dedicated LibreTranslate client for readiness checks, preview, and translation.

## Activity

    $ cat modules/core/src/main/java/com/google/refine/commands/EngineDependentCommand.java; sed -n '1,150p' modules/core/src/main/java/com/google/refine/commands/Command.java; cat modules/core/src/main/java/com/google/refine/process/LongRunningProcess.java; sed -n '550,580p' refine; sed -n '460,505p' refine; cat refine.ini
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.commands;
    
    import java.io.IOException;
    import java.util.Properties;
    
    import javax.servlet.ServletException;
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Project;
    import com.google.refine.process.Process;
    
    /**
     * Convenient super class for commands that perform abstract operations on only the filtered rows based on the faceted
     * browsing engine's configuration on the client side.
     *
     * The engine's configuration is passed over as a POST body parameter. It is retrieved, de-serialized, and used to
     * construct the abstract operation. The operation is then used to construct a process. The process is then queued for
     * execution. If the process is not long running and there is no other queued process, then it gets executed right away,
     * resulting in some change to the history. Otherwise, it is pending. The client side can decide how to update its UI
     * depending on whether the process is done or still pending.
     *
     * Note that there are interactions on the client side that change only individual cells or individual rows (such as
     * starring one row or editing the text of one cell). These interactions do not depend on the faceted browsing engine's
     * configuration, and so they don't invoke commands that subclass this class. See AnnotateOneRowCommand and
     * EditOneCellCommand as examples.
     */
    abstract public class EngineDependentCommand extends Command {
    
        @Override
        public void doPost(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            if (!hasValidCSRFToken(request)) {
                respondCSRFError(response);
                return;
            }
    
            try {
                Project project = getProject(request);
    
                AbstractOperation op = createOperation(project, request, getEngineConfig(request));
                op.validate();
                Process process = op.createProcess(project, new Properties());
    
                performProcessAndRespond(request, response, project, process);
            } catch (Exception e) {
                respondException(response, e);
            }
        }
    
        abstract protected AbstractOperation createOperation(
                Project project, HttpServletRequest request, EngineConfig engineConfig) throws Exception;
    }
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.commands;
    
    import java.io.IOException;
    import java.io.PrintWriter;
    import java.io.StringWriter;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;
    import java.util.Properties;
    import java.util.regex.Pattern;
    
    import javax.servlet.ServletException;
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    
    import com.fasterxml.jackson.annotation.JsonProperty;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    
    import com.google.refine.ProjectManager;
    import com.google.refine.ProjectMetadata;
    import com.google.refine.RefineServlet;
    import com.google.refine.browsing.Engine;
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.history.HistoryEntry;
    import com.google.refine.model.Project;
    import com.google.refine.process.Process;
    import com.google.refine.util.ParsingUtilities;
    
    /**
     * The super class of all calls that the client side can invoke, most of which are AJAX calls.
     */
    public abstract class Command {
    
        final static protected Logger logger = LoggerFactory.getLogger("command");
    
        final static public CSRFTokenFactory csrfFactory = new CSRFTokenFactory(3600, 32);
    
        protected RefineServlet servlet;
    
        public void init(RefineServlet servlet) {
            this.servlet = servlet;
        }
    
        public void doPost(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
    
            throw new UnsupportedOperationException();
        }
    
        public void doGet(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
    
            throw new UnsupportedOperationException();
        }
    
        public void doHead(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
    
            throw new UnsupportedOperationException();
        }
    
        public void doPut(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
    
            throw new UnsupportedOperationException();
        }
    
        public void doDelete(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
    
            throw new UnsupportedOperationException();
        }
    
        /**
         * Whether each request to this command should be logged. For some commands that can get called too frequently, such
         * as GetProcessesCommand, logging is very distracting.
         */
        public boolean logRequests() {
            return true;
        }
    
        /**
         * Utility function to get the browsing engine's configuration as a JSON object from the "engine" request parameter,
         * most often in the POST body.
         *
         * @param request
         * @return
         */
        static protected EngineConfig getEngineConfig(HttpServletRequest request) {
            if (request == null) {
                throw new IllegalArgumentException("parameter 'request' should not be null");
            }
    
            String json = request.getParameter("engine");
            if (json == null) {
                return null; // TODO returning a default value or throwing an exception would be better
            }
            try {
                return EngineConfig.deserialize(json);
            } catch (IllegalArgumentException e) {
                return null; // TODO throwing an exception would be better
            }
        }
    
        /**
         * Utility function to reconstruct the browsing engine from the "engine" request parameter, most often in the POST
         * body.
         *
         * @param request
         * @param project
         * @return
         * @throws Exception
         */
        static protected Engine getEngine(HttpServletRequest request, Project project)
                throws Exception {
            if (request == null) {
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.process;
    
    import com.fasterxml.jackson.annotation.JsonIgnore;
    import com.fasterxml.jackson.annotation.JsonProperty;
    
    import com.google.refine.history.HistoryEntry;
    
    abstract public class LongRunningProcess extends Process {
    
        @JsonProperty("description")
        final protected String _description;
        @JsonIgnore
        protected ProcessManager _manager;
        @JsonIgnore
        protected Thread _thread;
        @JsonProperty("progress")
        protected int _progress; // out of 100
        @JsonIgnore
        protected boolean _canceled;
    
        protected LongRunningProcess(String description) {
            _description = description;
        }
    
        @Override
        public void cancel() {
            _canceled = true;
            if (_thread != null && _thread.isAlive()) {
                _thread.interrupt();
            }
        }
    
        @JsonProperty("status")
        public String getStatus() {
            return _thread == null ? "pending" : (_thread.isAlive() ? "running" : "done");
        }
    
        @Override
        public boolean isImmediate() {
            return false;
        }
    
        @Override
        public boolean isRunning() {
            return _thread != null && _thread.isAlive();
        }
    
        @Override
        public boolean isDone() {
            return _thread != null && !_thread.isAlive();
        }
    
        @Override
        public HistoryEntry performImmediate() {
            throw new RuntimeException("Not an immediate process");
        }
    
        @Override
        public void startPerforming(ProcessManager manager) {
            if (_thread == null) {
                _manager = manager;
    
                _thread = new Thread(getRunnable());
                _thread.start();
            }
        }
    
        abstract protected Runnable getRunnable();
    }
        SEP=";"
    fi
    
    # ----- Check for custom ini file /c option  ---------------------------------
    args=()
    while [ $# -ne 0 ] ; do
      case "$1" in
        -c) REFINE_INI_PATH="$2"; shift 2; continue;;
        *) args+=("$1"); shift;;
      esac
    done
    
    # -- Read ini file ------------------------------------------------------------
    
    if [ -z $REFINE_INI_PATH ]; then
      REFINE_INI_PATH=refine.ini
    fi
    
    if [ ! -f "$REFINE_INI_PATH" ]; then
      error "$REFINE_INI_PATH is not a valid filename"
    fi
    
    echo "Using ${REFINE_INI_PATH} for configuration"
    load_configs $REFINE_INI_PATH
    
    # ----- Parse the command line args -------------------------------------------
    for ((i=0; i<${#args[@]}; i+=1)); do
      arg="${args[i]}"
      case "$arg" in
        -h) usage;;
        -s) ((i+=1)); REFINE_SOCKET="${args[i]}"; continue;;
        if [ -d $REFINE_CLASSES_DIR ] ; then
            add_option "-Drefine.autoreload=true" "-Dbutterfly.autoreload=true"
        fi
    
        if [ "$OS" = "macosx" ] ; then
            add_option '-Xdock:icon=graphics/icon/openrefine.icns'
        fi
    
        if [ "$REFINE_DATA_DIR" ] ; then
            add_option "-Drefine.data_dir=$REFINE_DATA_DIR"
        fi
    
        if [ "$REFINE_WEBAPP" ] ; then
            add_option "-Drefine.webapp=$REFINE_WEBAPP"
        fi
    
        if [ "$REFINE_SOCKET" ] ; then
            add_option "-Drefine.socket=$REFINE_SOCKET"
        fi
    
        if [ "$REFINE_PORT" ] ; then
            add_option "-Drefine.port=$REFINE_PORT"
        fi
    
        if [ "$REFINE_INTERFACE" ] ; then
            add_option "-Drefine.interface=$REFINE_INTERFACE"
        fi
    
        if [ "$REFINE_HOST" ] ; then
            add_option "-Drefine.host=$REFINE_HOST"
        fi
    
        if [ "$REFINE_AUTOSAVE_PERIOD" ] ; then
            add_option "-Drefine.autosave=$REFINE_AUTOSAVE_PERIOD"
        fi
    
        CLASSPATH="$REFINE_CLASSES_DIR${SEP}$REFINE_LIB_DIR/*"
    
        RUN_CMD=("$JAVA" -cp "$CLASSPATH" "${OPTS[@]}" "com.google.refine.Refine")
    
        echo ""
    
        if [ -z "$FORK" ] ; then
            exec "${RUN_CMD[@]}"
        else
            "${RUN_CMD[@]}" &
    # NOTE: This file is not read if you run the Refine executable directly
    # It is only read of you use the refine shell script or refine.bat
    
    # FOR DEVELOPERS: you can copy refine.ini and rename it to refine-dev.ini
    # Configurations in refine.ini will be ignored if refine-dev.ini exists
    # refine-dev.ini won't be tracked by Git, so feel free to put your custom configurations in it
    
    no_proxy="localhost,127.0.0.1"
    #REFINE_PORT=3334
    #REFINE_INTERFACE=127.0.0.1
    #REFINE_HOST=mymachine.local
    
    #REFINE_WEBAPP=main\webapp
    
    # Maximum JVM heap (memory) and max form size allocations
    #REFINE_MAX_FORM_CONTENT_SIZE=1048576
    REFINE_MEMORY=1400M
    
    # Initial (and minimum) size of Java heap
    REFINE_MIN_MEMORY=1400M
    
    # Some sample configurations. These have no defaults.
    #JAVA_HOME=C:\Program Files\Java\jdk1.8.0_151
    # Use a single JAVA_OPTIONS that includes any JVM options you need upon OpenRefine startup
    #JAVA_OPTIONS=-XX:+UseParallelGC -verbose:gc -Drefine.headless=true -Drefine.data_dir=C:\Users\user\AppData\Roaming\OpenRefine -Drefine.display.new.version.notice=true
    
    # Uncomment to increase autosave period to 60 mins (default: 5 minutes)
    # for better performance of long-lasting transformations (but increased risk of data loss)
    #REFINE_AUTOSAVE_PERIOD=60
    
    # Google Data OAuth configuration for developers
    # (NOTE: This is only needed for developers. Users of released versions can ignore this)
    # To get your credentials, please see the instructions on the wiki:
    #   https://github.com/OpenRefine/OpenRefine/wiki/Google-Extension
    #GDATA_CLIENT_ID=your_client_id
    #GDATA_CLIENT_SECRET=your_client_secret
    #GDATA_API_KEY=your API key
    ✓ • 0ms

## Activity

    $ rg -n 'respondJSON|respond.*JSON|respondException' modules/core/src/main/java/com/google/refine/commands/Command.java | head -30; rg -n 'getAllFilteredRows|processManager.onFailedProcess' main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java; rg -n 'postCoreCommand\(' main/webapp/modules/core/scripts | head -20
    322:            respondJSON(response, new HistoryEntryResponse(historyEntry));
    342:        respondJSON(response, Map.of("code", "pending"));
    372:    public static void respondJSON(HttpServletResponse response, Object o)
    375:        respondJSON(response, o, new Properties());
    380:    static protected void respondJSON(
    385:        HttpUtilities.respondJSON(response, o, options);
    413:        respondJSON(response, responseJSON);
    416:    static protected void respondException(HttpServletResponse response, Exception e)
    461:        respondJSON(response, Map.of("status", "error", "errors", exceptions));
    317:                _project.processManager.onFailedProcess(this, new Exception("No column named " + _baseColumnName));
    321:                _project.processManager.onFailedProcess(this, new Exception("Another column already named " + _newColumnName));
    327:            FilteredRows filteredRows = _engine.getAllFilteredRows();
    ✓ • 0ms

## Activity

    file changes: Completed · 1 changes
    Add: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/operations/column/LibreTranslateClient.java
    package com.google.refine.operations.column;
    
    import java.io.IOException;
    import java.net.URI;
    import java.net.http.HttpClient;
    import java.net.http.HttpRequest;
    import java.net.http.HttpResponse;
    import java.time.Duration;
    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;
    
    import com.fasterxml.jackson.databind.JsonNode;
    import com.google.refine.util.ParsingUtilities;
    
    /** A client for a LibreTranslate installation on the same computer as OpenRefine. */
    public class LibreTranslateClient {
    
        private final URI endpoint;
        private final HttpClient client;
        private final Duration timeout;
        public final int batchSize;
        private final int retries;
    
        public LibreTranslateClient() {
            endpoint = URI.create(System.getProperty("refine.libretranslate.url", "http://127.0.0.1:5000"));
            String host = endpoint.getHost();
            if (!"http".equals(endpoint.getScheme()) || host == null
                    || !(host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]") || host.equals("::1"))
                    || endpoint.getRawUserInfo() != null || endpoint.getRawQuery() != null || endpoint.getRawFragment() != null) {
                throw new IllegalArgumentException("LibreTranslate URL must be a local HTTP endpoint");
            }
            timeout = Duration.ofSeconds(Integer.getInteger("refine.libretranslate.timeout", 30));
            batchSize = Integer.getInteger("refine.libretranslate.batch_size", 20);
            retries = Integer.getInteger("refine.libretranslate.retries", 2);
            if (batchSize < 1 || timeout.isNegative() || timeout.isZero() || retries < 0) {
                throw new IllegalArgumentException("Invalid LibreTranslate configuration");
            }
            client = HttpClient.newBuilder().connectTimeout(timeout).build();
        }
    
        private JsonNode request(String path, Object body) throws IOException, InterruptedException {
            HttpRequest.Builder builder = HttpRequest.newBuilder(endpoint.resolve(path)).timeout(timeout)
                    .header("Accept", "application/json");
            if (body == null) {
                builder.GET();
            } else {
                builder.header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(ParsingUtilities.mapper.writeValueAsString(body)));
            }
            IOException failure = null;
            for (int attempt = 0; attempt <= retries; attempt++) {
                HttpResponse<String> response;
                try {
                    response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                } catch (IOException e) {
                    failure = e;
                    if (attempt < retries) {
                        Thread.sleep(500L * (attempt + 1));
                        continue;
                    }
                    throw new IOException("LibreTranslate server connection lost", e);
                }
                if (response.statusCode() == 429 || response.statusCode() >= 500) {
                    failure = new IOException("LibreTranslate server returned HTTP " + response.statusCode());
                    if (attempt < retries) {
                        Thread.sleep(500L * (attempt + 1));
                        continue;
                    }
                    throw failure;
                }
                JsonNode json = ParsingUtilities.mapper.readTree(response.body());
                if (response.statusCode() >= 400) {
                    throw new TranslationException(json.path("error").asText("HTTP " + response.statusCode()));
                }
                return json;
            }
            throw failure;
        }
    
        public Map<String, List<String>> languages() throws IOException, InterruptedException {
            JsonNode json = request("languages", null);
            Map<String, List<String>> result = new HashMap<>();
            if (!json.isArray()) {
                throw new IOException("Invalid LibreTranslate languages response");
            }
            for (JsonNode language : json) {
                String code = language.path("code").asText();
                if (!code.matches("[a-z]{2}")) {
                    continue;
                }
                List<String> targets = new ArrayList<>();
                for (JsonNode target : language.path("targets")) {
                    if (target.asText().matches("[a-z]{2}")) {
                        targets.add(target.asText());
                    }
                }
                if (!targets.contains(code)) {
                    targets.add(code);
                }
                result.put(code, targets);
            }
            return result;
        }
    
        public int charLimit() throws IOException, InterruptedException {
            JsonNode limit = request("frontend/settings", null).path("charLimit");
            if (!limit.isInt() || limit.intValue() < -1) {
                throw new IOException("LibreTranslate did not report a usable character limit");
            }
            return limit.intValue();
        }
    
        public List<String> translate(List<String> texts, String source, String target)
                throws IOException, InterruptedException {
            JsonNode json = request("translate", Map.of("q", texts, "source", source, "target", target, "format", "text"));
            JsonNode translated = json.path("translatedText");
            if (!translated.isArray() || translated.size() != texts.size()) {
                throw new IOException("Invalid LibreTranslate translation response");
            }
            List<String> result = new ArrayList<>();
            for (JsonNode item : translated) {
                result.add(item.asText());
            }
            return result;
        }
    
        public static class TranslationException extends IOException {
            public TranslationException(String message) {
                super(message);
            }
        }
    }

## Activity

    file changes: Completed · 1 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/operations/column/LibreTranslateClient.java
    @@ -11,3 +11,7 @@
     import java.util.List;
    +import java.util.Locale;
     import java.util.Map;
    +import java.util.Set;
    +import java.util.Arrays;
    +import java.util.HashSet;
     
    @@ -84,2 +88,3 @@
             Map<String, List<String>> result = new HashMap<>();
    +        Set<String> isoCodes = new HashSet<>(Arrays.asList(Locale.getISOLanguages()));
             if (!json.isArray()) {
    @@ -89,3 +94,3 @@
                 String code = language.path("code").asText();
    -            if (!code.matches("[a-z]{2}")) {
    +            if (!isoCodes.contains(code)) {
                     continue;
    @@ -94,3 +99,3 @@
                 for (JsonNode target : language.path("targets")) {
    -                if (target.asText().matches("[a-z]{2}")) {
    +                if (isoCodes.contains(target.asText())) {
                         targets.add(target.asText());

## Activity

    $ rg -n 'import .*EvalError|new Cell\(.*EvalError' main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java main/src/com/google/refine/operations/column/ColumnAdditionOperation.java; sed -n '255,280p' main/src/com/google/refine/operations/column/ColumnAdditionOperation.java; rg -n 'Refine.postCoreProcess =|postCoreProcess:|postCoreProcess\(' main/webapp/modules/core/scripts/refine.js main/webapp/modules/core/scripts | head
    main/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperation.java:61:import com.google.refine.expr.EvalError;
                                } else if (_onError == OnError.KeepOriginal) {
                                    v = cell != null ? cell.value : null;
                                }
                            }
    
                            if (v != null) {
                                newCell = new Cell(v, null);
                            }
                        }
                    }
    
                    if (newCell != null) {
                        cellsAtRows.add(new CellAtRow(rowIndex, newCell));
                    }
    
                    return false;
                }
            }.init(column.getCellIndex(), bindings, cellsAtRows, eval);
        }
    }
    rg: main/webapp/modules/core/scripts/refine.js: No such file or directory (os error 2)
    main/webapp/modules/core/scripts/project.js:387:Refine.postCoreProcess = function(command, params, body, updateOptions, callbacks) {
    main/webapp/modules/core/scripts/project/history-panel.js:172:  Refine.postCoreProcess(
    main/webapp/modules/core/scripts/project/process-panel.js:129:    Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:38:        Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:89:      Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:156:      Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:218:    Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:251:        Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:282:    Refine.postCoreProcess(
    main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js:369:      Refine.postCoreProcess(
    ✓ • 0ms

## Activity

    file changes: Completed · 1 changes
    Add: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    package com.google.refine.operations.column;
    
    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.HashMap;
    import java.util.List;
    import java.util.Map;
    import java.util.Optional;
    import java.util.Properties;
    import java.util.Set;
    
    import com.fasterxml.jackson.annotation.JsonCreator;
    import com.fasterxml.jackson.annotation.JsonProperty;
    import com.google.refine.browsing.Engine;
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.browsing.RowVisitor;
    import com.google.refine.expr.EvalError;
    import com.google.refine.history.HistoryEntry;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Cell;
    import com.google.refine.model.Column;
    import com.google.refine.model.ColumnsDiff;
    import com.google.refine.model.Project;
    import com.google.refine.model.Row;
    import com.google.refine.model.changes.CellAtRow;
    import com.google.refine.model.changes.ColumnAdditionChange;
    import com.google.refine.operations.EngineDependentOperation;
    import com.google.refine.operations.OnError;
    import com.google.refine.process.LongRunningProcess;
    import com.google.refine.process.Process;
    import com.google.refine.util.DetectLanguageUtils;
    
    public class ColumnAdditionByTranslationOperation extends EngineDependentOperation {
    
        private final String baseColumnName;
        private final String newColumnName;
        private final int columnInsertIndex;
        private final String source;
        private final String target;
        private final OnError onError;
    
        @JsonCreator
        public ColumnAdditionByTranslationOperation(
                @JsonProperty("engineConfig") EngineConfig engineConfig,
                @JsonProperty("baseColumnName") String baseColumnName,
                @JsonProperty("newColumnName") String newColumnName,
                @JsonProperty("columnInsertIndex") int columnInsertIndex,
                @JsonProperty("source") String source,
                @JsonProperty("target") String target,
                @JsonProperty("onError") OnError onError) {
            super(engineConfig);
            this.baseColumnName = baseColumnName;
            this.newColumnName = newColumnName;
            this.columnInsertIndex = columnInsertIndex;
            this.source = source;
            this.target = target;
            this.onError = onError;
        }
    
        @Override
        public void validate() {
            super.validate();
            if (baseColumnName == null || newColumnName == null || newColumnName.isBlank() || columnInsertIndex < 0
                    || source == null || target == null || onError == null) {
                throw new IllegalArgumentException("Missing translation column parameters");
            }
        }
    
        @JsonProperty("baseColumnName") public String getBaseColumnName() { return baseColumnName; }
        @JsonProperty("newColumnName") public String getNewColumnName() { return newColumnName; }
        @JsonProperty("columnInsertIndex") public int getColumnInsertIndex() { return columnInsertIndex; }
        @JsonProperty("source") public String getSource() { return source; }
        @JsonProperty("target") public String getTarget() { return target; }
        @JsonProperty("onError") public OnError getOnError() { return onError; }
    
        @Override
        protected String getBriefDescription(Project project) {
            return "Translate " + baseColumnName + " to " + newColumnName + " (" + source + " → " + target + ")";
        }
    
        @Override
        public Optional<Set<String>> getColumnDependenciesWithoutEngine() {
            return Optional.of(Set.of(baseColumnName));
        }
    
        @Override
        public Optional<ColumnsDiff> getColumnsDiff() {
            return Optional.of(ColumnsDiff.builder().addColumn(newColumnName, baseColumnName).build());
        }
    
        @Override
        public AbstractOperation renameColumns(Map<String, String> names) {
            return new ColumnAdditionByTranslationOperation(getEngineConfig().renameColumnDependencies(names),
                    names.getOrDefault(baseColumnName, baseColumnName), names.getOrDefault(newColumnName, newColumnName),
                    columnInsertIndex, source, target, onError);
        }
    
        @Override
        public Process createProcess(Project project, Properties options) throws Exception {
            return new TranslationProcess(project, createEngine(project));
        }
    
        private class TranslationProcess extends LongRunningProcess implements Runnable {
            private final Project project;
            private final Engine engine;
            private final long historyId = HistoryEntry.allocateID();
    
            TranslationProcess(Project project, Engine engine) {
                super(getBriefDescription(project));
                this.project = project;
                this.engine = engine;
            }
    
            @Override protected Runnable getRunnable() { return this; }
    
            @Override
            public void run() {
                try {
                    Column column = project.columnModel.getColumnByName(baseColumnName);
                    if (column == null || project.columnModel.getColumnByName(newColumnName) != null) {
                        throw new IllegalArgumentException("Source column missing or new column name already exists");
                    }
                    LibreTranslateClient client = new LibreTranslateClient();
                    Map<String, List<String>> languages = client.languages();
                    int limit = client.charLimit();
                    if (!"auto".equals(source) && !languages.containsKey(source) || !languages.containsKey(target)) {
                        throw new IOException("Selected LibreTranslate language is unavailable");
                    }
                    List<CellAtRow> output = new ArrayList<>();
                    Map<String, List<Input>> groups = new HashMap<>();
                    engine.getAllFilteredRows().accept(project, new RowVisitor() {
                        @Override public void start(Project p) { }
                        @Override public void end(Project p) { }
                        @Override public boolean visit(Project p, int rowIndex, Row row) {
                            Cell cell = row.getCell(column.getCellIndex());
                            if (cell == null || cell.value == null || cell.value.toString().isBlank()) {
                                return false;
                            }
                            String text;
                            if (cell.value instanceof String || cell.value instanceof Number || cell.value instanceof Boolean) {
                                text = cell.value.toString();
                            } else {
                                error(output, rowIndex, cell, "Unsupported cell value");
                                return false;
                            }
                            if (limit >= 0 && text.codePointCount(0, text.length()) > limit) {
                                error(output, rowIndex, cell, "Text exceeds LibreTranslate character limit of " + limit);
                                return false;
                            }
                            String detected = source;
                            if ("auto".equals(source)) {
                                try {
                                    var language = DetectLanguageUtils.detect(text);
                                    if (!language.isPresent()) {
                                        error(output, rowIndex, cell, "Cannot detect language");
                                        return false;
                                    }
                                    detected = language.get().getLanguage();
                                } catch (IOException e) {
                                    error(output, rowIndex, cell, "Cannot detect language: " + e.getMessage());
                                    return false;
                                }
                            }
                            if (detected.equals(target)) {
                                output.add(new CellAtRow(rowIndex, new Cell(cell.value, null)));
                            } else if (!languages.getOrDefault(detected, List.of()).contains(target)) {
                                error(output, rowIndex, cell, "Language package " + detected + " → " + target + " is not installed");
                            } else {
                                groups.computeIfAbsent(detected, ignored -> new ArrayList<>()).add(new Input(rowIndex, cell, text));
                            }
                            return false;
                        }
                    });
                    int total = groups.values().stream().mapToInt(List::size).sum();
                    int done = 0;
                    for (Map.Entry<String, List<Input>> group : groups.entrySet()) {
                        List<Input> inputs = group.getValue();
                        for (int i = 0; i < inputs.size(); i += client.batchSize) {
                            if (_canceled) { return; }
                            List<Input> batch = inputs.subList(i, Math.min(i + client.batchSize, inputs.size()));
                            translateBatch(client, group.getKey(), batch, output);
                            done += batch.size();
                            _progress = total == 0 ? 100 : done * 100 / total;
                        }
                    }
                    if (_canceled) { return; }
                    project.history.addEntry(new HistoryEntry(historyId, project, _description,
                            ColumnAdditionByTranslationOperation.this,
                            new ColumnAdditionChange(newColumnName, columnInsertIndex, output)));
                    project.processManager.onDoneProcess(this);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    if (!_canceled) { project.processManager.onFailedProcess(this, e); }
                } catch (Exception e) {
                    if (!_canceled) { project.processManager.onFailedProcess(this, e); }
                }
            }
    
            private void translateBatch(LibreTranslateClient client, String language, List<Input> inputs,
                    List<CellAtRow> output) throws IOException, InterruptedException {
                try {
                    List<String> texts = inputs.stream().map(input -> input.text).toList();
                    List<String> translated = client.translate(texts, language, target);
                    for (int i = 0; i < inputs.size(); i++) {
                        output.add(new CellAtRow(inputs.get(i).row, new Cell(translated.get(i), null)));
                    }
                } catch (LibreTranslateClient.TranslationException e) {
                    if (inputs.size() == 1) {
                        Input input = inputs.get(0);
                        error(output, input.row, input.cell, e.getMessage());
                    } else {
                        int middle = inputs.size() / 2;
                        translateBatch(client, language, inputs.subList(0, middle), output);
                        translateBatch(client, language, inputs.subList(middle, inputs.size()), output);
                    }
                }
            }
    
            private void error(List<CellAtRow> output, int row, Cell original, String message) {
                if (onError == OnError.KeepOriginal) {
                    output.add(new CellAtRow(row, new Cell(original.value, null)));
                } else if (onError == OnError.StoreError) {
                    output.add(new CellAtRow(row, new Cell(new EvalError(message), null)));
                }
            }
        }
    
        private static class Input {
            final int row;
            final Cell cell;
            final String text;
            Input(int row, Cell cell, String text) {
                this.row = row;
                this.cell = cell;
                this.text = text;
            }
        }
    }

## Activity

    $ sed -n '375,435p' main/webapp/modules/core/scripts/project.js; sed -n '105,115p' main/webapp/modules/core/MOD-INF/controller.js; sed -n '165,185p' main/webapp/modules/core/MOD-INF/controller.js; rg -n 'Refine.postCoreCommand|Refine.getCoreCommand|Ajax.post' main/webapp/modules/core/scripts/project.js | head -30
        if (onFinallyDone) {
          onFinallyDone();
        }
      })();
    
      window.setTimeout(function() {
        if (!done) {
          dismissBusy = DialogSystem.showBusy();
        }
      }, 500);
    };
    
    Refine.postCoreProcess = function(command, params, body, updateOptions, callbacks) {
      Refine.postProcess("core", command, params, body, updateOptions, callbacks);
    };
    
    Refine.postProcess = function(moduleName, command, params, body, updateOptions, callbacks) {
      updateOptions = updateOptions || {};
      callbacks = callbacks || {};
    
      params = params || {};
      params.project = theProject.id;
    
      body = body || {};
      if (!("includeEngine" in updateOptions) || updateOptions.includeEngine) {
        body.engine = JSON.stringify(
            "engineConfig" in updateOptions ?
                updateOptions.engineConfig :
                  ui.browsingEngine.getJSON()
        );
      }
    
      var done = false;
      var dismissBusy = null;
    
      function onDone(o) {
        done = true;
        if (dismissBusy) {
          dismissBusy();
        }
    
        Refine.clearAjaxInProgress();
    
        if (o.code == "error") {
          if ("onError" in callbacks) {
            try {
              callbacks.onError(o);
            } catch (e) {
              Refine.reportException(e);
            }
          } else {
            alert(o.message);
          }
        } else {
          if ("onDone" in callbacks) {
            try {
              callbacks.onDone(o);
            } catch (e) {
              Refine.reportException(e);
            }
          }
      RS.registerCommand(module, "key-value-columnize", new Packages.com.google.refine.commands.cell.KeyValueColumnizeCommand());
    
      RS.registerCommand(module, "get-languages", Packages.com.google.refine.commands.lang.GetLanguagesCommand());
      RS.registerCommand(module, "load-language", Packages.com.google.refine.commands.lang.LoadLanguageCommand());
    
      RS.registerCommand(module, "add-column", new Packages.com.google.refine.commands.column.AddColumnCommand());
      RS.registerCommand(module, "add-column-by-fetching-urls", new Packages.com.google.refine.commands.column.AddColumnByFetchingURLsCommand());
      RS.registerCommand(module, "remove-column", new Packages.com.google.refine.commands.column.RemoveColumnCommand());
      RS.registerCommand(module, "rename-column", new Packages.com.google.refine.commands.column.RenameColumnCommand());
      RS.registerCommand(module, "move-column", new Packages.com.google.refine.commands.column.MoveColumnCommand());
      RS.registerCommand(module, "split-column", new Packages.com.google.refine.commands.column.SplitColumnCommand());
      OR.registerOperation(module, "fill-down", Packages.com.google.refine.operations.cell.FillDownOperation);
      OR.registerOperation(module, "blank-down", Packages.com.google.refine.operations.cell.BlankDownOperation);
      OR.registerOperation(module, "transpose-columns-into-rows", Packages.com.google.refine.operations.cell.TransposeColumnsIntoRowsOperation);
      OR.registerOperation(module, "transpose-rows-into-columns", Packages.com.google.refine.operations.cell.TransposeRowsIntoColumnsOperation);
      OR.registerOperation(module, "key-value-columnize", Packages.com.google.refine.operations.cell.KeyValueColumnizeOperation);
    
      OR.registerOperation(module, "column-addition", Packages.com.google.refine.operations.column.ColumnAdditionOperation);
      OR.registerOperation(module, "column-removal", Packages.com.google.refine.operations.column.ColumnRemovalOperation);
      OR.registerOperation(module, "column-multi-removal", Packages.com.google.refine.operations.column.ColumnMultiRemovalOperation);
      OR.registerOperation(module, "column-rename", Packages.com.google.refine.operations.column.ColumnRenameOperation);
      OR.registerOperation(module, "column-move", Packages.com.google.refine.operations.column.ColumnMoveOperation);
      OR.registerOperation(module, "column-move-left", Packages.com.google.refine.operations.column.ColumnMoveLeftOperation);
      OR.registerOperation(module, "column-move-right", Packages.com.google.refine.operations.column.ColumnMoveRightOperation);
      OR.registerOperation(module, "column-move-first", Packages.com.google.refine.operations.column.ColumnMoveFirstOperation);
      OR.registerOperation(module, "column-move-last", Packages.com.google.refine.operations.column.ColumnMoveLastOperation);
      OR.registerOperation(module, "column-split", Packages.com.google.refine.operations.column.ColumnSplitOperation);
      OR.registerOperation(module, "column-addition-by-fetching-urls", Packages.com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation);
      OR.registerOperation(module, "column-reorder", Packages.com.google.refine.operations.column.ColumnReorderOperation);
    
      OR.registerOperation(module, "row-removal", Packages.com.google.refine.operations.row.RowRemovalOperation);
      OR.registerOperation(module, "row-star", Packages.com.google.refine.operations.row.RowStarOperation);
    ✓ • 0ms

## Activity

    $ rg -n 'csrf_token|csrfToken|post.*command/core' main/webapp/modules/core/scripts/project.js | head -35; rg -n 'Ajax.post\(' main/webapp/modules/core/scripts | head -15
    267:        csrf_token: token
    ✓ • 0ms

## Activity

    $ sed -n '240,275p' main/webapp/modules/core/scripts/project.js; rg -n 'Refine.post\(' main/webapp/modules/core/scripts | head -20; rg -n 'getCSRFToken|postCSRF' main/webapp/modules/core/scripts | head -20
          }
        }
    
        if (preferences) {
          thePreferences = preferences;
        }
    
        f();
      });
    };
    
    Refine.getPreference = function(key, defaultValue) {
      if(!thePreferences.hasOwnProperty(key)) { return defaultValue; }
    
      return thePreferences[key];
    }
    
    Refine.setPreference = function(key, newValue) {
      thePreferences[key] = newValue;
    
      Refine.wrapCSRF(function(token) {
        $.ajax({
          async: false,
          type: "POST",
          url: "command/core/set-preference?" + $.param({ name: key }),
          data: {
            "value" : JSON.stringify(newValue),
            csrf_token: token
          },
          success: function(data) { },
          dataType: "json"
        });
      });
    }
    
    Refine._renameProject = function() {
    main/webapp/modules/core/scripts/index.js:43:Refine.postCSRF = CSRFUtil.postCSRF;
    main/webapp/modules/core/scripts/preferences.js:42:Refine.postCSRF = CSRFUtil.postCSRF;
    main/webapp/modules/core/scripts/preferences.js:72:      Refine.postCSRF(
    main/webapp/modules/core/scripts/preferences.js:91:      Refine.postCSRF(
    main/webapp/modules/core/scripts/preferences.js:150:        Refine.postCSRF(
    main/webapp/modules/core/scripts/project.js:59:Refine.postCSRF = CSRFUtil.postCSRF;
    main/webapp/modules/core/scripts/project.js:286:  Refine.postCSRF(
    main/webapp/modules/core/scripts/project.js:461:    Refine.postCSRF(
    main/webapp/modules/core/scripts/project/browsing-engine.js:276:  Refine.postCSRF(
    main/webapp/modules/core/scripts/project/process-panel.js:140:  Refine.postCSRF(
    main/webapp/modules/core/scripts/project/process-panel.js:216:        Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/apply-operations-dialog.js:96:    Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/add-column-by-reconciliation.js:206:    Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/templating-exporter-dialog.js:130:    Refine.postCSRF(
    main/webapp/modules/core/scripts/reconciliation/standard-service-panel.js:47:  Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/clustering-dialog.js:447:    Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/expression-preview-dialog.js:221:        Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/expression-preview-dialog.js:361:                    Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/expression-preview-dialog.js:434:                Refine.postCSRF(
    main/webapp/modules/core/scripts/dialogs/expression-preview-dialog.js:495:        Refine.postCSRF(
    ✓ • 0ms

## Activity

    file changes: Completed · 3 changes
    Add: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    package com.google.refine.commands.column;
    
    import javax.servlet.http.HttpServletRequest;
    
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.commands.EngineDependentCommand;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Project;
    import com.google.refine.operations.cell.TextTransformOperation;
    import com.google.refine.operations.column.ColumnAdditionByTranslationOperation;
    
    public class AddColumnByTranslationCommand extends EngineDependentCommand {
        @Override
        protected AbstractOperation createOperation(Project project, HttpServletRequest request, EngineConfig engineConfig) {
            return new ColumnAdditionByTranslationOperation(engineConfig,
                    request.getParameter("baseColumnName"), request.getParameter("newColumnName"),
                    Integer.parseInt(request.getParameter("columnInsertIndex")), request.getParameter("source"),
                    request.getParameter("target"), TextTransformOperation.stringToOnError(request.getParameter("onError")));
        }
    }
    Add: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    package com.google.refine.commands.column;
    
    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;
    
    import javax.servlet.http.HttpServletRequest;
    import javax.servlet.http.HttpServletResponse;
    
    import com.fasterxml.jackson.databind.JsonNode;
    import com.google.refine.commands.Command;
    import com.google.refine.operations.column.LibreTranslateClient;
    import com.google.refine.util.DetectLanguageUtils;
    import com.google.refine.util.ParsingUtilities;
    
    public class PreviewTranslationCommand extends Command {
        @Override
        public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
            if (!hasValidCSRFToken(request)) {
                respondCSRFError(response);
                return;
            }
            try {
                LibreTranslateClient client = new LibreTranslateClient();
                Map<String, List<String>> languages = client.languages();
                int limit = client.charLimit();
                if ("readiness".equals(request.getParameter("action"))) {
                    respondJSON(response, Map.of("code", "ok", "languages", languages, "charLimit", limit));
                    return;
                }
                String source = request.getParameter("source");
                String target = request.getParameter("target");
                JsonNode values = ParsingUtilities.mapper.readTree(request.getParameter("values"));
                List<Map<String, String>> results = new ArrayList<>();
                for (JsonNode value : values) {
                    String text = value.isNull() ? "" : value.asText();
                    String translation = "";
                    String error = "";
                    if (!text.isBlank()) {
                        String language = source;
                        if (limit >= 0 && text.codePointCount(0, text.length()) > limit) {
                            error = "Text exceeds LibreTranslate character limit of " + limit;
                        } else if ("auto".equals(source)) {
                            var detected = DetectLanguageUtils.detect(text);
                            if (detected.isPresent()) {
                                language = detected.get().getLanguage();
                            } else {
                                error = "Cannot detect language";
                            }
                        }
                        if (error.isEmpty()) {
                            if (language.equals(target)) {
                                translation = text;
                            } else if (!languages.getOrDefault(language, List.of()).contains(target)) {
                                error = "Language package " + language + " → " + target + " is not installed";
                            } else {
                                try {
                                    translation = client.translate(List.of(text), language, target).get(0);
                                } catch (LibreTranslateClient.TranslationException e) {
                                    error = e.getMessage();
                                }
                            }
                        }
                    }
                    results.add(Map.of("value", translation, "error", error));
                }
                respondJSON(response, Map.of("code", "ok", "results", results));
            } catch (Exception e) {
                respondJSON(response, Map.of("code", "error", "message", "LibreTranslate server is unavailable: " + e.getMessage()));
            }
        }
    }
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js
    @@ -110,2 +110,4 @@
       RS.registerCommand(module, "add-column", new Packages.com.google.refine.commands.column.AddColumnCommand());
    +  RS.registerCommand(module, "add-column-by-translation", new Packages.com.google.refine.commands.column.AddColumnByTranslationCommand());
    +  RS.registerCommand(module, "preview-translation", new Packages.com.google.refine.commands.column.PreviewTranslationCommand());
       RS.registerCommand(module, "add-column-by-fetching-urls", new Packages.com.google.refine.commands.column.AddColumnByFetchingURLsCommand());
    @@ -171,2 +173,3 @@
       OR.registerOperation(module, "column-addition", Packages.com.google.refine.operations.column.ColumnAdditionOperation);
    +  OR.registerOperation(module, "column-addition-by-translation", Packages.com.google.refine.operations.column.ColumnAdditionByTranslationOperation);
       OR.registerOperation(module, "column-removal", Packages.com.google.refine.operations.column.ColumnRemovalOperation);

## Activity

    $ sed -n '1255,1295p' main/webapp/modules/core/scripts/views/data-table/data-table-view.js; sed -n '35,65p' main/webapp/modules/core/scripts/dialogs/add-column-by-reconciliation.js; sed -n '215,230p' main/webapp/modules/core/scripts/dialogs/add-column-by-reconciliation.js; rg -n 'postCSRF =|CSRFUtil.postCSRF' main/webapp -g '*.js' | head
      for (var r = 0; r < rows.length; r++) {
        var row = rows[r];
        if (row.i === rowIndex) {
          while (cellIndex >= row.cells.length) {
            row.cells.push(null);
          }
          row.cells[cellIndex] = cell;
          break;
        }
      }
    };
    
    DataTableView.sampleVisibleRows = function(column) {
      var rowIndices = [];
      var values = [];
    
      var rows = theProject.rowModel.rows;
      for (var r = 0; r < rows.length; r++) {
        var row = rows[r];
    
        rowIndices.push(row.i);
    
        var v = null;
        if (column && column.cellIndex < row.cells.length) {
          var cell = row.cells[column.cellIndex];
          if (cell !== null) {
            v = cell.v;
          }
        }
        values.push(v);
      }
    
      return {
        rowIndices: rowIndices,
        values: values
      };
    };
    
    DataTableView.promptExpressionOnVisibleRows = function(column, title, expression, onDone) {
      var o = DataTableView.sampleVisibleRows(column);
    
      this._column = column;
      this._columnIndex = columnIndex;
      this._rowIndices = rowIndices;
      this._onDone = onDone;
      this._extension = { properties: [] };
    
      var self = this;
      this._dialog = $(DOM.loadHTML("core", "scripts/views/data-table/add-column-by-reconciliation.html"));
      this._elmts = DOM.bind(this._dialog);
      this._elmts.dialogHeader.html($.i18n('core-views/add-col-recon-col')+" "+column.name);
      this._elmts.okButton.html($.i18n('core-buttons/ok'));
      this._elmts.cancelButton.html($.i18n('core-buttons/cancel'));
      this._elmts.resetButton.html($.i18n('core-buttons/reset'));
      this._elmts.addPropertyHeader.html($.i18n('core-dialogs/add-property'));
      this._elmts.suggestedPropertyHeader.html($.i18n('core-dialogs/suggested-properties'));
      this._elmts.previewHeader.html($.i18n('core-dialogs/preview'));
      this._elmts.resetButton.on('click',function() {
        self._extension.properties = [];
        self._update();
      });
    
      this._elmts.okButton.on('click',function() {
        if (self._extension.properties.length === 0) {
          alert($.i18n('core-views/warning-no-property'));
        } else {
          DialogSystem.dismissUntil(self._level - 1);
          self._onDone(self._extension,
                      self._service,
                      self._serviceMetadata.identifierSpace,
                      self._serviceMetadata.schemaSpace);
        }
            "json",
            function(data) {
               alert($.i18n('core-views/internal-err'));
            });
      }
    };
    
    ExtendReconciledDataPreviewDialog.prototype._addProperty = function(p) {
      var addSeveralToList = function(properties, oldProperties) {
        for (var i = 0; i < properties.length; i++) {
          addToList(properties[i], oldProperties);
        }
      };
      var addToList = function(property, oldProperties) {
        for (var i = 0; i < oldProperties.length; i++) {
          var oldProperty = oldProperties[i];
    main/webapp/modules/core/scripts/index.js:43:Refine.postCSRF = CSRFUtil.postCSRF;
    main/webapp/modules/core/scripts/preferences.js:42:Refine.postCSRF = CSRFUtil.postCSRF;
    main/webapp/modules/core/scripts/project.js:59:Refine.postCSRF = CSRFUtil.postCSRF;
    main/webapp/modules/core/scripts/util/csrf.js:40:CSRFUtil.postCSRF = function(url, data, success, dataType, failCallback) {
    ✓ • 0ms

## Activity

    $ sed -n '35,75p' main/webapp/modules/core/scripts/util/csrf.js; rg -n 'getJSON\(\)|browsingEngine.*on|addListener|onChange' main/webapp/modules/core/scripts/project/browsing-engine.js | head -30
     * @param {function(object)} success - The callback to call on success.
     * @param {string} dataType - The type of data expected in the response.
     * @param {function(object)} failCallback - The callback to call on failure.
     * @returns {jQuery.jqXHR} The jQuery AJAX request object.
     */
    CSRFUtil.postCSRF = function(url, data, success, dataType, failCallback) {
        CSRFUtil.wrapCSRF(function(token) {
            var fullData = data || {};
            if (typeof fullData == 'string') {
                fullData = fullData + "&" + $.param({csrf_token: token});
            } else {
                fullData['csrf_token'] = token;
            }
            var req = $.post(url, fullData, success, dataType);
            if (failCallback !== undefined) {
                req.fail(failCallback);
            }
        });
    };
    164:      a.facets.push(facet.facet.getJSON());
    ✓ • 0ms

## Activity

    file changes: Completed · 2 changes
    Add: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    <div class="dialog-frame" style="min-width: 700px;">
      <div class="dialog-border">
        <div class="dialog-header" bind="dialogHeader"></div>
        <form bind="form">
          <div class="dialog-body">
            <div class="grid-layout layout-normal layout-full"><table role="presentation" style="width: 700px">
              <tr><td><label for="translationColumnName" bind="newColumnLabel"></label></td>
                <td><input bind="columnNameInput" id="translationColumnName" size="40" /></td></tr>
              <tr><td><label for="translationSource">Source language</label></td>
                <td><select bind="sourceInput" id="translationSource"></select></td></tr>
              <tr><td><label for="translationTarget">Target language</label></td>
                <td><select bind="targetInput" id="translationTarget"></select></td></tr>
              <tr><td bind="onErrorLabel"></td><td>
                <label><input type="radio" name="translation-onerror" value="set-to-blank" checked /> <span bind="setBlankLabel"></span></label>
                <label><input type="radio" name="translation-onerror" value="store-error" /> <span bind="storeErrorLabel"></span></label>
                <label><input type="radio" name="translation-onerror" value="keep-original" /> <span bind="copyValueLabel"></span></label>
              </td></tr>
              <tr><td colspan="2"><div bind="status" role="status"></div></td></tr>
              <tr><td colspan="2"><strong>Preview</strong><div bind="preview" style="max-height: 280px; overflow: auto;"></div></td></tr>
              <tr><td colspan="2"><small>Mixed-language cells are sent as one text; the result depends on LibreTranslate.</small></td></tr>
            </table></div>
          </div>
          <div class="dialog-footer">
            <button type="button" class="button" bind="retryButton">Retry connection</button>
            <button class="button button-primary" type="submit" bind="okButton" disabled></button>
            <button type="button" class="button" bind="cancelButton"></button>
          </div>
        </form>
      </div>
    </div>
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
    @@ -107,2 +107,127 @@
     
    +  var doAddColumnByTranslation = function() {
    +    var frame = $(DOM.loadHTML("core", "scripts/views/data-table/add-column-by-translation-dialog.html"));
    +    var elmts = DOM.bind(frame);
    +    elmts.dialogHeader.text("Translate column " + column.name);
    +    elmts.newColumnLabel.text($.i18n('core-views/new-col-name'));
    +    elmts.onErrorLabel.text($.i18n('core-views/on-error'));
    +    elmts.setBlankLabel.text($.i18n('core-views/set-blank'));
    +    elmts.storeErrorLabel.text($.i18n('core-views/store-err'));
    +    elmts.copyValueLabel.text($.i18n('core-views/copy-val'));
    +    elmts.okButton.text($.i18n('core-buttons/ok'));
    +    elmts.cancelButton.text($.i18n('core-buttons/cancel'));
    +    var level = DialogSystem.showDialog(frame);
    +    var generation = 0;
    +    var activeRequest = null;
    +    var languages = null;
    +    var sample = DataTableView.sampleVisibleRows(column);
    +    var close = function() {
    +      generation++;
    +      if (activeRequest) { activeRequest.abort(); }
    +      DialogSystem.dismissUntil(level - 1);
    +    };
    +    var call = function(data, success) {
    +      var current = ++generation;
    +      if (activeRequest) { activeRequest.abort(); }
    +      Refine.wrapCSRF(function(token) {
    +        if (current !== generation) { return; }
    +        activeRequest = $.ajax({
    +          type: "POST", url: "command/core/preview-translation", dataType: "json",
    +          data: $.extend({ csrf_token: token }, data),
    +          success: function(result) { if (current === generation) { success(result); } },
    +          error: function(xhr, state) {
    +            if (current === generation && state !== "abort") {
    +              showUnavailable("LibreTranslate server is unavailable.");
    +            }
    +          }
    +        });
    +      });
    +    };
    +    var showUnavailable = function(message) {
    +      elmts.status.text(message);
    +      elmts.preview.empty();
    +      elmts.okButton.prop("disabled", true);
    +      elmts.retryButton.show();
    +    };
    +    var fill = function(select, codes, previous) {
    +      select.empty().append($('<option value="">Select a language</option>'));
    +      codes.sort().forEach(function(code) { select.append($('<option>').val(code).text(code)); });
    +      if (codes.indexOf(previous) >= 0) { select.val(previous); }
    +    };
    +    var updateChoices = function(changed) {
    +      var source = elmts.sourceInput.val();
    +      var target = elmts.targetInput.val();
    +      var sources = Object.keys(languages);
    +      var targets = [];
    +      if (changed === "target" && target) {
    +        sources = sources.filter(function(code) { return languages[code].indexOf(target) >= 0; });
    +      }
    +      sources.unshift("auto");
    +      if (changed === "source" && source && source !== "auto") {
    +        targets = languages[source].slice();
    +      } else {
    +        Object.keys(languages).forEach(function(code) {
    +          languages[code].forEach(function(item) { if (targets.indexOf(item) < 0) { targets.push(item); } });
    +        });
    +      }
    +      fill(elmts.sourceInput, sources, source);
    +      fill(elmts.targetInput, targets, target);
    +      preview();
    +    };
    +    var preview = function() {
    +      elmts.okButton.prop("disabled", true);
    +      elmts.preview.empty();
    +      var source = elmts.sourceInput.val();
    +      var target = elmts.targetInput.val();
    +      if (!source || !target) { elmts.status.text("Choose source and target languages."); return; }
    +      elmts.status.text("Translating preview…");
    +      sample = DataTableView.sampleVisibleRows(column);
    +      var values = sample.values.map(function(value) {
    +        return value === null || value === undefined ? null : String(value);
    +      });
    +      call({ source: source, target: target, values: JSON.stringify(values) }, function(result) {
    +        if (result.code !== "ok") { showUnavailable(result.message); return; }
    +        var table = $('<table class="table table-striped">');
    +        table.append($('<tr>').append($('<th>').text(column.name), $('<th>').text("Translation")));
    +        result.results.forEach(function(item, index) {
    +          var translated = item.error || item.value;
    +          var output = $('<td>').text(translated);
    +          if (item.error) { output.css('color', '#777'); }
    +          table.append($('<tr>').append($('<td>').text(values[index] || ''), output));
    +        });
    +        elmts.preview.empty().append(table);
    +        elmts.status.empty();
    +        elmts.okButton.prop("disabled", false);
    +      });
    +    };
    +    var readiness = function() {
    +      elmts.okButton.prop("disabled", true);
    +      elmts.status.text("Connecting to LibreTranslate…");
    +      elmts.retryButton.hide();
    +      call({ action: "readiness" }, function(result) {
    +        if (result.code !== "ok") { showUnavailable(result.message); return; }
    +        languages = result.languages;
    +        updateChoices("source");
    +      });
    +    };
    +    elmts.sourceInput.on("change", function() { updateChoices("source"); });
    +    elmts.targetInput.on("change", function() { updateChoices("target"); });
    +    elmts.retryButton.on("click", readiness);
    +    elmts.cancelButton.on("click", close);
    +    elmts.form.on("submit", function(event) {
    +      event.preventDefault();
    +      var name = jQueryTrim(elmts.columnNameInput.val());
    +      if (!name) { alert($.i18n('core-views/warning-col-name')); return; }
    +      elmts.okButton.prop("disabled", true);
    +      Refine.postCoreProcess("add-column-by-translation", {
    +        baseColumnName: column.name, newColumnName: name, columnInsertIndex: columnIndex + 1,
    +        source: elmts.sourceInput.val(), target: elmts.targetInput.val(),
    +        onError: frame.find('input[name="translation-onerror"]:checked').val()
    +      }, {}, { modelsChanged: true, rowIdsPreserved: true, recordIdsPreserved: true }, {
    +        onDone: close, onError: function(result) { elmts.okButton.prop("disabled", false); alert(result.message); }
    +      });
    +    });
    +    readiness();
    +  };
    +
       var doAddColumnByFetchingURLs = function() {
    @@ -614,2 +739,8 @@
           },
    +      {
    +        id: "core/add-column-by-translation",
    +        label: "Translate column",
    +        icon: 'images/operations/add.svg',
    +        click: doAddColumnByTranslation
    +      },
           {},

## Activity

    file changes: Completed · 2 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/refine
    @@ -495,2 +495,15 @@
     
    +    if [ "$REFINE_LIBRETRANSLATE_URL" ] ; then
    +        add_option "-Drefine.libretranslate.url=$REFINE_LIBRETRANSLATE_URL"
    +    fi
    +    if [ "$REFINE_LIBRETRANSLATE_BATCH_SIZE" ] ; then
    +        add_option "-Drefine.libretranslate.batch_size=$REFINE_LIBRETRANSLATE_BATCH_SIZE"
    +    fi
    +    if [ "$REFINE_LIBRETRANSLATE_TIMEOUT" ] ; then
    +        add_option "-Drefine.libretranslate.timeout=$REFINE_LIBRETRANSLATE_TIMEOUT"
    +    fi
    +    if [ "$REFINE_LIBRETRANSLATE_RETRIES" ] ; then
    +        add_option "-Drefine.libretranslate.retries=$REFINE_LIBRETRANSLATE_RETRIES"
    +    fi
    +
         CLASSPATH="$REFINE_CLASSES_DIR${SEP}$REFINE_LIB_DIR/*"
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/refine.ini
    @@ -12,2 +12,8 @@
     
    +# Optional local LibreTranslate server for Edit Columns > Translate column
    +#REFINE_LIBRETRANSLATE_URL=http://127.0.0.1:5000
    +#REFINE_LIBRETRANSLATE_BATCH_SIZE=20
    +#REFINE_LIBRETRANSLATE_TIMEOUT=30
    +#REFINE_LIBRETRANSLATE_RETRIES=2
    +
     #REFINE_WEBAPP=main\webapp

## Assistant

The backend, dialog, command registration, and launcher settings are connected. I’m compiling now to catch integration issues, then I’ll review the preview and cancellation paths.

## Activity

    $ ./refine build
    Using refine.ini for configuration
    Using NPM version 9.2.0
    npm WARN EBADENGINE Unsupported engine {
    npm WARN EBADENGINE   package: undefined,
    npm WARN EBADENGINE   required: { node: '>=24.0.0', npm: '>=11.16.0', yarn: '>=4.17.1' },
    npm WARN EBADENGINE   current: { node: 'v22.22.1', npm: '9.2.0' }
    npm WARN EBADENGINE }
    npm WARN EBADENGINE Unsupported engine {
    npm WARN EBADENGINE   package: 'select2@4.1.0',
    npm WARN EBADENGINE   required: { node: '>=24' },
    npm WARN EBADENGINE   current: { node: 'v22.22.1', npm: '9.2.0' }
    npm WARN EBADENGINE }
    
    > postinstall
    > node copy-dependencies.js
    
    node_modules/tablesorter/dist/js/jquery.tablesorter.js was copied to modules/core/3rdparty/tablesorter/jquery.tablesorter.js
    node_modules/tablesorter/dist/css/theme.blue.css was copied to modules/core/3rdparty/tablesorter/theme.blue.css
    node_modules/underscore/underscore.js was copied to modules/core/3rdparty/underscore.js
    node_modules/js-cookie/dist/js.cookie.js was copied to modules/core/3rdparty/js.cookie.js
    node_modules/jquery-migrate/dist/jquery-migrate.js was copied to modules/core/3rdparty/jquery-migrate.js
    node_modules/jquery/dist/jquery.js was copied to modules/core/3rdparty/jquery.js
    node_modules/select2/dist/css/select2.css was copied to modules/core/3rdparty/select2/select2.css
    node_modules/select2/dist/js/select2.js was copied to modules/core/3rdparty/select2/select2.js
    node_modules/@wikimedia/jquery.i18n/libs/CLDRPluralRuleParser/src/CLDRPluralRuleParser.js was copied to modules/core/3rdparty/jquery.i18n/CLDRPluralRuleParser.js
    node_modules/@wikimedia/jquery.i18n/src/languages/bs.js was copied to modules/core/3rdparty/jquery.i18n/languages/bs.js
    node_modules/@wikimedia/jquery.i18n/src/languages/dsb.js was copied to modules/core/3rdparty/jquery.i18n/languages/dsb.js
    node_modules/@wikimedia/jquery.i18n/src/languages/fi.js was copied to modules/core/3rdparty/jquery.i18n/languages/fi.js
    node_modules/@wikimedia/jquery.i18n/src/languages/ga.js was copied to modules/core/3rdparty/jquery.i18n/languages/ga.js
    node_modules/@wikimedia/jquery.i18n/src/languages/he.js was copied to modules/core/3rdparty/jquery.i18n/languages/he.js
    node_modules/@wikimedia/jquery.i18n/src/languages/hsb.js was copied to modules/core/3rdparty/jquery.i18n/languages/hsb.js
    node_modules/@wikimedia/jquery.i18n/src/languages/hu.js was copied to modules/core/3rdparty/jquery.i18n/languages/hu.js
    node_modules/@wikimedia/jquery.i18n/src/languages/hy.js was copied to modules/core/3rdparty/jquery.i18n/languages/hy.js
    node_modules/@wikimedia/jquery.i18n/src/languages/la.js was copied to modules/core/3rdparty/jquery.i18n/languages/la.js
    node_modules/@wikimedia/jquery.i18n/src/languages/ml.js was copied to modules/core/3rdparty/jquery.i18n/languages/ml.js
    node_modules/@wikimedia/jquery.i18n/src/languages/os.js was copied to modules/core/3rdparty/jquery.i18n/languages/os.js
    node_modules/@wikimedia/jquery.i18n/src/languages/ru.js was copied to modules/core/3rdparty/jquery.i18n/languages/ru.js
    node_modules/@wikimedia/jquery.i18n/src/languages/sl.js was copied to modules/core/3rdparty/jquery.i18n/languages/sl.js
    node_modules/@wikimedia/jquery.i18n/src/languages/uk.js was copied to modules/core/3rdparty/jquery.i18n/languages/uk.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.emitter.bidi.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.emitter.bidi.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.emitter.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.emitter.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.fallbacks.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.fallbacks.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.language.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.language.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.messagestore.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.messagestore.js
    node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.parser.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.parser.js
    node_modules/jquery-ui/dist/jquery-ui.js was copied to modules/core/3rdparty/jquery-ui/jquery-ui.js
    node_modules/jquery-ui/dist/jquery-ui.min.js was copied to modules/core/3rdparty/jquery-ui/jquery-ui.min.js
    node_modules/jquery-ui/dist/themes/ui-lightness/jquery-ui.css was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/jquery-ui.css
    node_modules/jquery-ui/dist/themes/ui-lightness/jquery-ui.min.css was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/jquery-ui.min.css
    node_modules/jquery-ui/dist/themes/ui-lightness/theme.css was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/theme.css
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_diagonals-thick_18_b81900_40x40.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_diagonals-thick_18_b81900_40x40.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_diagonals-thick_20_666666_40x40.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_diagonals-thick_20_666666_40x40.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_glass_100_f6f6f6_1x400.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_glass_100_f6f6f6_1x400.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_glass_100_fdf5ce_1x400.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_glass_100_fdf5ce_1x400.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_glass_65_ffffff_1x400.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_glass_65_ffffff_1x400.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_gloss-wave_35_f6a828_500x100.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_gloss-wave_35_f6a828_500x100.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_highlight-soft_100_eeeeee_1x100.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_highlight-soft_100_eeeeee_1x100.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_highlight-soft_75_ffe45c_1x100.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_highlight-soft_75_ffe45c_1x100.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_222222_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_222222_256x240.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_228ef1_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_228ef1_256x240.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_ef8c08_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_ef8c08_256x240.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_ffd27a_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_ffd27a_256x240.png
    node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_ffffff_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_ffffff_256x240.png
    
    up to date in 176ms
    [INFO] Scanning for projects...
    [INFO] Inspecting build with total of 12 modules...
    [INFO] Installing Nexus Staging features:
    [INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Build Order:
    [INFO]
    [INFO] OpenRefine                                                         [pom]
    [INFO] OpenRefine - core                                                  [jar]
    [INFO] OpenRefine - GREL                                                  [jar]
    [INFO] OpenRefine - main                                                  [jar]
    [INFO] OpenRefine - server                                                [jar]
    [INFO] OpenRefine - extensions                                            [pom]
    [INFO] OpenRefine - Jython extension                                      [jar]
    [INFO] OpenRefine - Wikibase extension                                    [jar]
    [INFO] OpenRefine - Database extension                                    [jar]
    [INFO] OpenRefine - PC-axis extension                                     [jar]
    [INFO] OpenRefine - packaging                                             [pom]
    [INFO] OpenRefine Java JMH benchmarks                                     [jar]
    [INFO]
    [INFO] ---------------------< org.openrefine:openrefine >----------------------
    [INFO] Building OpenRefine 3.10-SNAPSHOT                                 [1/12]
    [INFO]   from pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ openrefine ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ openrefine ---
    [INFO] Processed 0 files in 00:00.001 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] ------------------------< org.openrefine:core >-------------------------
    [INFO] Building OpenRefine - core 3.10-SNAPSHOT                          [2/12]
    [INFO]   from modules/core/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ core ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ core ---
    [INFO] Processed 272 files in 00:00.026 (Already Sorted: 272, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ core ---
    [INFO] Copying 47 resources from src/main/resources to target/classes
    [INFO]
    [INFO] ------------------------< org.openrefine:grel >-------------------------
    [INFO] Building OpenRefine - GREL 3.10-SNAPSHOT                          [3/12]
    [INFO]   from modules/grel/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ grel ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ grel ---
    [INFO] Processed 209 files in 00:00.007 (Already Sorted: 209, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ grel ---
    [INFO] Copying 186 resources from src/main/resources to target/classes
    [INFO]
    [INFO] ------------------------< org.openrefine:main >-------------------------
    [INFO] Building OpenRefine - main 3.10-SNAPSHOT                          [4/12]
    [INFO]   from main/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- git-commit-id:4.9.10:revision (get-the-git-infos) @ main ---
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ main ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src added.
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/target/generated-sources added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ main ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ main ---
    [INFO] Processed 289 files in 00:00.153 (Already Sorted: 286, Needed Sorting: 3)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ main ---
    [INFO] Copying 164 resources from src to target/classes
    [INFO] Copying 94 resources from resources to target/classes
    [INFO]
    [INFO] -----------------------< org.openrefine:server >------------------------
    [INFO] Building OpenRefine - server 3.10-SNAPSHOT                        [5/12]
    [INFO]   from server/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ server ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/server/src added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ server ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ server ---
    [INFO] Processed 6 files in 00:00.000 (Already Sorted: 6, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ server ---
    [INFO] Copying 6 resources from src to classes
    [INFO]
    [INFO] ---------------------< org.openrefine:extensions >----------------------
    [INFO] Building OpenRefine - extensions 3.10-SNAPSHOT                    [6/12]
    [INFO]   from extensions/pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ extensions ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/src added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ extensions ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ extensions ---
    [INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] -----------------------< org.openrefine:jython >------------------------
    [INFO] Building OpenRefine - Jython extension 3.10-SNAPSHOT              [7/12]
    [INFO]   from extensions/jython/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ jython ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/jython/src added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ jython ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ jython ---
    [INFO] Processed 5 files in 00:00.000 (Already Sorted: 5, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ jython ---
    [INFO] Copying 3 resources from src to target/classes
    [INFO]
    [INFO] ----------------------< org.openrefine:wikibase >-----------------------
    [INFO] Building OpenRefine - Wikibase extension 3.10-SNAPSHOT            [8/12]
    [INFO]   from extensions/wikibase/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ wikibase ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/wikibase/src added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ wikibase ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ wikibase ---
    [INFO] Processed 246 files in 00:00.005 (Already Sorted: 246, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ wikibase ---
    [INFO] Copying 141 resources from src to target/classes
    [INFO]
    [INFO] ----------------------< org.openrefine:database >-----------------------
    [INFO] Building OpenRefine - Database extension 3.10-SNAPSHOT            [9/12]
    [INFO]   from extensions/database/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ database ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/database/src added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ database ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ database ---
    [INFO] Processed 57 files in 00:00.001 (Already Sorted: 57, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ database ---
    [INFO] Copying 31 resources from src to target/classes
    [INFO]
    [INFO] -----------------------< org.openrefine:pc-axis >-----------------------
    [INFO] Building OpenRefine - PC-axis extension 3.10-SNAPSHOT            [10/12]
    [INFO]   from extensions/pc-axis/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- build-helper:3.6.2:add-source (default) @ pc-axis ---
    [INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/pc-axis/src added.
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ pc-axis ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ pc-axis ---
    [INFO] Processed 2 files in 00:00.000 (Already Sorted: 2, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ pc-axis ---
    [INFO] Copying 2 resources from src to target/classes
    [INFO]
    [INFO] ----------------------< org.openrefine:packaging >----------------------
    [INFO] Building OpenRefine - packaging 3.10-SNAPSHOT                    [11/12]
    [INFO]   from packaging/pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ packaging ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ packaging ---
    [INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] ----------------------< org.openrefine:benchmark >----------------------
    [INFO] Building OpenRefine Java JMH benchmarks 3.10-SNAPSHOT            [12/12]
    [INFO]   from benchmark/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ benchmark ---
    [INFO] Processed 3 files in 00:00.000 (Already Sorted: 3, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ benchmark ---
    [INFO] skip non existing resourceDirectory /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/src/main/resources
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
    [INFO]
    [INFO] OpenRefine ......................................... SUCCESS [  0.204 s]
    [INFO] OpenRefine - core .................................. SUCCESS [  0.105 s]
    [INFO] OpenRefine - GREL .................................. SUCCESS [  0.029 s]
    [INFO] OpenRefine - main .................................. SUCCESS [  0.567 s]
    [INFO] OpenRefine - server ................................ SUCCESS [  0.006 s]
    [INFO] OpenRefine - extensions ............................ SUCCESS [  0.002 s]
    [INFO] OpenRefine - Jython extension ...................... SUCCESS [  0.004 s]
    [INFO] OpenRefine - Wikibase extension .................... SUCCESS [  0.017 s]
    [INFO] OpenRefine - Database extension .................... SUCCESS [  0.008 s]
    [INFO] OpenRefine - PC-axis extension ..................... SUCCESS [  0.004 s]
    [INFO] OpenRefine - packaging ............................. SUCCESS [  0.001 s]
    [INFO] OpenRefine Java JMH benchmarks ..................... SUCCESS [  0.002 s]
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD SUCCESS
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  1.354 s
    [INFO] Finished at: 2026-11-10T23:27:44-08:00
    [INFO] ------------------------------------------------------------------------
    [INFO] Scanning for projects...
    [INFO] Inspecting build with total of 12 modules...
    [INFO] Installing Nexus Staging features:
    [INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Build Order:
    [INFO]
    [INFO] OpenRefine                                                         [pom]
    [INFO] OpenRefine - core                                                  [jar]
    [INFO] OpenRefine - GREL                                                  [jar]
    [INFO] OpenRefine - main                                                  [jar]
    [INFO] OpenRefine - server                                                [jar]
    [INFO] OpenRefine - extensions                                            [pom]
    [INFO] OpenRefine - Jython extension                                      [jar]
    [INFO] OpenRefine - Wikibase extension                                    [jar]
    [INFO] OpenRefine - Database extension                                    [jar]
    [INFO] OpenRefine - PC-axis extension                                     [jar]
    [INFO] OpenRefine - packaging                                             [pom]
    [INFO] OpenRefine Java JMH benchmarks                                     [jar]
    [INFO]
    [INFO] ---------------------< org.openrefine:openrefine >----------------------
    [INFO] Building OpenRefine 3.10-SNAPSHOT                                 [1/12]
    [INFO]   from pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ openrefine ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ openrefine ---
    [INFO] Processed 0 files in 00:00.006 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ openrefine ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ openrefine ---
    [INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] --- jacoco:0.8.15:prepare-agent (prepare-agent) @ openrefine ---
    [INFO] surefireArgs set to -javaagent:/home/ryan/.m2/repository/org/jacoco/org.jacoco.agent/0.8.15/org.jacoco.agent-0.8.15-runtime.jar=destfile=/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/target/report/OpenRefine.exec,excludes=org/openrefine/messages/**/*
    [INFO]
    [INFO] ------------------------< org.openrefine:core >-------------------------
    [INFO] Building OpenRefine - core 3.10-SNAPSHOT                          [2/12]
    [INFO]   from modules/core/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ core ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ core ---
    [INFO] Processed 272 files in 00:00.039 (Already Sorted: 272, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ core ---
    [INFO] Copying 47 resources from src/main/resources to target/classes
    [INFO]
    [INFO] --- compiler:3.16.0:compile (default-compile) @ core ---
    [INFO] Nothing to compile - all classes are up to date.
    [INFO]
    [INFO] --- jar:3.5.1:jar (default-jar) @ core ---
    [INFO] Building jar: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/openrefine-core.jar
    [INFO]
    [INFO] --- localizer:1.31:generate (default) @ core ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (sort-imports) @ core ---
    [INFO] Processed 272 files in 00:00.008 (Already Sorted: 272, Needed Sorting: 0)
    [INFO]
    [INFO] --- resources:3.5.0:resources (default-resources) @ core ---
    [INFO] Copying 47 resources from src/main/resources to target/classes
    [INFO]
    [INFO] --- compiler:3.16.0:compile (default-compile) @ core ---
    [INFO] Nothing to compile - all classes are up to date.
    [WARNING] Overwriting artifact's file from /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/openrefine-core.jar to /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/classes
    [INFO]
    [INFO] --- jar:3.5.1:jar (default-jar) @ core ---
    [INFO]
    [INFO] --- resources:3.5.0:testResources (default-testResources) @ core ---
    [INFO] Copying 6 resources from src/test/resources to target/test-classes
    [INFO]
    [INFO] --- jacoco:0.8.15:prepare-agent (prepare-agent) @ core ---
    [INFO] surefireArgs set to "-javaagent:/home/ryan/.m2/repository/org/jacoco/org.jacoco.agent/0.8.15/org.jacoco.agent-0.8.15-runtime.jar=destfile=/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/report/OpenRefine - core.exec,excludes=org/openrefine/messages/**/*"
    [INFO]
    [INFO] --- compiler:3.16.0:testCompile (default-testCompile) @ core ---
    [INFO] Recompiling the module because of changed dependency.
    [INFO] Compiling 62 source files with javac [debug release 21] to target/test-classes
    [INFO] Annotation processing is enabled because one or more processors were found
      on the class path. A future release of javac may disable annotation processing
      unless at least one processor is specified by name (-processor), or a search
      path is specified (--processor-path, --processor-module-path), or annotation
      processing is enabled explicitly (-proc:only, -proc:full).
      Use -Xlint:-options to suppress this message.
      Use -proc:none to disable annotation processing.
    [INFO] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/browsing/EngineConfigTests.java: Some input files use or override a deprecated API.
    [INFO] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/browsing/EngineConfigTests.java: Recompile with -Xlint:deprecation for details.
    [INFO] Some messages have been simplified; recompile with -Xdiags:verbose to get full output
    [INFO] -------------------------------------------------------------
    [ERROR] COMPILATION ERROR :
    [INFO] -------------------------------------------------------------
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[90,15] cannot access Project
      class file for Project not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[105,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[120,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[136,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[147,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[160,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[179,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[202,17] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[218,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [INFO] 9 errors
    [INFO] -------------------------------------------------------------
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
    [INFO]
    [INFO] OpenRefine ......................................... SUCCESS [  0.295 s]
    [INFO] OpenRefine - core .................................. FAILURE [  1.638 s]
    [INFO] OpenRefine - GREL .................................. SKIPPED
    [INFO] OpenRefine - main .................................. SKIPPED
    [INFO] OpenRefine - server ................................ SKIPPED
    [INFO] OpenRefine - extensions ............................ SKIPPED
    [INFO] OpenRefine - Jython extension ...................... SKIPPED
    [INFO] OpenRefine - Wikibase extension .................... SKIPPED
    [INFO] OpenRefine - Database extension .................... SKIPPED
    [INFO] OpenRefine - PC-axis extension ..................... SKIPPED
    [INFO] OpenRefine - packaging ............................. SKIPPED
    [INFO] OpenRefine Java JMH benchmarks ..................... SKIPPED
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD FAILURE
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  2.537 s
    [INFO] Finished at: 2026-11-10T23:27:47-08:00
    [INFO] ------------------------------------------------------------------------
    [ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.16.0:testCompile (default-testCompile) on project core: Compilation failure: Compilation failure:
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[90,15] cannot access Project
    [ERROR]   class file for Project not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[105,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[120,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[136,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[147,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[160,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[179,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[202,17] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[218,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] -> [Help 1]
    [ERROR]
    [ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
    [ERROR] Re-run Maven using the -X switch to enable full debug logging.
    [ERROR]
    [ERROR] For more information about the errors and possible solutions, please read the following articles:
    [ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException
    [ERROR]
    [ERROR] After correcting the problems, you can resume the build with the command
    [ERROR]   mvn <args> -rf :core
    Error: Error while running maven task 'compile test-compile'
    ✗ (1) • 6.01s

## Activity

    $ mvn -pl main -am -Dmaven.test.skip=true compile -q
    [ERROR] java.nio.file.FileSystemException: /home/ryan/.m2/repository/org/openrefine/core: Read-only file system
    [ERROR]
    [ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
    [ERROR] Re-run Maven using the -X switch to enable full debug logging.
    ✗ (1) • 2.08s

## Activity

    $ mvn -pl main -am -Dmaven.test.skip=true compile -q
    [ERROR] COMPILATION ERROR :
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/PreviewTranslationCommand.java:[21,31] unreported exception javax.servlet.ServletException; must be caught or declared to be thrown
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[84,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[87,35] cannot access ImportingJob
      class file for ImportingJob not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[139,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[236,39] cannot access Project
      class file for Project not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[59,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[62,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[85,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[140,46] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[87,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[90,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[196,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[205,9] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,com.google.refine.importers.JsonImporter.JSONTreeReader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.JsonImporter.parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.importers.JsonImporter.JSONTreeReader cannot be converted to java.io.InputStream)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[209,19] cannot access TreeReaderException
      class file for TreeReaderException not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[56,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[59,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[70,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[138,46] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[81,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[84,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[191,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[198,13] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,com.google.refine.importers.XmlImporter.XmlParser,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
        method com.google.refine.importers.XmlImporter.parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
          (argument mismatch; com.google.refine.importers.XmlImporter.XmlParser cannot be converted to java.io.InputStream)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[296,23] getFieldName() in com.google.refine.importers.XmlImporter.XmlParser cannot implement getFieldName() in com.google.refine.importers.tree.TreeReader
      overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[217,22] next() in com.google.refine.importers.XmlImporter.XmlParser cannot implement next() in com.google.refine.importers.tree.TreeReader
      overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[287,24] hasNext() in com.google.refine.importers.XmlImporter.XmlParser cannot implement hasNext() in com.google.refine.importers.tree.TreeReader
      overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[282,22] current() in com.google.refine.importers.XmlImporter.XmlParser cannot implement current() in com.google.refine.importers.tree.TreeReader
      overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[70,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[73,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[111,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[188,21] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/RdfTripleImporter.java:[75,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[83,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[86,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[100,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[201,50] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[104,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[107,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[687,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[749,50] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.16.0:compile (default-compile) on project main: Compilation failure: Compilation failure:
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/PreviewTranslationCommand.java:[21,31] unreported exception javax.servlet.ServletException; must be caught or declared to be thrown
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[84,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[87,35] cannot access ImportingJob
    [ERROR]   class file for ImportingJob not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[139,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[236,39] cannot access Project
    [ERROR]   class file for Project not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[59,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[62,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[85,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[140,46] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[87,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[90,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[196,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[205,9] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,com.google.refine.importers.JsonImporter.JSONTreeReader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.JsonImporter.parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.importers.JsonImporter.JSONTreeReader cannot be converted to java.io.InputStream)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[209,19] cannot access TreeReaderException
    [ERROR]   class file for TreeReaderException not found
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[56,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[59,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[70,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[138,46] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[81,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[84,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[191,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[198,13] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,com.google.refine.importers.XmlImporter.XmlParser,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    [ERROR]     method com.google.refine.importers.XmlImporter.parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
    [ERROR]       (argument mismatch; com.google.refine.importers.XmlImporter.XmlParser cannot be converted to java.io.InputStream)
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[296,23] getFieldName() in com.google.refine.importers.XmlImporter.XmlParser cannot implement getFieldName() in com.google.refine.importers.tree.TreeReader
    [ERROR]   overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[217,22] next() in com.google.refine.importers.XmlImporter.XmlParser cannot implement next() in com.google.refine.importers.tree.TreeReader
    [ERROR]   overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[287,24] hasNext() in com.google.refine.importers.XmlImporter.XmlParser cannot implement hasNext() in com.google.refine.importers.tree.TreeReader
    [ERROR]   overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[282,22] current() in com.google.refine.importers.XmlImporter.XmlParser cannot implement current() in com.google.refine.importers.tree.TreeReader
    [ERROR]   overridden method does not throw com.google.refine.importers.tree.TreeReaderException
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[70,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[73,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[111,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[188,21] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/RdfTripleImporter.java:[75,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[83,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[86,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[100,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[201,50] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[104,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[107,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[687,5] method does not override or implement a method from a supertype
    [ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/WikitextImporter.java:[749,50] incompatible types: com.google.refine.model.Project cannot be converted to Project
    [ERROR] -> [Help 1]
    [ERROR]
    [ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
    [ERROR] Re-run Maven using the -X switch to enable full debug logging.
    [ERROR]
    [ERROR] For more information about the errors and possible solutions, please read the following articles:
    [ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException
    [ERROR]
    [ERROR] After correcting the problems, you can resume the build with the command
    [ERROR]   mvn <args> -rf :main
    ✗ (1) • 5.10s

## Activity

    file changes: Completed · 1 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    @@ -9,2 +9,3 @@
     import javax.servlet.http.HttpServletResponse;
    +import javax.servlet.ServletException;
     
    @@ -19,3 +20,3 @@
         @Override
    -    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    +    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
             if (!hasValidCSRFToken(request)) {

## Activity

    $ git status --short
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    ✓ • 0ms

## Activity

    $ rg --files | rg '(^docs/|main/webapp/modules/core/langs/translation-en|main/webapp/modules/core/langs/en)' | head -30; rg -n 'add-col-recon-val' main/webapp/modules/core/langs | head
    main/webapp/modules/core/langs/translation-en_GB.json
    main/webapp/modules/core/langs/translation-en.json
    main/webapp/modules/core/langs/translation-pt_PT.json:300:    "core-views/add-col-recon-val": "Adicionar colunas a partir dos valores reconciliados…",
    main/webapp/modules/core/langs/translation-fr.json:519:    "core-views/add-col-recon-val": "Ajouter des colonnes à partir de valeurs réconciliées…",
    main/webapp/modules/core/langs/translation-hu.json:372:    "core-views/add-col-recon-val": "Oszlop hozzáadása az összeegyeztetett értékek alapján…",
    main/webapp/modules/core/langs/translation-es.json:507:    "core-views/add-col-recon-val": "Añadir columnas de valores cotejados…",
    main/webapp/modules/core/langs/translation-ja.json:503:    "core-views/add-col-recon-val": "照合値からカラムを作る…",
    main/webapp/modules/core/langs/translation-ru.json:532:    "core-views/add-col-recon-val": "Добавить колонки из значений сверки…",
    main/webapp/modules/core/langs/translation-zh.json:591:    "core-views/add-col-recon-val": "从调和值中添加列…",
    main/webapp/modules/core/langs/translation-ca.json:562:    "core-views/add-col-recon-val": "Afegeix columnes des de valors conciliats…",
    main/webapp/modules/core/langs/translation-en.json:666:    "core-views/add-col-recon-val": "Add columns from reconciled values…",
    main/webapp/modules/core/langs/translation-tl.json:493:    "core-views/add-col-recon-val": "Magdagdag ng mga kolum mula sa narekonsilang mga balyu…",
    ✓ • 0ms

## Activity

    $ rg -n 'browsingEngine.*(on|add|bind)|Refine\.register.*Listener|dataTableView.*update|rowModel.*on' main/webapp/modules/core/scripts/project.js main/webapp/modules/core/scripts/project/browsing-engine.js | head -55; sed -n '660,675p' main/webapp/modules/core/langs/translation-en.json; rg -n 'cancel-processes' main/src modules/core/src/main/java | head
    main/webapp/modules/core/scripts/project.js:325:      ui.dataTableView.update(onDone, preservePage);
    main/webapp/modules/core/scripts/project.js:328:      ui.browsingEngine.update(onDone);
        "core-views/cache-responses": "Cache responses",
        "core-views/copy-val": "copy value from original column",
        "core-views/warning-throttle-delay-input": "Throttle delay must be 0ms or greater.",
        "core-views/warning-col-name": "You must enter a column name.",
        "core-views/warning-function-name": "You must enter a function name.",
        "core-views/warning-delete-functions": "Are you sure you want to delete this function?",
        "core-views/add-col-recon-val": "Add columns from reconciled values…",
        "core-views/add-col-recon-col": "Add columns from reconciled column",
        "core-views/warning-no-property": "Please select a property first.",
        "core-views/configure-col": "Configure this column",
        "core-views/remove-prop": "remove",
        "core-views/configure-prop": "configure",
        "core-views/no-settings": "No settings are available for this property.",
        "core-views/extend-not-reconciled": "This operation is only available on reconciled columns.",
        "core-views/extend-not-supported": "This reconciliation service does not support data extension. Try removing the service and adding it again. If the problem persists, contact the service provider.",
        "core-views/add-col-fetch": "Add column by fetching URLs based on column",
    ✓ • 0ms

## Activity

    file changes: Completed · 2 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    @@ -46,7 +46,11 @@
                         } else if ("auto".equals(source)) {
    -                        var detected = DetectLanguageUtils.detect(text);
    -                        if (detected.isPresent()) {
    -                            language = detected.get().getLanguage();
    -                        } else {
    -                            error = "Cannot detect language";
    +                        try {
    +                            var detected = DetectLanguageUtils.detect(text);
    +                            if (detected.isPresent()) {
    +                                language = detected.get().getLanguage();
    +                            } else {
    +                                error = "Cannot detect language";
    +                            }
    +                        } catch (IOException e) {
    +                            error = "Cannot detect language: " + e.getMessage();
                             }
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    @@ -129,2 +129,5 @@
                     }
    +                if (!"auto".equals(source) && !languages.get(source).contains(target)) {
    +                    throw new IOException("Language package " + source + " → " + target + " is not installed");
    +                }
                     List<CellAtRow> output = new ArrayList<>();

## Activity

    file changes: Completed · 3 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/langs/translation-en.json
    @@ -666,2 +666,9 @@
         "core-views/add-col-recon-val": "Add columns from reconciled values…",
    +    "core-views/translate-column": "Translate column…",
    +    "core-views/translate-column-title": "Translate column",
    +    "core-views/translation-source": "Source language",
    +    "core-views/translation-target": "Target language",
    +    "core-views/translation-preview": "Preview",
    +    "core-views/translation-retry": "Retry connection",
    +    "core-views/translation-mixed": "Mixed-language cells are sent as one text; the result depends on LibreTranslate.",
         "core-views/add-col-recon-col": "Add columns from reconciled column",
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    @@ -8,5 +8,5 @@
                 <td><input bind="columnNameInput" id="translationColumnName" size="40" /></td></tr>
    -          <tr><td><label for="translationSource">Source language</label></td>
    +          <tr><td><label for="translationSource" bind="sourceLabel"></label></td>
                 <td><select bind="sourceInput" id="translationSource"></select></td></tr>
    -          <tr><td><label for="translationTarget">Target language</label></td>
    +          <tr><td><label for="translationTarget" bind="targetLabel"></label></td>
                 <td><select bind="targetInput" id="translationTarget"></select></td></tr>
    @@ -18,4 +18,4 @@
               <tr><td colspan="2"><div bind="status" role="status"></div></td></tr>
    -          <tr><td colspan="2"><strong>Preview</strong><div bind="preview" style="max-height: 280px; overflow: auto;"></div></td></tr>
    -          <tr><td colspan="2"><small>Mixed-language cells are sent as one text; the result depends on LibreTranslate.</small></td></tr>
    +          <tr><td colspan="2"><strong bind="previewLabel"></strong><div bind="preview" style="max-height: 280px; overflow: auto;"></div></td></tr>
    +          <tr><td colspan="2"><small bind="mixedLabel"></small></td></tr>
             </table></div>
    @@ -23,3 +23,3 @@
           <div class="dialog-footer">
    -        <button type="button" class="button" bind="retryButton">Retry connection</button>
    +        <button type="button" class="button" bind="retryButton"></button>
             <button class="button button-primary" type="submit" bind="okButton" disabled></button>
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
    @@ -110,3 +110,8 @@
         var elmts = DOM.bind(frame);
    -    elmts.dialogHeader.text("Translate column " + column.name);
    +    elmts.dialogHeader.text($.i18n('core-views/translate-column-title') + " " + column.name);
    +    elmts.sourceLabel.text($.i18n('core-views/translation-source'));
    +    elmts.targetLabel.text($.i18n('core-views/translation-target'));
    +    elmts.previewLabel.text($.i18n('core-views/translation-preview'));
    +    elmts.retryButton.text($.i18n('core-views/translation-retry'));
    +    elmts.mixedLabel.text($.i18n('core-views/translation-mixed'));
         elmts.newColumnLabel.text($.i18n('core-views/new-col-name'));
    @@ -741,3 +746,3 @@
             id: "core/add-column-by-translation",
    -        label: "Translate column",
    +        label: $.i18n('core-views/translate-column'),
             icon: 'images/operations/add.svg',

## Activity

    $ ./refine lint
    Using refine.ini for configuration
    [INFO] Scanning for projects...
    [INFO] Inspecting build with total of 12 modules...
    [INFO] Installing Nexus Staging features:
    [INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Build Order:
    [INFO]
    [INFO] OpenRefine                                                         [pom]
    [INFO] OpenRefine - core                                                  [jar]
    [INFO] OpenRefine - GREL                                                  [jar]
    [INFO] OpenRefine - main                                                  [jar]
    [INFO] OpenRefine - server                                                [jar]
    [INFO] OpenRefine - extensions                                            [pom]
    [INFO] OpenRefine - Jython extension                                      [jar]
    [INFO] OpenRefine - Wikibase extension                                    [jar]
    [INFO] OpenRefine - Database extension                                    [jar]
    [INFO] OpenRefine - PC-axis extension                                     [jar]
    [INFO] OpenRefine - packaging                                             [pom]
    [INFO] OpenRefine Java JMH benchmarks                                     [jar]
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/jacoco/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/formatter/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/jacoco/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/sonatype/plugins/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/jvnet/localizer/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/sonatype/plugins/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/jvnet/localizer/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/apache/maven/plugins/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/codehaus/mojo/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/codehaus/mojo/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/apache/maven/plugins/maven-metadata.xml
    [WARNING] Failed to write tracking file '/home/ryan/.m2/repository/org/jacoco/resolver-status.properties'
    java.nio.file.FileSystemException: /home/ryan/.m2/repository/org/jacoco/resolver-status.properties: Read-only file system
        at sun.nio.fs.UnixException.translateToIOException (UnixException.java:100)
        at sun.nio.fs.UnixException.rethrowAsIOException (UnixException.java:106)
        at sun.nio.fs.UnixException.rethrowAsIOException (UnixException.java:111)
        at sun.nio.fs.UnixFileSystemProvider.newFileChannel (UnixFileSystemProvider.java:224)
        at java.nio.channels.FileChannel.open (FileChannel.java:309)
        at java.nio.channels.FileChannel.open (FileChannel.java:369)
        at org.eclipse.aether.internal.impl.DefaultTrackingFileManager.update (DefaultTrackingFileManager.java:90)
        at org.eclipse.aether.internal.impl.DefaultUpdateCheckManager.write (DefaultUpdateCheckManager.java:529)
        at org.eclipse.aether.internal.impl.DefaultUpdateCheckManager.touchMetadata (DefaultUpdateCheckManager.java:503)
        at org.eclipse.aether.internal.impl.DefaultMetadataResolver.resolve (DefaultMetadataResolver.java:364)
        at org.eclipse.aether.internal.impl.DefaultMetadataResolver.resolveMetadata (DefaultMetadataResolver.java:180)
        at org.eclipse.aether.internal.impl.DefaultRepositorySystem.resolveMetadata (DefaultRepositorySystem.java:297)
        at org.apache.maven.plugin.prefix.internal.DefaultPluginPrefixResolver.resolveFromRepository (DefaultPluginPrefixResolver.java:173)
        at org.apache.maven.plugin.prefix.internal.DefaultPluginPrefixResolver.resolve (DefaultPluginPrefixResolver.java:105)
        at org.apache.maven.lifecycle.internal.MojoDescriptorCreator.findPluginForPrefix (MojoDescriptorCreator.java:247)
        at org.apache.maven.lifecycle.internal.MojoDescriptorCreator.getMojoDescriptor (MojoDescriptorCreator.java:209)
        at org.apache.maven.lifecycle.internal.DefaultLifecycleTaskSegmentCalculator.calculateTaskSegments (DefaultLifecycleTaskSegmentCalculator.java:94)
        at org.apache.maven.lifecycle.internal.DefaultLifecycleTaskSegmentCalculator.calculateTaskSegments (DefaultLifecycleTaskSegmentCalculator.java:76)
        at org.apache.maven.lifecycle.internal.LifecycleStarter.execute (LifecycleStarter.java:84)
        at org.apache.maven.DefaultMaven.doExecute (DefaultMaven.java:261)
        at org.apache.maven.DefaultMaven.doExecute (DefaultMaven.java:173)
        at org.apache.maven.DefaultMaven.execute (DefaultMaven.java:101)
        at org.apache.maven.cli.MavenCli.execute (MavenCli.java:919)
        at org.apache.maven.cli.MavenCli.doMain (MavenCli.java:285)
        at org.apache.maven.cli.MavenCli.main (MavenCli.java:207)
        at jdk.internal.reflect.DirectMethodHandleAccessor.invoke (DirectMethodHandleAccessor.java:103)
        at java.lang.reflect.Method.invoke (Method.java:580)
        at org.codehaus.plexus.classworlds.launcher.Launcher.launchEnhanced (Launcher.java:283)
        at org.codehaus.plexus.classworlds.launcher.Launcher.launch (Launcher.java:226)
        at org.codehaus.plexus.classworlds.launcher.Launcher.mainWithExitCode (Launcher.java:407)
        at org.codehaus.plexus.classworlds.launcher.Launcher.main (Launcher.java:348)
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
    [INFO]
    [INFO] OpenRefine ......................................... SKIPPED
    [INFO] OpenRefine - core .................................. SKIPPED
    [INFO] OpenRefine - GREL .................................. SKIPPED
    [INFO] OpenRefine - main .................................. SKIPPED
    [INFO] OpenRefine - server ................................ SKIPPED
    [INFO] OpenRefine - extensions ............................ SKIPPED
    [INFO] OpenRefine - Jython extension ...................... SKIPPED
    [INFO] OpenRefine - Wikibase extension .................... SKIPPED
    [INFO] OpenRefine - Database extension .................... SKIPPED
    [INFO] OpenRefine - PC-axis extension ..................... SKIPPED
    [INFO] OpenRefine - packaging ............................. SKIPPED
    [INFO] OpenRefine Java JMH benchmarks ..................... SKIPPED
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD FAILURE
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  0.665 s
    [INFO] Finished at: 2026-11-10T23:29:59-08:00
    [INFO] ------------------------------------------------------------------------
    [ERROR] java.nio.file.FileSystemException: /home/ryan/.m2/repository/org/jacoco/resolver-status.properties: Read-only file system
    [ERROR]
    [ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
    [ERROR] Re-run Maven using the -X switch to enable full debug logging.
    ✗ (1) • 1.47s

## Activity

    $ ./refine lint
    Using refine.ini for configuration
    [INFO] Scanning for projects...
    [INFO] Inspecting build with total of 12 modules...
    [INFO] Installing Nexus Staging features:
    [INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Build Order:
    [INFO]
    [INFO] OpenRefine                                                         [pom]
    [INFO] OpenRefine - core                                                  [jar]
    [INFO] OpenRefine - GREL                                                  [jar]
    [INFO] OpenRefine - main                                                  [jar]
    [INFO] OpenRefine - server                                                [jar]
    [INFO] OpenRefine - extensions                                            [pom]
    [INFO] OpenRefine - Jython extension                                      [jar]
    [INFO] OpenRefine - Wikibase extension                                    [jar]
    [INFO] OpenRefine - Database extension                                    [jar]
    [INFO] OpenRefine - PC-axis extension                                     [jar]
    [INFO] OpenRefine - packaging                                             [pom]
    [INFO] OpenRefine Java JMH benchmarks                                     [jar]
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/formatter/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/jacoco/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/jacoco/maven-metadata.xml
    Progress (1): 243 B
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/maven-metadata.xml
    Downloaded from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/maven-metadata.xml (243 B at 750 B/s)
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/maven-metadata.xml
    Progress (1): 855 B
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/sonatype/plugins/maven-metadata.xml
    Progress (2): 855 B | 4.1 kB
    Downloaded from central: https://repo.maven.apache.org/maven2/net/revelc/code/maven-metadata.xml (855 B at 6.3 kB/s)
    Downloading from central: https://repo.maven.apache.org/maven2/org/jvnet/localizer/maven-metadata.xml
    Downloaded from central: https://repo.maven.apache.org/maven2/org/sonatype/plugins/maven-metadata.xml (4.3 kB at 46 kB/s)
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/apache/maven/plugins/maven-metadata.xml
    Progress (1): 240 B
    Progress (3): 240 B | 414 B | 4.1 kB
    Downloaded from central: https://repo.maven.apache.org/maven2/org/apache/maven/plugins/maven-metadata.xml (10 kB at 163 kB/s)
    Downloading from central: https://repo.maven.apache.org/maven2/org/codehaus/mojo/maven-metadata.xml
    Downloaded from jenkins-repo: https://repo.jenkins-ci.org/releases/org/jvnet/localizer/maven-metadata.xml (414 B at 2.6 kB/s)
    Downloaded from central: https://repo.maven.apache.org/maven2/org/jvnet/localizer/maven-metadata.xml (240 B at 1.6 kB/s)
    Progress (1): 4.1 kB
    Progress (1): 255 B
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/formatter/formatter-maven-plugin/2.29.0/formatter-maven-plugin-2.29.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/formatter-maven-plugin/2.29.0/formatter-maven-plugin-2.29.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/jackson/jackson-bom/2.20.0/jackson-bom-2.20.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/jackson/jackson-bom/2.20.0/jackson-bom-2.20.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/jackson/jackson-parent/2.20/jackson-parent-2.20.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/jackson/jackson-parent/2.20/jackson-parent-2.20.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/oss-parent/70/oss-parent-70.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/oss-parent/70/oss-parent-70.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/formatter/formatter-maven-plugin/2.29.0/formatter-maven-plugin-2.29.0.jar
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/formatter-maven-plugin/2.29.0/formatter-maven-plugin-2.29.0.jar
    Progress (1): 3.3/75 kB
    [INFO]
    [INFO] ---------------------< org.openrefine:openrefine >----------------------
    [INFO] Building OpenRefine 3.10-SNAPSHOT                                 [1/12]
    [INFO]   from pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ openrefine ---
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/jackson/core/jackson-core/2.20.0/jackson-core-2.20.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/jackson/core/jackson-core/2.20.0/jackson-core-2.20.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/jackson/jackson-base/2.20.0/jackson-base-2.20.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/jackson/jackson-base/2.20.0/jackson-base-2.20.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/jackson/core/jackson-databind/2.20.0/jackson-databind-2.20.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/jackson/core/jackson-databind/2.20.0/jackson-databind-2.20.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/fasterxml/jackson/core/jackson-annotations/2.20/jackson-annotations-2.20.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/fasterxml/jackson/core/jackson-annotations/2.20/jackson-annotations-2.20.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/google/guava/guava/33.4.8-jre/guava-33.4.8-jre.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/google/guava/guava/33.4.8-jre/guava-33.4.8-jre.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/google/guava/guava-parent/33.4.8-jre/guava-parent-33.4.8-jre.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/google/guava/guava-parent/33.4.8-jre/guava-parent-33.4.8-jre.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/google/j2objc/j2objc-annotations/3.0.0/j2objc-annotations-3.0.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/google/j2objc/j2objc-annotations/3.0.0/j2objc-annotations-3.0.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/formatter/jsdt-core/3.5.0/jsdt-core-3.5.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/jsdt-core/3.5.0/jsdt-core-3.5.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/google/code/gson/gson/2.11.0/gson-2.11.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/google/code/gson/gson/2.11.0/gson-2.11.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/google/code/gson/gson-parent/2.11.0/gson-parent-2.11.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/google/code/gson/gson-parent/2.11.0/gson-parent-2.11.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/com/ibm/icu/icu4j/76.1/icu4j-76.1.pom
    Downloading from central: https://repo.maven.apache.org/maven2/com/ibm/icu/icu4j/76.1/icu4j-76.1.pom
    Progress (1): 1.5 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/java/dev/jna/jna-platform/5.17.0/jna-platform-5.17.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/java/dev/jna/jna-platform/5.17.0/jna-platform-5.17.0.pom
    Progress (1): 2.3 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/java/dev/jna/jna/5.17.0/jna-5.17.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/java/dev/jna/jna/5.17.0/jna-5.17.0.pom
    Progress (1): 2.0 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/org.osgi.service.prefs/1.1.2/org.osgi.service.prefs-1.1.2.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/org.osgi.service.prefs/1.1.2/org.osgi.service.prefs-1.1.2.pom
    Progress (1): 1.7 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/osgi.annotation/8.1.0/osgi.annotation-8.1.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/osgi.annotation/8.1.0/osgi.annotation-8.1.0.pom
    Progress (1): 1.5 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/org.osgi.util.function/1.2.0/org.osgi.util.function-1.2.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/org.osgi.util.function/1.2.0/org.osgi.util.function-1.2.0.pom
    Progress (1): 1.7 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/org.osgi.util.promise/1.3.0/org.osgi.util.promise-1.3.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/org.osgi.util.promise/1.3.0/org.osgi.util.promise-1.3.0.pom
    Progress (1): 1.9 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/org.osgi.util.measurement/1.0.2/org.osgi.util.measurement-1.0.2.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/org.osgi.util.measurement/1.0.2/org.osgi.util.measurement-1.0.2.pom
    Progress (1): 1.4 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/org.osgi.util.position/1.0.1/org.osgi.util.position-1.0.1.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/org.osgi.util.position/1.0.1/org.osgi.util.position-1.0.1.pom
    Progress (1): 1.3 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/osgi/org.osgi.util.xml/1.0.2/org.osgi.util.xml-1.0.2.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/osgi/org.osgi.util.xml/1.0.2/org.osgi.util.xml-1.0.2.pom
    Progress (1): 1.9 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/formatter/xml-formatter/0.4.0/xml-formatter-0.4.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/formatter/xml-formatter/0.4.0/xml-formatter-0.4.0.pom
    Progress (1): 3.2 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/revelc/code/revelc/5/revelc-5.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/revelc/code/revelc/5/revelc-5.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/net/sourceforge/cssparser/cssparser/0.9.30/cssparser-0.9.30.pom
    Downloading from central: https://repo.maven.apache.org/maven2/net/sourceforge/cssparser/cssparser/0.9.30/cssparser-0.9.30.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/w3c/css/sac/1.3/sac-1.3.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/w3c/css/sac/1.3/sac-1.3.pom
    Progress (1): 1.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/cglib/cglib/3.3.0/cglib-3.3.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/cglib/cglib/3.3.0/cglib-3.3.0.pom
    Progress (1): 2.9 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/cglib/cglib-parent/3.3.0/cglib-parent-3.3.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/cglib/cglib-parent/3.3.0/cglib-parent-3.3.0.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/ow2/asm/asm/9.8/asm-9.8.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/ow2/asm/asm/9.8/asm-9.8.pom
    Progress (1): 2.4 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/codehaus/plexus/plexus-resources/1.3.1/plexus-resources-1.3.1.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/codehaus/plexus/plexus-resources/1.3.1/plexus-resources-1.3.1.pom
    Progress (1): 4.0 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/codehaus/plexus/plexus/23/plexus-23.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/codehaus/plexus/plexus/23/plexus-23.pom
    Progress (1): 4.1 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/jdt/org.eclipse.jdt.core/3.43.0/org.eclipse.jdt.core-3.43.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/jdt/org.eclipse.jdt.core/3.43.0/org.eclipse.jdt.core-3.43.0.pom
    Progress (1): 2.8 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.resources/3.23.0/org.eclipse.core.resources-3.23.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.resources/3.23.0/org.eclipse.core.resources-3.23.0.pom
    Progress (1): 2.8 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.expressions/3.9.500/org.eclipse.core.expressions-3.9.500.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.expressions/3.9.500/org.eclipse.core.expressions-3.9.500.pom
    Progress (1): 1.8 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.runtime/3.34.0/org.eclipse.core.runtime-3.34.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.runtime/3.34.0/org.eclipse.core.runtime-3.34.0.pom
    Progress (1): 3.0 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.osgi/3.23.200/org.eclipse.osgi-3.23.200.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.osgi/3.23.200/org.eclipse.osgi-3.23.200.pom
    Progress (1): 1.5 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.equinox.common/3.20.200/org.eclipse.equinox.common-3.20.200.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.equinox.common/3.20.200/org.eclipse.equinox.common-3.20.200.pom
    Progress (1): 1.8 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.jobs/3.15.700/org.eclipse.core.jobs-3.15.700.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.jobs/3.15.700/org.eclipse.core.jobs-3.15.700.pom
    Progress (1): 2.0 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.equinox.registry/3.12.500/org.eclipse.equinox.registry-3.12.500.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.equinox.registry/3.12.500/org.eclipse.equinox.registry-3.12.500.pom
    Progress (1): 2.2 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.equinox.preferences/3.12.0/org.eclipse.equinox.preferences-3.12.0.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.equinox.preferences/3.12.0/org.eclipse.equinox.preferences-3.12.0.pom
    Progress (1): 2.4 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.contenttype/3.9.700/org.eclipse.core.contenttype-3.9.700.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.contenttype/3.9.700/org.eclipse.core.contenttype-3.9.700.pom
    Progress (1): 2.5 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.equinox.app/1.7.500/org.eclipse.equinox.app-1.7.500.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.equinox.app/1.7.500/org.eclipse.equinox.app-1.7.500.pom
    Progress (1): 2.4 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.filesystem/1.11.300/org.eclipse.core.filesystem-1.11.300.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.filesystem/1.11.300/org.eclipse.core.filesystem-1.11.300.pom
    Progress (1): 2.8 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.text/3.14.400/org.eclipse.text-3.14.400.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.text/3.14.400/org.eclipse.text-3.14.400.pom
    Progress (1): 2.4 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/platform/org.eclipse.core.commands/3.12.400/org.eclipse.core.commands-3.12.400.pom
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/platform/org.eclipse.core.commands/3.12.400/org.eclipse.core.commands-3.12.400.pom
    Progress (1): 1.8 kB
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/r
    ... command output truncated for persistence ...
    ogress (4): 9.3/15 MB | 79 kB | 179/361 kB | 122 kB
    Downloading from central: https://repo.maven.apache.org/maven2/org/jsoup/jsoup/1.21.2/jsoup-1.21.2.jar
    Progress (3): 9.3/15 MB | 237/361 kB | 122 kB
    Downloading from central: https://repo.maven.apache.org/maven2/org/w3c/css/sac/1.3/sac-1.3.jar
    Progress (3): 9.6/15 MB | 361 kB | 4.1/500 kB
    Progress (3): 9.9/15 MB | 188/500 kB | 0/3.3 MB
    Progress (3): 11/15 MB | 500 kB | 0.2/3.3 MB
    Progress (2): 11/15 MB | 0.3/3.3 MB
    Progress (1): 1.6/3.3 MB
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ openrefine ---
    [INFO] Processed 0 files in 00:00.002 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] ------------------------< org.openrefine:core >-------------------------
    [INFO] Building OpenRefine - core 3.10-SNAPSHOT                          [2/12]
    [INFO]   from modules/core/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ core ---
    [INFO] Processed 272 files in 1s650ms (Formatted: 0, Skipped: 0, Unchanged: 272, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ core ---
    [INFO] Processed 272 files in 00:00.019 (Already Sorted: 272, Needed Sorting: 0)
    [INFO]
    [INFO] ------------------------< org.openrefine:grel >-------------------------
    [INFO] Building OpenRefine - GREL 3.10-SNAPSHOT                          [3/12]
    [INFO]   from modules/grel/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ grel ---
    [INFO] Processed 209 files in 270ms (Formatted: 0, Skipped: 0, Unchanged: 209, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ grel ---
    [INFO] Processed 209 files in 00:00.010 (Already Sorted: 209, Needed Sorting: 0)
    [INFO]
    [INFO] ------------------------< org.openrefine:main >-------------------------
    [INFO] Building OpenRefine - main 3.10-SNAPSHOT                          [4/12]
    [INFO]   from main/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/pl/project13/maven/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/pl/project13/maven/maven-metadata.xml
    Progress (1): 249 B
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ main ---
    [INFO] Processed 288 files in 400ms (Formatted: 4, Skipped: 0, Unchanged: 284, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ main ---
    [INFO] Processed 289 files in 00:00.162 (Already Sorted: 288, Needed Sorting: 1)
    [INFO]
    [INFO] -----------------------< org.openrefine:server >------------------------
    [INFO] Building OpenRefine - server 3.10-SNAPSHOT                        [5/12]
    [INFO]   from server/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/eclipse/m2e/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/eclipse/m2e/maven-metadata.xml
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ server ---
    [INFO] Processed 6 files in 20ms (Formatted: 0, Skipped: 0, Unchanged: 6, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ server ---
    [INFO] Processed 6 files in 00:00.001 (Already Sorted: 6, Needed Sorting: 0)
    [INFO]
    [INFO] ---------------------< org.openrefine:extensions >----------------------
    [INFO] Building OpenRefine - extensions 3.10-SNAPSHOT                    [6/12]
    [INFO]   from extensions/pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ extensions ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ extensions ---
    [INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] -----------------------< org.openrefine:jython >------------------------
    [INFO] Building OpenRefine - Jython extension 3.10-SNAPSHOT              [7/12]
    [INFO]   from extensions/jython/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ jython ---
    [INFO] Processed 5 files in 14ms (Formatted: 0, Skipped: 0, Unchanged: 5, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ jython ---
    [INFO] Processed 5 files in 00:00.000 (Already Sorted: 5, Needed Sorting: 0)
    [INFO]
    [INFO] ----------------------< org.openrefine:wikibase >-----------------------
    [INFO] Building OpenRefine - Wikibase extension 3.10-SNAPSHOT            [8/12]
    [INFO]   from extensions/wikibase/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ wikibase ---
    [INFO] Processed 246 files in 300ms (Formatted: 0, Skipped: 0, Unchanged: 246, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ wikibase ---
    [INFO] Processed 246 files in 00:00.003 (Already Sorted: 246, Needed Sorting: 0)
    [INFO]
    [INFO] ----------------------< org.openrefine:database >-----------------------
    [INFO] Building OpenRefine - Database extension 3.10-SNAPSHOT            [9/12]
    [INFO]   from extensions/database/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ database ---
    [INFO] Processed 57 files in 85ms (Formatted: 0, Skipped: 0, Unchanged: 57, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ database ---
    [INFO] Processed 57 files in 00:00.001 (Already Sorted: 57, Needed Sorting: 0)
    [INFO]
    [INFO] -----------------------< org.openrefine:pc-axis >-----------------------
    [INFO] Building OpenRefine - PC-axis extension 3.10-SNAPSHOT            [10/12]
    [INFO]   from extensions/pc-axis/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ pc-axis ---
    [INFO] Processed 2 files in 9ms (Formatted: 0, Skipped: 0, Unchanged: 2, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ pc-axis ---
    [INFO] Processed 2 files in 00:00.000 (Already Sorted: 2, Needed Sorting: 0)
    [INFO]
    [INFO] ----------------------< org.openrefine:packaging >----------------------
    [INFO] Building OpenRefine - packaging 3.10-SNAPSHOT                    [11/12]
    [INFO]   from packaging/pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    Downloading from central: https://repo.maven.apache.org/maven2/de/perdian/maven/plugins/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/org/codehaus/gmaven/maven-metadata.xml
    Downloading from central: https://repo.maven.apache.org/maven2/org/codehaus/gmaven/maven-metadata.xml
    Downloading from jenkins-repo: https://repo.jenkins-ci.org/releases/de/perdian/maven/plugins/maven-metadata.xml
    Progress (1): 390 B
    Progress (2): 238 B | 263 B
    Downloaded from central: https://repo.maven.apache.org/maven2/de/perdian/maven/plugins/maven-metadata.xml (263 B at 949 B/s)
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ packaging ---
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ packaging ---
    [INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
    [INFO]
    [INFO] ----------------------< org.openrefine:benchmark >----------------------
    [INFO] Building OpenRefine Java JMH benchmarks 3.10-SNAPSHOT            [12/12]
    [INFO]   from benchmark/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- formatter:2.29.0:format (default-cli) @ benchmark ---
    [INFO] Processed 3 files in 9ms (Formatted: 0, Skipped: 0, Unchanged: 3, Failed: 0, Readonly: 0)
    [INFO]
    [INFO] --- impsort:1.13.0:sort (default-cli) @ benchmark ---
    [INFO] Processed 3 files in 00:00.000 (Already Sorted: 3, Needed Sorting: 0)
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
    [INFO]
    [INFO] OpenRefine ......................................... SUCCESS [ 11.330 s]
    [INFO] OpenRefine - core .................................. SUCCESS [  1.684 s]
    [INFO] OpenRefine - GREL .................................. SUCCESS [  0.292 s]
    [INFO] OpenRefine - main .................................. SUCCESS [  0.687 s]
    [INFO] OpenRefine - server ................................ SUCCESS [  0.105 s]
    [INFO] OpenRefine - extensions ............................ SUCCESS [  0.006 s]
    [INFO] OpenRefine - Jython extension ...................... SUCCESS [  0.021 s]
    [INFO] OpenRefine - Wikibase extension .................... SUCCESS [  0.308 s]
    [INFO] OpenRefine - Database extension .................... SUCCESS [  0.092 s]
    [INFO] OpenRefine - PC-axis extension ..................... SUCCESS [  0.014 s]
    [INFO] OpenRefine - packaging ............................. SUCCESS [  0.288 s]
    [INFO] OpenRefine Java JMH benchmarks ..................... SUCCESS [  0.014 s]
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD SUCCESS
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  17.278 s
    [INFO] Finished at: 2026-11-10T23:31:07-08:00
    [INFO] ------------------------------------------------------------------------
    ✓ • 18.10s

## Activity

    $ git status --short; node --check main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js; git diff --stat
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/langs/translation-en.json
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
     main/webapp/modules/core/MOD-INF/controller.js     |   3 +
     main/webapp/modules/core/langs/translation-en.json |   7 ++
     .../scripts/views/data-table/menu-edit-column.js   | 136 +++++++++++++++++++++
     refine                                             |  13 ++
     refine.ini                                         |   6 +
     5 files changed, 165 insertions(+)
    ✓ • 0ms

## Activity

    file changes: Completed · 2 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    @@ -43,3 +43,5 @@
                     String error = "";
    -                if (!text.isBlank()) {
    +                if (!value.isNull() && !value.isTextual() && !value.isNumber() && !value.isBoolean()) {
    +                    error = "Unsupported cell value";
    +                } else if (!text.isBlank()) {
                         String language = source;
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
    @@ -190,3 +190,3 @@
           var values = sample.values.map(function(value) {
    -        return value === null || value === undefined ? null : String(value);
    +        return value === undefined ? null : value;
           });
    @@ -200,3 +200,3 @@
               if (item.error) { output.css('color', '#777'); }
    -          table.append($('<tr>').append($('<td>').text(values[index] || ''), output));
    +          table.append($('<tr>').append($('<td>').text(values[index] === null ? '' : String(values[index])), output));
             });

## Activity

    $ mvn -pl main -am -Dmaven.test.skip=true compile -q > /tmp/translate-build.log 2>&1
    ✗ (1) • 5.50s

## Activity

    $ rg -n 'Translation|LibreTranslate|PreviewTranslation|ERROR' /tmp/translate-build.log | head -35
    1:[ERROR] COMPILATION ERROR :
    2:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[84,5] method does not override or implement a method from a supertype
    3:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[87,35] cannot access ImportingJob
    5:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[139,5] method does not override or implement a method from a supertype
    6:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/ExcelImporter.java:[236,39] cannot access Project
    8:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[59,5] method does not override or implement a method from a supertype
    9:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[62,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    10:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[85,5] method does not override or implement a method from a supertype
    11:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/FixedWidthImporter.java:[140,46] incompatible types: com.google.refine.model.Project cannot be converted to Project
    12:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[87,5] method does not override or implement a method from a supertype
    13:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[90,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    14:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[196,5] method does not override or implement a method from a supertype
    15:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[205,9] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,com.google.refine.importers.JsonImporter.JSONTreeReader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    26:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/JsonImporter.java:[209,19] cannot access TreeReaderException
    28:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[56,5] method does not override or implement a method from a supertype
    29:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[59,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    30:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[70,5] method does not override or implement a method from a supertype
    31:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/LineBasedImporter.java:[138,46] incompatible types: com.google.refine.model.Project cannot be converted to Project
    32:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[81,5] method does not override or implement a method from a supertype
    33:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[84,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    34:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[191,5] method does not override or implement a method from a supertype
    35:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[198,13] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,com.google.refine.importers.XmlImporter.XmlParser,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    46:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[296,23] getFieldName() in com.google.refine.importers.XmlImporter.XmlParser cannot implement getFieldName() in com.google.refine.importers.tree.TreeReader
    48:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[217,22] next() in com.google.refine.importers.XmlImporter.XmlParser cannot implement next() in com.google.refine.importers.tree.TreeReader
    50:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[287,24] hasNext() in com.google.refine.importers.XmlImporter.XmlParser cannot implement hasNext() in com.google.refine.importers.tree.TreeReader
    52:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/XmlImporter.java:[282,22] current() in com.google.refine.importers.XmlImporter.XmlParser cannot implement current() in com.google.refine.importers.tree.TreeReader
    54:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[70,5] method does not override or implement a method from a supertype
    55:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[73,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    56:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[111,5] method does not override or implement a method from a supertype
    57:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/OdsImporter.java:[188,21] incompatible types: com.google.refine.model.Project cannot be converted to Project
    58:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/RdfTripleImporter.java:[75,5] method does not override or implement a method from a supertype
    59:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[83,5] method does not override or implement a method from a supertype
    60:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[86,69] incompatible types: com.google.refine.importing.ImportingJob cannot be converted to ImportingJob
    61:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[100,5] method does not override or implement a method from a supertype
    62:[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/importers/SeparatorBasedImporter.java:[201,50] incompatible types: com.google.refine.model.Project cannot be converted to Project
    ✓ • 0ms

## Activity

    $ sed -n '1,95p' main/tests/server/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperationTests.java; rg -n 'HttpServer\.create|com.sun.net.httpserver.HttpServer' main/tests/server/src | head
    /*
    
    Copyright 2010, Google Inc.
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.operations.column;
    
    import static org.testng.Assert.assertEquals;
    import static org.testng.Assert.assertThrows;
    import static org.testng.Assert.assertTrue;
    
    import java.io.IOException;
    import java.util.ArrayList;
    import java.util.List;
    import java.util.Map;
    import java.util.Properties;
    import java.util.Random;
    import java.util.Set;
    import java.util.concurrent.TimeUnit;
    
    import com.fasterxml.jackson.databind.node.TextNode;
    import mockwebserver3.MockResponse;
    import mockwebserver3.MockWebServer;
    import mockwebserver3.RecordedRequest;
    import okhttp3.Headers;
    import okhttp3.HttpUrl;
    import org.slf4j.LoggerFactory;
    import org.testng.Assert;
    import org.testng.annotations.AfterMethod;
    import org.testng.annotations.BeforeMethod;
    import org.testng.annotations.BeforeTest;
    import org.testng.annotations.Test;
    
    import com.google.refine.RefineTest;
    import com.google.refine.browsing.EngineConfig;
    import com.google.refine.expr.EvalError;
    import com.google.refine.expr.ExpressionUtils;
    import com.google.refine.expr.MetaParser;
    import com.google.refine.grel.Parser;
    import com.google.refine.model.AbstractOperation;
    import com.google.refine.model.Cell;
    import com.google.refine.model.ColumnsDiff;
    import com.google.refine.model.ModelException;
    import com.google.refine.model.Project;
    import com.google.refine.model.Row;
    import com.google.refine.operations.EngineDependentOperation;
    import com.google.refine.operations.OnError;
    import com.google.refine.operations.OperationDescription;
    import com.google.refine.operations.OperationRegistry;
    import com.google.refine.operations.column.ColumnAdditionByFetchingURLsOperation.HttpHeader;
    import com.google.refine.process.Process;
    import com.google.refine.util.ParsingUtilities;
    import com.google.refine.util.TestUtils;
    
    public class ColumnAdditionByFetchingURLsOperationTests extends RefineTest {
    
        static final String ENGINE_JSON_URLS = "{\"mode\":\"row-based\"}";
    
        String description = OperationDescription.column_addition_by_fetching_urls_brief("employments", 2, "orcid",
                "grel:\"https://pub.orcid.org/\"+value+\"/employments\"");
    
        // This is only used for serialization tests. The URL is never fetched.
        private String json = "{\"op\":\"core/column-addition-by-fetching-urls\","
                + "\"description\":" + new TextNode(description).toString() + ","
                + "\"engineConfig\":{\"mode\":\"row-based\",\"facets\":[]},"
                + "\"newColumnName\":\"employments\","
                + "\"columnInsertIndex\":2,"
    ✓ • 0ms

## Activity

    $ rg -n 'new MockResponse|server\.url|mockWebServer\.url' main/tests/server/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperationTests.java | head -20
    258:            HttpUrl url = server.url("/random");
    266:                server.enqueue(new MockResponse.Builder().body(Integer.toString(rand.nextInt(100))).build());
    300:            HttpUrl url = server.url("/random");
    301:            server.enqueue(new MockResponse.Builder().build());
    338:            HttpUrl url = server.url("/checkheader");
    352:            server.enqueue(new MockResponse.Builder().body("first").build());
    353:            server.enqueue(new MockResponse.Builder().body("second").build());
    379:            HttpUrl url = server.url("/retries");
    389:                server.enqueue(new MockResponse.Builder()
    395:            server.enqueue(new MockResponse.Builder().body("success").build());
    422:            HttpUrl url = server.url("/retries");
    432:                server.enqueue(new MockResponse.Builder()
    437:            server.enqueue(new MockResponse.Builder().body("success").build());
    439:            server.enqueue(new MockResponse.Builder().body("not found").code(404).build());
    ✓ • 0ms

## Activity

    file changes: Completed · 1 changes
    Add: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    package com.google.refine.operations.column;
    
    import static org.testng.Assert.assertEquals;
    import static org.testng.Assert.assertFalse;
    
    import java.util.List;
    
    import mockwebserver3.MockResponse;
    import mockwebserver3.MockWebServer;
    import org.testng.annotations.Test;
    
    public class LibreTranslateClientTests {
    
        @Test
        public void readsInstalledPairsLimitAndBatchTranslation() throws Exception {
            String previous = System.getProperty("refine.libretranslate.url");
            try (MockWebServer server = new MockWebServer()) {
                server.start();
                System.setProperty("refine.libretranslate.url", server.url("/").toString());
                server.enqueue(new MockResponse.Builder()
                        .body("[{\"code\":\"en\",\"targets\":[\"fr\"]},"
                                + "{\"code\":\"fr\",\"targets\":[\"en\"]},"
                                + "{\"code\":\"pb\",\"targets\":[\"en\"]}]")
                        .build());
                server.enqueue(new MockResponse.Builder().body("{\"charLimit\":100}").build());
                server.enqueue(new MockResponse.Builder().body("{\"translatedText\":[\"bonjour\",\"salut\"]}").build());
                LibreTranslateClient client = new LibreTranslateClient();
                assertEquals(client.languages().get("en"), List.of("fr", "en"));
                assertFalse(client.languages().containsKey("pb"));
                assertEquals(client.charLimit(), 100);
                assertEquals(client.translate(List.of("hello", "hi"), "en", "fr"), List.of("bonjour", "salut"));
            } finally {
                if (previous == null) {
                    System.clearProperty("refine.libretranslate.url");
                } else {
                    System.setProperty("refine.libretranslate.url", previous);
                }
            }
        }
    }

## Activity

    file changes: Completed · 1 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    @@ -6,2 +6,3 @@
     import java.util.List;
    +import java.util.Map;
     
    @@ -27,4 +28,5 @@
                 LibreTranslateClient client = new LibreTranslateClient();
    -            assertEquals(client.languages().get("en"), List.of("fr", "en"));
    -            assertFalse(client.languages().containsKey("pb"));
    +            Map<String, List<String>> languages = client.languages();
    +            assertEquals(languages.get("en"), List.of("fr", "en"));
    +            assertFalse(languages.containsKey("pb"));
                 assertEquals(client.charLimit(), 100);

## Assistant

Lint completed successfully. The repository build still fails in existing importer code, so I can’t get a clean compile result for the feature yet. I’ve added a focused client test and am checking the remaining edge cases and changed files.

## Activity

    $ sed -n '245,265p' main/tests/server/src/com/google/refine/operations/column/ColumnAdditionByFetchingURLsOperationTests.java; git diff --check; node --check main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js; git status --short
    
            ColumnAdditionByFetchingURLsOperation renamed = SUT.renameColumns(Map.of("city", "town"));
    
            assertEquals(renamed.getUrlExpression(), "grel:cells.get(\"town\").value + \"\\\\\"");
        }
    
        /**
         * Test for caching
         */
        @Test
        public void testUrlCaching() throws Exception {
            try (MockWebServer server = new MockWebServer()) {
                server.start();
                HttpUrl url = server.url("/random");
    
                Random rand = new Random();
                for (int i = 0; i < 100; i++) {
                    Row row = new Row(2);
                    row.setCell(0, new Cell(i < 5 ? "apple" : "orange", null));
                    project.rows.add(row);
                    // We won't need them all, but queue 100 random responses
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/langs/translation-en.json
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    ✓ • 0ms

## Activity

    $ ./refine lint > /tmp/translate-lint.log 2>&1
    ✓ • 2.33s

## Activity

    $ sed -n '1,180p' main/src/com/google/refine/operations/column/LibreTranslateClient.java; sed -n '1,120p' main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    
    package com.google.refine.operations.column;
    
    import java.io.IOException;
    import java.net.URI;
    import java.net.http.HttpClient;
    import java.net.http.HttpRequest;
    import java.net.http.HttpResponse;
    import java.time.Duration;
    import java.util.ArrayList;
    import java.util.Arrays;
    import java.util.HashMap;
    import java.util.HashSet;
    import java.util.List;
    import java.util.Locale;
    import java.util.Map;
    import java.util.Set;
    
    import com.fasterxml.jackson.databind.JsonNode;
    
    import com.google.refine.util.ParsingUtilities;
    
    /** A client for a LibreTranslate installation on the same computer as OpenRefine. */
    public class LibreTranslateClient {
    
        private final URI endpoint;
        private final HttpClient client;
        private final Duration timeout;
        public final int batchSize;
        private final int retries;
    
        public LibreTranslateClient() {
            endpoint = URI.create(System.getProperty("refine.libretranslate.url", "http://127.0.0.1:5000"));
            String host = endpoint.getHost();
            if (!"http".equals(endpoint.getScheme()) || host == null
                    || !(host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]") || host.equals("::1"))
                    || endpoint.getRawUserInfo() != null || endpoint.getRawQuery() != null || endpoint.getRawFragment() != null) {
                throw new IllegalArgumentException("LibreTranslate URL must be a local HTTP endpoint");
            }
            timeout = Duration.ofSeconds(Integer.getInteger("refine.libretranslate.timeout", 30));
            batchSize = Integer.getInteger("refine.libretranslate.batch_size", 20);
            retries = Integer.getInteger("refine.libretranslate.retries", 2);
            if (batchSize < 1 || timeout.isNegative() || timeout.isZero() || retries < 0) {
                throw new IllegalArgumentException("Invalid LibreTranslate configuration");
            }
            client = HttpClient.newBuilder().connectTimeout(timeout).build();
        }
    
        private JsonNode request(String path, Object body) throws IOException, InterruptedException {
            HttpRequest.Builder builder = HttpRequest.newBuilder(endpoint.resolve(path)).timeout(timeout)
                    .header("Accept", "application/json");
            if (body == null) {
                builder.GET();
            } else {
                builder.header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(ParsingUtilities.mapper.writeValueAsString(body)));
            }
            IOException failure = null;
            for (int attempt = 0; attempt <= retries; attempt++) {
                HttpResponse<String> response;
                try {
                    response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
                } catch (IOException e) {
                    failure = e;
                    if (attempt < retries) {
                        Thread.sleep(500L * (attempt + 1));
                        continue;
                    }
                    throw new IOException("LibreTranslate server connection lost", e);
                }
                if (response.statusCode() == 429 || response.statusCode() >= 500) {
                    failure = new IOException("LibreTranslate server returned HTTP " + response.statusCode());
                    if (attempt < retries) {
                        Thread.sleep(500L * (attempt + 1));
                        continue;
                    }
                    throw failure;
                }
                JsonNode json = ParsingUtilities.mapper.readTree(response.body());
                if (response.statusCode() >= 400) {
                    throw new TranslationException(json.path("error").asText("HTTP " + response.statusCode()));
                }
                return json;
            }
            throw failure;
        }
    
        public Map<String, List<String>> languages() throws IOException, InterruptedException {
            JsonNode json = request("languages", null);
            Map<String, List<String>> result = new HashMap<>();
            Set<String> isoCodes = new HashSet<>(Arrays.asList(Locale.getISOLanguages()));
            if (!json.isArray()) {
                throw new IOException("Invalid LibreTranslate languages response");
            }
            for (JsonNode language : json) {
                String code = language.path("code").asText();
                if (!isoCodes.contains(code)) {
                    continue;
                }
                List<String> targets = new ArrayList<>();
                for (JsonNode target : language.path("targets")) {
                    if (isoCodes.contains(target.asText())) {
                        targets.add(target.asText());
                    }
                }
                if (!targets.contains(code)) {
                    targets.add(code);
                }
                result.put(code, targets);
            }
            return result;
        }
    
        public int charLimit() throws IOException, InterruptedException {
            JsonNode limit = request("frontend/settings", null).path("charLimit");
            if (!limit.isInt() || limit.intValue() < -1) {
                throw new IOException("LibreTranslate did not report a usable character limit");
            }
            return limit.intValue();
        }
    
        public List<String> translate(List<String> texts, String source, String target)
                throws IOException, InterruptedException {
            JsonNode json = request("translate", Map.of("q", texts, "source", source, "target", target, "format", "text"));
            JsonNode translated = json.path("translatedText");
            if (!translated.isArray() || translated.size() != texts.size()) {
                throw new IOException("Invalid LibreTranslate translation response");
            }
            List<String> result = new ArrayList<>();
            for (JsonNode item : translated) {
                result.add(item.asText());
            }
            return result;
        }
    
        public static class TranslationException extends IOException {
    
            public TranslationException(String message) {
                super(message);
            }
        }
    }
    
    package com.google.refine.operations.column;
    
    import static org.testng.Assert.assertEquals;
    import static org.testng.Assert.assertFalse;
    
    import java.util.List;
    import java.util.Map;
    
    import mockwebserver3.MockResponse;
    import mockwebserver3.MockWebServer;
    import org.testng.annotations.Test;
    
    public class LibreTranslateClientTests {
    
        @Test
        public void readsInstalledPairsLimitAndBatchTranslation() throws Exception {
            String previous = System.getProperty("refine.libretranslate.url");
            try (MockWebServer server = new MockWebServer()) {
                server.start();
                System.setProperty("refine.libretranslate.url", server.url("/").toString());
                server.enqueue(new MockResponse.Builder()
                        .body("[{\"code\":\"en\",\"targets\":[\"fr\"]},"
                                + "{\"code\":\"fr\",\"targets\":[\"en\"]},"
                                + "{\"code\":\"pb\",\"targets\":[\"en\"]}]")
                        .build());
                server.enqueue(new MockResponse.Builder().body("{\"charLimit\":100}").build());
                server.enqueue(new MockResponse.Builder().body("{\"translatedText\":[\"bonjour\",\"salut\"]}").build());
                LibreTranslateClient client = new LibreTranslateClient();
                Map<String, List<String>> languages = client.languages();
                assertEquals(languages.get("en"), List.of("fr", "en"));
                assertFalse(languages.containsKey("pb"));
                assertEquals(client.charLimit(), 100);
                assertEquals(client.translate(List.of("hello", "hi"), "en", "fr"), List.of("bonjour", "salut"));
            } finally {
                if (previous == null) {
                    System.clearProperty("refine.libretranslate.url");
                } else {
                    System.setProperty("refine.libretranslate.url", previous);
                }
            }
        }
    }
    ✓ • 0ms

## Activity

    $ rg -n 'REFINE_PORT|REFINE_AUTOSAVE|JAVA_OPTIONS|refine.ini' refine.bat | head -35
    22:rem JAVA_OPTIONS
    38:echo     /c ^<path^>               Path to the refine.ini file. Default: .\refine.ini.
    85:if "!REFINE_INI_PATH!" == "" set REFINE_INI_PATH=refine.ini
    100:if "%~1"=="/p" set "REFINE_PORT=%~2" & shift & shift & goto loop
    129:if not "%JAVA_OPTIONS%" == "" goto gotJavaOptions
    130:set JAVA_OPTIONS=
    132:set OPTS=%OPTS% %JAVA_OPTIONS%
    147:if not "%REFINE_PORT%" == "" goto gotPort
    148:set REFINE_PORT=3333
    150:set OPTS=%OPTS% -Drefine.port=%REFINE_PORT%
    ✓ • 0ms

## Activity

    $ sed -n '112,165p' refine.bat
    :checkVars
    
    rem --- Check JAVA_HOME -------------------------------------------------------
    
    if not "%JAVA_HOME%" == "" goto gotJavaHome
    echo You must set JAVA_HOME to point at your Java Development Kit installation
    echo.
    echo If you don't know how to do this, follow the instructions at
    echo.
    echo   https://openrefine.org/docs/manual/installing#java
    echo.
    
    goto fail
    :gotJavaHome
    
    rem ----- Verify and Set Required Environment Variables -----------------------
    
    if not "%JAVA_OPTIONS%" == "" goto gotJavaOptions
    set JAVA_OPTIONS=
    :gotJavaOptions
    set OPTS=%OPTS% %JAVA_OPTIONS%
    
    if not "%REFINE_MEMORY%" == "" goto gotMemory
    set REFINE_MEMORY=1400M
    if not "%REFINE_MIN_MEMORY%" == "" goto gotMemory
    set REFINE_MIN_MEMORY=256M
    
    :gotMemory
    set OPTS=%OPTS% -Xms%REFINE_MIN_MEMORY% -Xmx%REFINE_MEMORY% -Drefine.memory=%REFINE_MEMORY%
    
    if not "%REFINE_MAX_FORM_CONTENT_SIZE%" == "" goto gotMaxFormContentSize
    set REFINE_MAX_FORM_CONTENT_SIZE=1048576
    :gotMaxFormContentSize
    set OPTS=%OPTS% -Drefine.max_form_content_size=%REFINE_MAX_FORM_CONTENT_SIZE%
    
    if not "%REFINE_PORT%" == "" goto gotPort
    set REFINE_PORT=3333
    :gotPort
    set OPTS=%OPTS% -Drefine.port=%REFINE_PORT%
    
    if not "%REFINE_INTERFACE%" == "" goto gotInterface
    set REFINE_INTERFACE=127.0.0.1
    :gotInterface
    set OPTS=%OPTS% -Drefine.interface=%REFINE_INTERFACE%
    
    if not "%REFINE_HOST%" == "" goto gotHost
    if "%REFINE_INTERFACE%" == "" goto skipHost
    set REFINE_HOST=%REFINE_INTERFACE%
    :gotHost
    set OPTS=%OPTS% -Drefine.host=%REFINE_HOST%
    :skipHost
    
    if not "%REFINE_WEBAPP%" == "" goto gotWebApp
    set REFINE_WEBAPP=main\webapp
    ✓ • 0ms

## Activity

    $ rg -n 'load_configs\(' refine; sed -n '120,155p' refine; sed -n '80,108p' refine.bat
    69:load_configs() {
            fi
        elif [ "$WGET" ] ; then
            no_proxy=127.0.0.1 wget -O - $URL > /dev/null 2>&1
            if [ "$?" = "4" ] ; then
                NOT_RUNNING="1"
            fi
        fi
    
        if [ -z "${NOT_RUNNING}" ] ; then
            if [ "$CURL" ] ; then
                RUNNING=`curl --noproxy 127.0.0.1 -s $URL | grep "$CHECK_STR"`
            elif [ "$WGET" ] ; then
                RUNNING=`no_proxy=127.0.0.1 wget -O - $URL| grep "$CHECK_STR"`
            fi
    
            if [ -z "${RUNNING}" ] ; then
                error "OpenRefine isn't running on $URL. Maybe a proxy issue?"
            fi
        else
            RUNNING=""
        fi
    }
    
    get_version() {
        VERSION="$1"
    
        if [ -z "$VERSION" ] ; then
            fail "Must specify a version number"
        fi
    
        NUM_VERSION=`echo $VERSION | sed -E 's/-.*//g'`
    
        if [ "${NUM_VERSION}" = "" ] ; then
            fail "${VERSION} is not a valid version number"
        fi
    
        )
    )
    
    :readIniFile
    rem --- Read ini file ---------------------------------------------------------
    if "!REFINE_INI_PATH!" == "" set REFINE_INI_PATH=refine.ini
    if not exist !REFINE_INI_PATH! (
     echo Error: "!REFINE_INI_PATH!" does not exist.
     exit /b 1
    )
    for /f "usebackq tokens=1,* delims== " %%a in (`type "!REFINE_INI_PATH!" ^| findstr /R /B /V "^# ^; ^$"`) do (
        set "%%a=%%b"
    )
    
    rem ----- Parse the command line args -----------------------------------------
    
    :loop
    if "%~1"=="" goto checkVars
    if "%~1"=="/?" goto usage
    if "%~1"=="/h" goto usage
    if "%~1"=="/p" set "REFINE_PORT=%~2" & shift & shift & goto loop
    if "%~1"=="/i" set "REFINE_INTERFACE=%~2" & shift & shift & goto loop
    if "%~1"=="/H" set "REFINE_HOST=%~2" & shift & shift & goto loop
    if "%~1"=="/w" set "REFINE_WEBAPP=%~2" & shift & shift & goto loop
    if "%~1"=="/m" set "REFINE_MEMORY=%~2" & set "REFINE_MIN_MEMORY=%~2" & shift & shift & goto loop
    if "%~1"=="/d" set "REFINE_DATA_DIR=%~2" & shift & shift & goto loop
    if "%~1"=="/debug" set "OPTS=%OPTS% -Xdebug -Xrunjdwp:transport=dt_socket,address=8000,server=y,suspend=n" & shift & goto loop
    if "%~1"=="/x" set "REFINE_EXTRA_OPTS=%~2" & shift & shift & goto loop
    if "%~1"=="/jmx" set "OPTS=%OPTS% -Dcom.sun.management.jmxremote" & shift & goto loop
    ✓ • 0ms

## Activity

    $ sed -n '65,80p' refine
            OPTS+=("$@")
        fi
    }
    
    load_configs() {
       TEMP_CONFIG=$(mktemp -t refine.XXXXXXX)
       if [ "${TEMP_CONFIG}" = "" ] ; then
           error "Could not create temporary file to load configurations"
       fi
       cat $1 | grep -E "^[A-Z]" | sed 's/^\([^=]*\)=\(.*\)$/export \1=(\2)/' > ${TEMP_CONFIG}
       . ${TEMP_CONFIG}
       rm ${TEMP_CONFIG}
    }
    
    check_macosx() {
        if [ "$OS" != "macosx" ] ; then
    ✓ • 0ms

## Activity

    file changes: Completed · 2 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src/com/google/refine/operations/column/LibreTranslateClient.java
    @@ -32,3 +32,3 @@
         public LibreTranslateClient() {
    -        endpoint = URI.create(System.getProperty("refine.libretranslate.url", "http://127.0.0.1:5000"));
    +        endpoint = URI.create(setting("refine.libretranslate.url", "REFINE_LIBRETRANSLATE_URL", "http://127.0.0.1:5000"));
             String host = endpoint.getHost();
    @@ -39,5 +39,5 @@
             }
    -        timeout = Duration.ofSeconds(Integer.getInteger("refine.libretranslate.timeout", 30));
    -        batchSize = Integer.getInteger("refine.libretranslate.batch_size", 20);
    -        retries = Integer.getInteger("refine.libretranslate.retries", 2);
    +        timeout = Duration.ofSeconds(Integer.parseInt(setting("refine.libretranslate.timeout", "REFINE_LIBRETRANSLATE_TIMEOUT", "30")));
    +        batchSize = Integer.parseInt(setting("refine.libretranslate.batch_size", "REFINE_LIBRETRANSLATE_BATCH_SIZE", "20"));
    +        retries = Integer.parseInt(setting("refine.libretranslate.retries", "REFINE_LIBRETRANSLATE_RETRIES", "2"));
             if (batchSize < 1 || timeout.isNegative() || timeout.isZero() || retries < 0) {
    @@ -48,2 +48,10 @@
     
    +    private static String setting(String property, String environment, String defaultValue) {
    +        String configured = System.getProperty(property);
    +        if (configured == null || configured.isBlank()) {
    +            configured = System.getenv(environment);
    +        }
    +        return configured == null || configured.isBlank() ? defaultValue : configured;
    +    }
    +
         private JsonNode request(String path, Object body) throws IOException, InterruptedException {
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/refine
    @@ -495,14 +495,2 @@
     
    -    if [ "$REFINE_LIBRETRANSLATE_URL" ] ; then
    -        add_option "-Drefine.libretranslate.url=$REFINE_LIBRETRANSLATE_URL"
    -    fi
    -    if [ "$REFINE_LIBRETRANSLATE_BATCH_SIZE" ] ; then
    -        add_option "-Drefine.libretranslate.batch_size=$REFINE_LIBRETRANSLATE_BATCH_SIZE"
    -    fi
    -    if [ "$REFINE_LIBRETRANSLATE_TIMEOUT" ] ; then
    -        add_option "-Drefine.libretranslate.timeout=$REFINE_LIBRETRANSLATE_TIMEOUT"
    -    fi
    -    if [ "$REFINE_LIBRETRANSLATE_RETRIES" ] ; then
    -        add_option "-Drefine.libretranslate.retries=$REFINE_LIBRETRANSLATE_RETRIES"
    -    fi
     

## Activity

    $ git diff -- refine; git status --short | head -20
    diff --git a/refine b/refine
    index 790b8ea..d7c2f7f 100755
    --- a/refine
    +++ b/refine
    @@ -493,6 +493,7 @@ run() {
             add_option "-Drefine.autosave=$REFINE_AUTOSAVE_PERIOD"
         fi
    
    +
         CLASSPATH="$REFINE_CLASSES_DIR${SEP}$REFINE_LIB_DIR/*"
    
         RUN_CMD=("$JAVA" -cp "$CLASSPATH" "${OPTS[@]}" "com.google.refine.Refine")
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/langs/translation-en.json
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    ✓ • 0ms

## Activity

    file changes: Completed · 1 changes
    Update { move_path: None }: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/refine
    @@ -495,3 +495,2 @@
     
    -
         CLASSPATH="$REFINE_CLASSES_DIR${SEP}$REFINE_LIB_DIR/*"

## Activity

    $ ./refine lint > /tmp/translate-lint.log 2>&1
    ✓ • 2.31s

## Activity

    $ git diff --check
    ✓ • 0ms

## Activity

    $ node --check main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
    ✓ • 0ms

## Activity

    $ python3 -m json.tool main/webapp/modules/core/langs/translation-en.json
    {
        "name": "English",
        "core-index/slogan": "A power tool for working with messy data",
        "core-about/definition": "OpenRefine is a power tool for working with messy data. Use it to improve data consistency, link it to data registries such as Wikidata, augment it with data from other sources, transform data into different formats for other tools to consume, and contribute data back to their sources. OpenRefine is not a web service but a desktop app that runs on your own computer, so you can process sensitive data privately.",
        "core-about/contributors": "Contributors (in chronological order)",
        "core-about/history": "OpenRefine was originally developed as 'Freebase Gridworks' by <a href='$1'>$2</a>. Metaweb was acquired by <a href='$3'>$4</a> in July 2010 and they renamed the product Google Refine. In October, 2012, the product was renamed OpenRefine as it transitioned to a community supported project.",
        "core-about/thanks": "Special Thanks",
        "core-index/help": "Help",
        "core-index/about": "About",
        "core-index/version": "Version",
        "core-index/new-version": "New Version",
        "core-index/refine-version": "Version $1",
        "core-index/refine-version-copied": "Copied version information to your clipboard!",
        "core-index/refine-version-copy-to-clipboard": "Copy version information to your clipboard",
        "core-index/refine-extensions": "Extensions: $1",
        "core-index/new-version-available": "Download OpenRefine $1 now.",
        "core-index/notification-opt-in": "Do you want to be notified of new OpenRefine releases and events?",
        "core-index/notification-privacy-info": "privacy info",
        "core-index/change-value": "Change value of preference key",
        "core-index/delete-key": "Delete preference key",
        "core-index/preferences": "Preferences",
        "core-index/key": "Key",
        "core-index/value": "Value",
        "core-index/actions": "Actions",
        "core-index/add-pref": "Add preference",
        "core-index/pref-key": "Preference key value:",
        "core-index/prefs-loading-failed": "Failed to load the preferences.",
        "core-index/rows-loading-failed": "Failed to load the rows.",
        "core-index/edit": "Edit",
        "core-index/delete": "Delete",
        "core-index/new-proj-name": "New project name:",
        "core-index/error-rename": "Failed to rename project:",
        "core-index/no-proj": "No existing project. Select 'Create Project' on the left to create a new project.",
        "core-index/try-these": "If you have no data to work with, try these",
        "core-index/sample-data": "sample data sets",
        "core-index/change-metadata-value": "Change value of metadata key",
        "core-index/name": "Project name",
        "core-index/tags": "Tags",
        "core-index/title": "Title",
        "core-index/license": "License",
        "core-index/homepage": "Homepage",
        "core-index/image": "Image",
        "core-index/created": "Create time",
        "core-index/modified": "Last modified time",
        "core-index/creator": "Creator",
        "core-index/contributors": "Contributors",
        "core-index/subject": "Subject",
        "core-index/description": "Description",
        "core-index/rowCount": "Row count",
        "core-index/metaDatas": "Project metadata",
        "core-index/customMetadata": "Custom metadata (JSON)",
        "core-index/id": "Project ID",
        "core-index/no-custom-functions": "No custom functions",
        "core-index/add-custom-function": "Add a new function below",
        "core-index/importOptionMetadata": "Import option metadata (JSON)",
        "core-index/navigate-home": "Navigate to the home screen",
        "core-index-create/create-proj": "Create project",
        "core-index-create/starting": "Starting",
        "core-index-create/done": "Done.",
        "core-index-create/min-remaining": "$1 minutes remaining",
        "core-index-create/sec-remaining": "$1 seconds remaining",
        "core-index-create/almost-done": "almost done\u2026",
        "core-index-create/memory-usage": "Memory usage: $1% ($2/$3MB)",
        "core-index-create/no-details": "No technical details.",
        "core-index-create/question": "Create a project by importing data. What kinds of data files can I import?",
        "core-index-create/formats": "TSV, CSV, *SV, Excel (.xls and .xlsx), JSON, XML, RDF as XML, and Google Data documents are all supported. Support for other formats can be added with OpenRefine extensions.",
        "core-index-create/from": "Get data from",
        "core-index-extensions/extensions": "Extensions",
        "core-index-extensions/open-extension-directory": "Open extensions directory",
        "core-index-extensions/list-extensions-header": "Installed extensions",
        "core-index-extensions/extensions-documentation-button": "Documentation",
        "core-index-extensions/extensions-discovery-button": "Discover extensions",
        "core-index-extensions/extensions-table-bundled": "Bundled",
        "core-index-extensions/extensions-table-name": "Extension",
        "core-index-import/import-proj": "Import project",
        "core-index-import/locate": "Locate an existing Refine project file or use a URL (.tar or .tar.gz):",
        "core-index-import/file": "Project file",
        "core-index-import/or": "Or from URL",
        "core-index-import/rename": "Re-name project (optional)",
        "core-index-import/inspecting": "Inspecting selected files\u2026",
        "core-index-import/warning-name": "Please name the project.",
        "core-index-import/errors": "Errors:",
        "core-index-import/creating-proj": "Creating project\u2026",
        "core-index-import/import": "Import?",
        "core-index-import/name": "Name",
        "core-index-import/mime-type": "Media type",
        "core-index-import/format": "Format",
        "core-index-import/size": "Size",
        "core-index-import/warning-select": "Please select at least one file.",
        "core-index-import/inspecting-files": "Inspecting<br/>selected files\u2026",
        "core-index-import/unknown-err": "Unknown error",
        "core-index-import/error": "Error:",
        "core-index-import/select-file": "Select files to import",
        "core-index-import/single-project": "OpenRefine can only import multiple files into a single project if all selected files have the same file format.",
        "core-index-import/several-file": "There are several files available. Please select the ones to import.",
        "core-index-import/sel-by-extension": "Select by extension",
        "core-index-import/sel-by-regex": "Select by regex on file names",
        "core-index-import/match-count": "$1 {{plural:$1|match|matches}}",
        "core-index-import/file-count": "$1 {{plural:$1|file|files}}",
        "core-index-import/files-selected": "$1 of $2 {{plural:$2|file|files}} selected",
        "core-index-import/parsing-options": "Configure parsing options",
        "core-index-import/project-name": "Project&nbsp;name",
        "core-index-import/project-tags": "Tags",
        "core-index-import/updating-preview": "Updating preview\u2026",
        "core-index-import/parse-as": "Parse data as",
        "core-index-import/this-computer": "This Computer",
        "core-index-import/warning-data-file": "You must specify a data file to import.",
        "core-index-import/warning-import-file": "You must specify a project file.",
        "core-index-import/warning-import-url": "You must specify a correct url.",
        "core-index-import/warning-import-input": "You must specify either a project file / url.",
        "core-index-import/warning-import-two-input": "You must specify only one input field.",
        "core-index-import/delete-import-file": "Clear file",
        "core-index-import/uploading-data": "Uploading data\u2026",
        "core-index-import/web-address": "Web Addresses (URLs)",
        "core-index-import/warning-web-address": "You must specify a valid web address (URL) to import.",
        "core-index-import/invalid-url": "Invalid URL",
        "core-index-import/blank-url": "Blank URL",
        "core-index-import/downloading-data": "Downloading data\u2026",
        "core-index-import/clipboard": "Clipboard",
        "core-index-import/warning-clipboard": "You must paste some data to import.",
        "core-index-import/uploading-pasted-data": "Uploading pasted data\u2026",
        "core-index-import/locate-files": "Locate one or more files on your computer to upload:",
        "core-index-import/drag-files": "Drag files here",
        "core-index-import/sort-files-header": "Sort files",
        "core-index-import/sort-criteria-label": "Sort by:",
        "core-index-import/sort-order-label": "Order:",
        "core-index-import/sort-filename": "File name",
        "core-index-import/sort-filesize": "File size",
        "core-index-import/sort-asc": "Ascending",
        "core-index-import/sort-desc": "Descending",
        "core-index-import/enter-url": "Enter one or more web addresses (URLs) pointing to data to download:",
        "core-index-import/remove-row": "Remove this row",
        "core-index-import/clipboard-label": "Paste data from clipboard here:",
        "core-index-import/import-worksheet": "Worksheets to Import",
        "core-index-import/column-widths": "Column widths",
        "core-index-import/column-names": "Column names",
        "core-index-import/comma-separated": "comma separated numbers",
        "core-index-import/optional-separated": "optional, comma separated",
        "core-index-import/warning-record-path": "Please specify a record path first.",
        "core-index-import/pick-nodes": "Pick record nodes",
        "core-index-import/char-encoding": "Character&nbsp;encoding",
        "core-index-import/load-xml-rows-error": "The parsing of XML data failed",
        "core-index-import/load-json-rows-error": "The parsing of JSON data failed",
        "core-index-open/open-proj": "Open project",
        "core-index-open/name": "Name",
        "core-index-open/rename": "Rename",
        "core-index-open/edit-meta-data": "About",
        "core-index-open/edit-data-package": "Data package",
        "core-index-open/creator": "Creator",
        "core-index-open/contributors": "Contributors",
        "core-index-open/subject": "Subject",
        "core-index-open/description": "Description",
        "core-index-open/row-count": "Row&nbsp;Count",
        "core-index-open/last-mod": "Last&nbsp;modified",
        "core-index-open/del-title": "Delete this project",
        "core-index-open/del-body": "Are you sure you want to delete project \"$1\"?",
        "core-index-open/select-title": "Select project \"$1\"",
        "core-index-open/select-all-title": "Select all listed projects",
        "core-index-open/selected-count": "$1 {{plural:$1|project|projects}} selected",
        "core-index-open/del-selected": "Delete $1 {{plural:$1|project|projects}}",
        "core-index-open/del-selected-body": "Are you sure you want to delete $1 {{plural:$1|project|projects}}? This cannot be undone.",
        "core-index-open/warning-del-selected": "$1 {{plural:$1|project|projects}} could not be deleted.",
        "core-index-open/new-title": "New project name:",
        "core-index-open/warning-rename": "Failed to rename project:",
        "core-index-open/warning-proj-name": "You must specify a project name.",
        "core-index-open/warning-data-file": "You must specify a data file to upload or a URL to retrieve.",
        "core-index-open/browse": "Browse workspace directory",
        "core-index-open/tags": "Tags",
        "core-index-open/edit-tags": "Edit project tags",
        "core-index-open/edit-tags-desc": "Edit project tags (space and comma are delimiters):",
        "core-index-open/no-results-message": "No results",
        "core-index-open/search-placeholder": "Search",
        "core-index-lang/lang-settings": "Language settings",
        "core-index-lang/label": "Select preferred language",
        "core-index-lang/send-req": "Change language",
        "core-index-lang/page-reload": "The page will be refreshed to apply the change.",
        "core-index-parser/disable-auto-preview": "Disable auto preview",
        "core-index-parser/ignore-first": "Ignore first",
        "core-index-parser/lines-beg": "line(s) at beginning of file",
        "core-index-parser/parse-next": "Parse next",
        "core-index-parser/lines-header": "line(s) as column headers",
        "core-index-parser/discard-initial": "Discard initial",
        "core-index-parser/rows-data": "row(s) of data",
        "core-index-parser/load-at-most": "Load at most",
        "core-index-parser/parse-cell": "Attempt to parse cell<br>text into numbers",
        "core-index-parser/store-blank": "Store blank rows",
        "core-index-parser/store-blank-columns": "Store blank columns",
        "core-index-parser/store-nulls": "Store blank cells as nulls",
        "core-index-parser/blank-spanning-cells": "Pad cells spanning over multiple rows or columns with nulls",
        "core-index-parser/include-raw-templates": "Include templates and images as raw wikicode",
        "core-index-parser/parse-references": "Extract references in additional columns",
        "core-index-parser/wiki-base-url": "Reconcile to wiki with base URL",
        "core-index-parser/invalid-wikitext": "No table could be parsed. Are you sure this is a valid wiki table?",
        "core-index-parser/store-source": "Store file source",
        "core-index-parser/store-archive": "Store archive file",
        "core-index-parser/force-text": "Import all cells as text",
        "core-index-parser/preserve-empty": "Preserve empty strings",
        "core-index-parser/trim": "Trim leading &amp; trailing whitespace from strings",
        "core-index-parser/json-parser": "Click on the first JSON { } node corresponding to the first record to load.",
        "core-index-parser/parse-every": "Parse every",
        "core-index-parser/row-separator": "Rows are separated using:",
        "core-index-parser/row-separator-newline": "new line (\\n or \\r\\n)",
        "core-index-parser/row-separator-regex": "custom regex",
        "core-index-parser/lines-into-row": "lines into one row",
        "core-index-parser/col-separated-by": "Columns are separated by",
        "core-index-parser/commas": "commas (CSV)",
        "core-index-parser/tabs": "tabs (TSV)",
        "core-index-parser/custom": "custom",
        "core-index-parser/escape": "Escape special characters with \\",
        "core-index-parser/use-quote": "Use character",
        "core-index-parser/quote-delimits-cells": "to enclose cells containing column separators",
        "core-index-parser/click-xml": "Click on the first XML element corresponding to the first record to load.",
        "core-index-parser/column-names-label": "Column names (comma separated)",
        "core-index-parser/column-names-optional": "Comma separated",
        "core-index-parser/update-format-failed": "The request to parse and format the data failed",
        "core-index/hide-panel": "Hide panel",
        "core-index/show-panel": "Show panel",
        "core-dialogs/no-clustering-functions-and-distances": "The clustering functions and distances could not be loaded.",
        "core-dialogs/cluster-edit": "Cluster and edit column",
        "core-dialogs/cluster-size": "Cluster size",
        "core-dialogs/row-count": "Row count",
        "core-dialogs/cluster-values": "Values in cluster",
        "core-dialogs/merge": "Merge?",
        "core-dialogs/new-cell-val": "New cell value",
        "core-dialogs/use-this-val": "Use this value",
        "core-dialogs/browse-only-these": "Browse only these values",
        "core-dialogs/browse-this-cluster": "Browse this cluster",
        "core-dialogs/no-cluster-found": "No clusters were found with the selected method",
        "core-dialogs/click-cluster": "Click Cluster to find clusters on column \"$1\" using the parameters above.",
        "core-dialogs/try-another-method": "Try selecting another method above or changing its parameters",
        "core-dialogs/clustering": "Clustering\u2026",
        "core-dialogs/warning-check-boxes": "You must check some 'Merge?' checkboxes for your edits to be applied.",
        "core-dialogs/choices-in-cluster": "# Choices in cluster",
        "core-dialogs/rows-in-cluster": "# Rows in cluster",
        "core-dialogs/choice-avg-length": "Average length of choices",
        "core-dialogs/choice-var-length": "Length variance of choices",
        "core-dialogs/clusters-found": "<b>$1</b>&nbsp;{{plural:$1|cluster|clusters}} found",
        "core-dialogs/clusters-filtered": "<b>$1</b> {{plural:$1|cluster|clusters}} included from <b>$2</b> total",
        "core-dialogs/cluster-row-limit-exceeded": "Exceeded limit of $1 total choices",
        "core-dialogs/cluster-rows": "($1 rows)",
        "core-dialogs/cluster-descr": "Find groups of different cell values that might be other representations of the same thing. For example, \"New York\" and \"new york\" likely refer to the same concept and just differ by capitalization, and \"G\u00f6del\" and \"Godel\" probably refer to the same person.",
        "core-dialogs/find-more": "Find out more\u2026",
        "core-dialogs/method": "Method",
        "core-dialogs/key-collision": "Key collision",
        "core-dialogs/nearest-neighbor": "Nearest neighbor",
        "core-dialogs/keying-function": "Keying function",
        "core-dialogs/manage-clustering-functions": "Manage custom clustering functions",
        "core-dialogs/keying-functions": "Keying functions",
        "core-dialogs/distance-functions": "Distance functions",
        "core-dialogs/clusters-preview": "Clusters preview",
        "core-dialogs/expression-preview": "Expression preview",
        "core-dialogs/edit-function": "Edit function name and expression",
        "core-dialogs/edit-name": "Function name",
        "core-dialogs/custom-cluster-descr": "Personalize your clustering strategy by writing expressions in GREL, Jython, or Clojure to better align with your data, achieve more accurate results, and explore innovative approaches.",
        "clustering-keyers/fingerprint": "Fingerprint",
        "clustering-keyers/ngram-fingerprint": "n-Gram fingerprint",
        "clustering-keyers/metaphone3": "Metaphone3",
        "clustering-keyers/cologne-phonetic": "Cologne phonetic",
        "clustering-keyers/beider-morse": "Beider-Morse",
        "clustering-keyers/daitch-mokotoff": "Daitch-Mokotoff",
        "core-dialogs/distance-fun": "Distance function",
        "clustering-distances/levenshtein": "Levenshtein",
        "clustering-distances/ppm": "PPM",
        "core-dialogs/ngram-size": "n-Gram size",
        "core-dialogs/ngram-radius": "Radius",
        "core-dialogs/block-chars": "Block chars",
        "core-dialogs/reorder-column": "Re-order / Remove columns",
        "core-dialogs/drag-column": "Drag columns to re-order",
        "core-dialogs/drop-column": "Drop columns here to remove",
        "core-dialogs/add-all": "Add all",
        "core-dialogs/remove-all": "Remove all",
        "core-dialogs/template-export": "Templating export",
        "core-dialogs/template-prefix": "Prefix",
        "core-dialogs/template-rowt": "Row template",
        "core-dialogs/template-rows": "Row separator",
        "core-dialogs/template-suffix": "Suffix",
        "core-dialogs/template-preview": "Template preview",
        "core-dialogs/idling": "Idling\u2026",
        "core-dialogs/updating": "Updating\u2026",
        "core-dialogs/scatterplot-matrix": "Scatterplot matrix",
        "core-dialogs/focusing-on": "focusing on",
        "core-dialogs/focusing-on-column": " (focusing on $1)",
        "core-dialogs/processing": "Processing\u2026",
        "core-dialogs/error-getColumnInfo": "Error calling 'get-columns-info'",
        "core-dialogs/column-not-numeric": "Scatterplot requires a numeric column (green values). The column $1 has less than 50% numeric data. If a column has numerical data but is stored as text (black color), then use Column->Edit Cells->Common Transforms->to Number to convert.",
        "core-dialogs/no-other-numeric-columns": "No other numeric columns (columns with more than 50% numeric data (green values)) to compare with column $1.",
        "core-dialogs/no-column-dataset": "There are no columns in this dataset",
        "core-dialogs/linear-plot": "Linear plot",
        "core-dialogs/logarithmic-plot": "Logarithmic Plot",
        "core-dialogs/rotated-counter-clock": "Rotated 45\u00b0 counter-clockwise",
        "core-dialogs/no-rotation": "No rotation",
        "core-dialogs/rotated-clock": "Rotated 45\u00b0 clockwise",
        "core-dialogs/small-dot": "Small dot size",
        "core-dialogs/regular-dot": "Regular dot size",
        "core-dialogs/big-dot": "Big dot size",
        "core-dialogs/cell-fields": "The current cell. It has a few fields: 'value', 'recon' and 'errorMessage'.",
        "core-dialogs/cell-value": "The current cell's value. This is a shortcut for 'cell.value'.",
        "core-dialogs/row-fields": "The current row. It has 5 fields: 'flagged', 'starred', 'index', 'cells', and 'record'.",
        "core-dialogs/cells-of-row": "The cells of the current row. This is a shortcut for 'row.cells'. A particular cell can be retrieved with 'cells.&lt;column name>' if the &lt;column name> is a single word, or with 'cells[\"&lt;column name>\"] otherwise.",
        "core-dialogs/row-index": "The current row's index. This is a shortcut for 'row.index'.",
        "core-dialogs/record-fields": "One or more rows grouped together to form a record; object has more fields, details at <a href=\"https://openrefine.org/docs/manual/expressions#record\">Records</a>",
        "core-dialogs/returns": "returns",
        "core-dialogs/from": "From",
        "core-dialogs/expression": "Expression",
        "core-dialogs/reuse": "Reuse",
        "core-dialogs/remove": "Remove",
        "core-dialogs/error": "Error",
        "core-dialogs/no-syntax-err": "No syntax error",
        "core-dialogs/internal-err": "Internal error",
        "core-dialogs/language": "Language",
        "core-dialogs/preview": "Preview",
        "core-dialogs/add-property": "Add property",
        "core-dialogs/suggested-properties": "Suggested properties",
        "core-dialogs/history": "History",
        "core-dialogs/starred": "Starred",
        "core-dialogs/help": "Help",
        "core-dialogs/help/grelreference": "View the GREL reference in the OpenRefine User Manual for further details",
        "core-dialogs/opt-code-applied": "Option code successfully applied.",
        "core-dialogs/error-apply-code": "Error applying option code",
        "core-dialogs/sql-exporter": "Export SQL",
        "core-dialogs/custom-tab-exp": "Export custom tabular",
        "core-dialogs/select-columns-dialog": "Select columns",
        "core-dialogs/unstar-expression": "Unstar expression?",
        "core-dialogs/content": "Content",
        "core-dialogs/download": "Download",
        "core-dialogs/upload": "Upload",
        "core-dialogs/opt-code": "Option Code",
        "core-dialogs/sel-and-ord": "Select and order columns to export",
        "core-dialogs/opt-for": "Options for",
        "core-dialogs/for-recon-cell": "For reconciled cells, output",
        "core-dialogs/match-ent-name": "Matched entity's name",
        "core-dialogs/cell-content": "Cell's content",
        "core-dialogs/match-ent-id": "Matched entity's ID",
        "core-dialogs/link-match": "Link to matched entity's page",
        "core-dialogs/out-not-unmatch": "Output nothing for unmatched cells",
        "core-dialogs/date-format": "For date/time values, use format",
        "core-dialogs/date-iso": "ISO 8601, e.g., 2011-08-24T18:36:10+08:00",
        "core-dialogs/short-format": "Short locale format",
        "core-dialogs/medium-format": "Medium locale format",
        "core-dialogs/long-format": "Long locale format",
        "core-dialogs/full-format": "Full locale format",
        "core-dialogs/custom": "Custom",
        "core-dialogs/local-time": "Use local time zone",
        "core-dialogs/omit-time": "Omit time",
        "core-dialogs/out-col-header": "Output column headers",
        "core-dialogs/out-empty-row": "Output empty rows (i.e. all cells are null)",
        "core-dialogs/ignore-facets": "Ignore facets and filters and export all rows",
        "core-dialogs/line-based": "Line-based text formats",
        "core-dialogs/other-format": "Other formats",
        "core-dialogs/tsv": "Tab-separated values (TSV)",
        "core-dialogs/csv": "Comma-separated values (CSV)",
        "core-dialogs/custom-separator": "Custom separator",
        "core-dialogs/excel": "Excel (.xls)",
        "core-dialogs/excel-xml": "Excel in XML (.xlsx)",
        "core-dialogs/html-table": "HTML table",
        "core-dialogs/char-enc": "Character encoding",
        "core-dialogs/line-sep": "Line separator",
        "core-dialogs/lb-formats-quotation": "Always quote text",
        "core-dialogs/upload-to": "Upload to",
        "core-dialogs/json-text": "The following JSON text encodes the options you have set in the other tabs. You can copy it out and save it for later, and paste it back in and click Apply to re-use the same options.",
        "core-dialogs/columnType": "SQL type",
        "core-dialogs/for-include-structure-checkbox": "Include CREATE DATABASE command",
        "core-dialogs/for-include-drop-statement-checkbox": "Include DROP statement",
        "core-dialogs/for-include-content-checkbox": "Include INSERT INTO command",
        "core-dialogs/tableNameLabel": "Table name",
        "core-dialogs/sql-exporter-field-name-header": "Field name",
        "core-dialogs/sql-exporter-sql-type-header": "SQL type",
        "core-dialogs/sql-exporter-size-header": "Size",
        "core-dialogs/sql-exporter-allow-null-header": "Allow null",
        "core-dialogs/sql-exporter-default-header": "Default",
        "core-dialogs/sqlExporterTrimColumns": "Trim column names",
        "core-dialogs/sqlExporterIgnoreFacets": "Ignore facets and filters and export all rows",
        "core-dialogs/sqlExporterOutputEmptyRows": "Output empty row (i.e. all cells null)",
        "core-dialogs/for-include-if-exist-drop-stmt-checkbox": "Include 'IF EXISTS' in DROP statement",
        "core-dialogs/for-null-cell-value-to-empty-str-label": "Convert null value to NULL in INSERT",
        "core-dialogs/choose-export-destination": "Please choose the destination for project export",
        "core-dialogs/export-to-local": "OpenRefine project archive to file",
        "core-dialogs/missing-bad-template": "Missing or bad template",
        "core-dialogs/could-not-stringify": "Error: Could not stringify JSON error object.",
        "core-dialogs/new-function-name": "New function name",
        "core-dialogs/add-function": "Add new custom clustering function",
        "core-dialogs/name": "Name",
        "core-dialogs/action": "Action",
        "core-dialogs/should-return-number": "your expression should return a number",
        "core-dialogs/remove-duplicate-rows": "Remove duplicate rows",
        "core-dialogs/remove-duplicate-rows-col-select": "Select columns used to identify duplicate rows",
        "core-buttons/no-criteria-selected": "At least one column needs to be selected to identify duplicates.",
        "core-facets/remove-facet": "Remove this facet",
        "core-facets/minimize-facet": "Toggle between the minimization and maximization of this facet",
        "core-facets/reset": "reset",
        "core-facets/invert": "invert",
        "core-facets/change": "change",
        "core-facets/click-to-edit": "Click to edit expression",
        "core-facets/sort-by": "Sort by",
        "core-facets/name": "name",
        "core-facets/count": "count",
        "core-facets/cluster": "Cluster",
        "core-facets/auto-update": "Auto-update",
        "core-facets/current-exp": "Current expression",
        "core-facets/facet-choices": "Facet choices as Tab Separated Values",
        "core-facets/loading": "Loading\u2026",
        "core-facets/choice-count": "$1 {{plural:$1|choice|choices}}",
        "core-facets/too-many-choices": "$1 choices total, too many to display",
        "core-facets/set-choice-count": "Set choice count limit",
        "core-facets/edit": "edit",
        "core-facets/facet-by-count": "Facet by choice counts",
        "core-facets/edit-based-col": "Edit facet's Expression based on Column",
        "core-facets/edit-facet-exp": "Edit facet's Expression",
        "core-facets/set-max-choices": "Set the maximum number of choices shown in each text facet (too many will slow down the application)",
        "core-facets/case-sensitive": "case sensitive",
        "core-facets/regular-exp": "regular expression",
        "core-facets/time": "Time",
        "core-facets/non-time": "Non-Time",
        "core-facets/blank": "Blank",
        "core-facets/error": "Error",
        "core-facets/unknown-error": "Unknown error",
        "core-facets/linear-plot": "Linear plot",
        "core-facets/linear-plot-abbr": "lin",
        "core-facets/logar-plot": "Logarithmic plot",
        "core-facets/logar-plot-abbr": "log",
        "core-facets/rotated-counter-clock": "Rotated 45\u00b0 counter-clockwise",
        "core-facets/no-rotation": "No rotation",
        "core-facets/rotated-clock": "Rotated 45\u00b0 clockwise",
        "core-facets/small-dot": "Small dot size",
        "core-facets/regular-dot": "Regular dot size",
        "core-facets/big-dot": "Big dot size",
        "core-facets/export-plot": "Export plot",
        "core-facets/numeric": "Numeric",
        "core-facets/value-range": "$1 \u2014 $2",
        "core-project/open": "Open",
        "core-project/permalink": "Permalink",
        "core-project/export": "Export",
        "core-project/help": "Help",
        "core-project/starting": "Starting up",
        "core-project/facet-filter": "Facet / Filter",
        "core-project/undo-redo": "Undo / Redo",
        "core-project/extensions": "Extensions",
        "core-project/proj-name": "Click to rename project",
        "core-project/use-facets": "Using facets and filters",
        "core-project/use-to-select": "Use facets and filters to select subsets of your data to act on. Choose facet and filter methods from the menus at the top of each data column.",
        "core-project/not-sure": "Not sure how to get started?",
        "core-project/watch-cast": "Watch these screencasts",
        "core-project/refreshing-facet": "Refreshing facets\u2026",
        "core-project/update-facets": "Update all facets",
        "core-project/clear-selection": "Clear selection in all facets",
        "core-project/remove-all": "Remove all facets",
        "core-project/export-project": "Export project",
        "core-project/project-data-package": "Project data package",
        "core-project/tab-value": "Tab-separated value",
        "core-project/comma-sep": "Comma-separated value",
        "core-project/html-table": "HTML table",
        "core-project/excel": "Excel (.xls)",
        "core-project/excel-xml": "Excel 2007+ (.xlsx)",
        "core-project/odf": "ODF spreadsheet",
        "core-project/custom-tabular": "Custom tabular\u2026",
        "core-project/sql-export": "SQL\u2026",
        "core-project/templating": "Templating\u2026",
        "core-project/json-invalid": "Invalid JSON format: $1",
        "core-project/undo-history": "Infinite undo history",
        "core-project/mistakes": "Don't worry about making mistakes. Every change you make will be shown here, and you can undo your changes anytime.",
        "core-project/learn-more": "Learn more &raquo;",
        "core-project/apply": "Apply&hellip;",
        "core-project/extract": "Extract&hellip;",
        "core-project/filter": "Filter",
        "core-project/extract-history": "Extract operation history",
        "core-project/operation-history-json": "Operation history JSON",
        "core-project/extract-save": "Extract and save parts of your operation history as JSON that you can apply to this or other projects in the future.",
        "core-project/apply-operation": "Apply operation history",
        "core-project/map-columns": "Map recipe columns to project columns",
        "core-project/recipe-required-columns": "Required columns:",
        "core-project/recipe-created-columns": "Created columns:",
        "core-project/columns-in-the-recipe": "In the recipe",
        "core-project/columns-in-the-project": "In the project",
        "core-project/error-created-column": "The created column name \"$1\" should not exist in the project yet, as applying the recipe will create it.",
        "core-project/paste-json": "Select a file or paste an extracted JSON history of operations to perform:",
        "core-project/percent-complete": "$1% complete",
        "core-project/other-processes": "($1 other pending {{plural:$1|process|processes}})",
        "core-project/cancel-all": "{{plural:$1|Cancel|Cancel all}}",
        "core-project/canceling": "Canceling\u2026",
        "core-project/last-op-er": "The last operation encountered some errors:",
        "core-project/continue-remaining": "Continue with the remaining operations?",
        "core-project/applied-n-operations": "$1 operations applied",
        "core-project/undo": "Undo",
        "core-project/confirm-erasure-of-project-history": "Confirm deletion of project history",
        "core-project/applying-change-erases-entries": "Applying this change will overwrite the following {{plural:$1|history entry|$1 history entries}}:",
        "core-project/do-not-warn": "Do not warn about overwriting history entries in the future",
        "core-recon/add-std-srv": "Add standard service",
        "core-recon/service-documentation": "Service documentation",
        "core-recon/cell-type": "Reconcile each cell to an entity of one of these types:",
        "core-recon/col-detail": "Also use relevant details from other columns:",
        "core-recon/against-type": "Reconcile against type:",
        "core-recon/no-type": "Reconcile against no particular type",
        "core-recon/auto-match": "Auto-match candidates with high confidence",
        "core-recon/warning-type-sugg": "Sorry, we can't suggest any type for your data. Please specify a type yourself below.",
        "core-recon/column": "Column",
        "core-recon/type": "Type",
        "core-recon/include": "Include",
        "core-recon/as-property": "As property",
        "core-recon/contact-service": "Contacting reconciliation service",
        "core-recon/error-contact": "Error contacting recon service",
        "core-recon/wd-recon-lang": "en",
        "core-recon/recon-col": "Reconcile column $1",
        "core-recon/pick-service": "Select a service to reconcile against:",
        "core-recon/disable-next-button": "Pick a service to continue",
        "core-recon/enter-url": "Enter the service's URL",
        "core-recon/cell-contains": "Each cell contains:",
        "core-recon/max-candidates": "Maximum number of candidates to return",
        "core-recon/service-title": "Services",
        "core-recon/url-already-registered": "This reconciliation service is already registered.",
        "core-util-enc/select-enc": "Select encoding",
        "core-util-enc/common": "Common encodings",
        "core-util-enc/all": "All encodings",
        "core-util-enc/encoding": "Encoding",
        "core-util-enc/aliases": "Aliases",
        "core-util-enc/working": "Working",
        "core-util-enc/invalid-date": "Invalid date string",
        "core-views/edit-cell": "Edit this cell",
        "core-views/choose-match": "Choose new match",
        "core-views/match-all-cells": "Match this item to this and all identical cells",
        "core-views/match-this-cell": "Match this item to this cell",
        "core-views/create-topic-cells": "Create a new item for this and all identical cells",
        "core-views/create-topic-cell": "Create a new item for this cell",
        "core-views/create-topic": "Create new item",
        "core-views/search-match": "Search for match",
        "core-views/see-more": "See more",
        "core-views/see-less": "See less",
        "core-views/item-to-match": "Item to match",
        "core-views/not-valid-number": "Not a valid number.",
        "core-views/not-valid-date": "Not a valid date.",
        "core-views/match-this": "Match this cell only",
        "core-views/match-other": "Match other cells with same content",
        "core-views/search-for": "Search for",
        "core-views/match-cell": "Match this cell",
        "core-views/match-identical": "Match all identical cells",
        "core-views/recon-stats": "$1% matched, $2% new, $3% to be reconciled",
        "core-views/facet": "Facet",
        "core-views/edit-cells": "Edit cells",
        "core-views/edit-column": "Edit column",
        "core-views/edit-all-columns": "Edit all columns",
        "core-views/transpose": "Transpose",
        "core-views/sort": "Sort\u2026",
        "core-views/sort/single": "Sort",
        "core-views/collapse-expand": "Hide/show columns to make viewing the data more convenient",
        "core-views/collapse-this": "Hide this column",
        "core-views/collapse-other": "Hide all other columns",
        "core-views/collapse-left": "Hide all columns to left",
        "core-views/collapse-right": "Hide all columns to right",
        "core-views/expand": "Show column '$1'",
        "core-views/expand-left": "Show all columns to the left",
        "core-views/expand-right": "Show all columns to the right",
        "core-views/reconcile": "Reconcile",
        "core-views/reconcile-tooltip": "Match this column's cells to items from external databases",
        "core-views/reverse": "Reverse",
        "core-views/remove-sort": "Remove sort",
        "core-views/sort-by": "Sort by",
        "core-views/sort-cell": "Sort cell values as",
        "core-views/warn-of-pending-sort": "There is a sort pending. The data visible on screen may not reflect the data this operation will act on.",
        "core-views/warning": "Warning",
        "core-views/pos-blank": "Position blanks and errors",
        "core-views/text": "text",
        "core-views/case-sensitive": "case-sensitive",
        "core-views/numbers": "numbers",
        "core-views/dates": "dates",
        "core-views/booleans": "booleans",
        "core-views/drag-drop": "Drag and drop to re-order",
        "core-views/forward": "forward",
        "core-views/sort-by-col": "sort by this column alone",
        "core-views/smallest-first": "smallest first",
        "core-views/largest-first": "largest first",
        "core-views/earliest-first": "earliest first",
        "core-views/latest-first": "latest first",
        "core-views/false-true": "false, then true",
        "core-views/true-false": "true, then false",
        "core-views/valid-values": "Valid values",
        "core-views/blanks": "Blanks",
        "core-views/errors": "Errors",
        "core-views/search-fb-topic": "Search for an item to match all filtered cells",
        "core-views/copy-recon-judg": "Copy recon judgments from column",
        "core-views/copy-to-col": "Copy to columns",
        "core-views/copy-opt": "Copying options",
        "core-views/apply-to-cell": "Apply to judged cells",
        "core-views/what-to-copy": "What to copy",
        "core-views/new-recon": "new recon judgments",
        "core-views/match-recon": "match recon judgments",
        "core-views/warning-other-col": "Please select some other column to copy to.",
        "core-views/warning-sel-judg": "Please select at least one kind of judgment to copy.",
        "core-views/start-recon": "Start reconciling\u2026",
        "core-views/recon-text-fb": "Reconcile text in this column with items in another data source",
        "core-views/data-extended-from": "Data extended from $1",
        "core-views/facets": "Facets",
        "core-views/by-judg": "By judgment",
        "core-views/judgment": "$1: judgment",
        "core-views/best-score": "Best candidate's score",
        "core-views/best-cand-score": "$1: best candidate's score",
        "core-views/best-type-match": "Best candidate's type match",
        "core-views/best-cand-type-match": "$1: best candidate's types match?",
        "core-views/best-name": "Best candidate's name match",
        "core-views/best-cand-name": "$1: best candidate's name match?",
        "core-views/best-edit-dist": "Best candidate's name edit distance",
        "core-views/best-cand-edit-dist": "$1: best candidate's name edit distance",
        "core-views/best-word-sim": "Best candidate's name word similarity",
        "core-views/best-cand-word-sim": "$1: best candidate's name word similarity",
        "core-views/best-type": "Best candidate's types",
        "core-views/best-cand-types": "$1: best candidate's types",
        "core-views/qa-facets": "QA facets",
        "core-views/judg-actions": "Judgment action type",
        "core-views/judg-actions2": "$1: judgment action type",
        "core-views/judg-hist": "Judgment action timestamp",
        "core-views/hist-entries": "$1: judgment action timestamp",
        "core-views/actions": "Actions",
        "core-views/add-column-with-URLs-of-matched-entities": "Add column with URLs of matched entities\u2026",
        "core-views/add-column-with-URLs-of-matched-entities-tooltip": "Add column with URLs of matched entities for all current filtered rows",
        "core-views/best-cand": "Match each cell to its best candidate",
        "core-views/best-cand2": "Match each cell to its best candidate in this column for all current filtered rows",
        "core-views/new-topic": "Create a new item for each cell\u2026",
        "core-views/new-topic2": "Mark to create one new item for each cell in this column for all current filtered rows",
        "core-views/new-topic/header": "Create a new item for each cell",
        "core-views/one-topic": "Create one new item for similar cells\u2026",
        "core-views/one-topic2": "Mark to create one new item for each group of similar cells in this column for all current filtered rows",
        "core-views/one-topic/header": "Create one new item for similar cells",
        "core-views/recon-mark-new-warning": "This column has not been reconciled yet. This action will mark cells to create new entities without checking if those entities already exist in the service.",
        "core-views/filtered-cell": "Match all filtered cells to\u2026",
        "core-views/filtered-cell2": "Search for a item to match all filtered cells to",
        "core-views/discard-judg": "Discard reconciliation judgments",
        "core-views/discard-judg2": "Discard reconciliation judgments in this column for all current filtered rows",
        "core-views/clear-recon": "Clear reconciliation data",
        "core-views/clear-recon2": "Clear reconciliation data in this column for all current filtered rows",
        "core-views/copy-recon": "Copy reconciliation data\u2026",
        "core-views/copy-recon2": "Copy this column's reconciliation data to other columns",
        "core-views/custom-facet": "Custom facet on column",
        "core-views/custom-numeric-label": "Custom numeric facet on column",
        "core-views/custom-numeric": "Custom numeric facet\u2026",
        "core-views/text-facet": "Text facet",
        "core-views/numeric-facet": "Numeric facet",
        "core-views/timeline-facet": "Timeline facet",
        "core-views/scatterplot-facet": "Scatterplot facet\u2026",
        "core-views/custom-text-facet": "Custom text facet\u2026",
        "core-views/custom-facets": "Customized facets",
        "core-views/word-facet": "Word facet",
        "core-views/add-id-column": "Add entity identifiers column\u2026",
        "core-views/add-id-column2": "Add a column containing entity identifiers from items",
        "core-views/add-id-col": "Add column containing entity identifiers on \"$1\"",
        "core-views/add-entity-URL-col": "Add column with URLs of matched entities",
        "core-views/duplicates-facet": "Duplicates facet",
        "core-views/numeric-log-facet": "Numeric log facet",
        "core-views/bounded-log-facet": "1-bounded numeric log facet",
        "core-views/text-length-facet": "Text length facet",
        "core-views/log-length-facet": "Log of text length facet",
        "core-views/unicode-facet": "Unicode char-code facet",
        "core-views/facet-error": "Facet by error",
        "core-views/facet-blank": "Facet by blank (null or empty string)",
        "core-views/facet-null": "Facet by null",
        "core-views/facet-empty-string": "Facet by empty string",
        "core-views/text-filter": "Text filter",
        "core-views/add-col-col": "Add column based on column",
        "core-views/new-col-name": "New column name",
        "core-views/on-error": "On error",
        "core-views/set-blank": "set to blank",
        "core-views/store-err": "store error",
        "core-views/cache-responses": "Cache responses",
        "core-views/copy-val": "copy value from original column",
        "core-views/warning-throttle-delay-input": "Throttle delay must be 0ms or greater.",
        "core-views/warning-col-name": "You must enter a column name.",
        "core-views/warning-function-name": "You must enter a function name.",
        "core-views/warning-delete-functions": "Are you sure you want to delete this function?",
        "core-views/add-col-recon-val": "Add columns from reconciled values\u2026",
        "core-views/translate-column": "Translate column\u2026",
        "core-views/translate-column-title": "Translate column",
        "core-views/translation-source": "Source language",
        "core-views/translation-target": "Target language",
        "core-views/translation-preview": "Preview",
        "core-views/translation-retry": "Retry connection",
        "core-views/translation-mixed": "Mixed-language cells are sent as one text; the result depends on LibreTranslate.",
        "core-views/add-col-recon-col": "Add columns from reconciled column",
        "core-views/warning-no-property": "Please select a property first.",
        "core-views/configure-col": "Configure this column",
        "core-views/remove-prop": "remove",
        "core-views/configure-prop": "configure",
        "core-views/no-settings": "No settings are available for this property.",
        "core-views/extend-not-reconciled": "This operation is only available on reconciled columns.",
        "core-views/extend-not-supported": "This reconciliation service does not support data extension. Try removing the service and adding it again. If the problem persists, contact the service provider.",
        "core-views/add-col-fetch": "Add column by fetching URLs based on column",
        "core-views/throttle-delay": "Throttle delay",
        "core-views/milli": "milliseconds",
        "core-views/url-fetch": "Formulate the URLs to fetch:",
        "core-views/http-headers": "HTTP headers to be used when fetching URLs",
        "core-views/enter-col-name": "Enter new column name",
        "core-views/join-col": "Join columns\u2026",
        "core-views/split-col": "Split column \"$1\" into several columns",
        "core-views/how-split": "How to split column",
        "core-views/how-split-cells": "How to split multi-valued cells",
        "core-views/by-sep": "by separator",
        "core-views/separator": "Separator",
        "core-views/reg-exp": "regular expression",
        "core-views/split-into": "Split into",
        "core-views/col-at-most": "columns at most (leave blank for no limit)",
        "core-views/field-len": "by field lengths",
        "core-views/by-case": "by transition from lowercase to uppercase",
        "core-views/by-number": "by transition from numbers to letters",
        "core-views/by-rev": "Reverse splitting order",
        "core-views/by-case-example": "[11Abc, Def22]",
        "core-views/by-case-rev-example": "[11A, bcD, ef22]",
        "core-views/by-number-example": "[11, AbcDef22]",
        "core-views/by-number-rev-example": "[11AbcDef, 22]",
        "core-views/list-int": "List of integers separated by commas, e.g. 5, 7, 15",
        "core-views/after-split": "After splitting",
        "core-views/guess-cell": "Guess cell type",
        "core-views/remove-col": "Remove this column",
        "core-views/specify-sep": "Please specify a separator.",
        "core-views/warning-no-length": "No field length is specified.",
        "core-views/warning-format": "The given field lengths are not properly formatted.",
        "core-views/check-format": "Please check the file format.",
        "core-views/split-into-col": "Split into several columns\u2026",
        "core-views/add-based-col": "Add column based on this column\u2026",
        "core-views/add-by-urls": "Add column by fetching URLs\u2026",
        "core-views/rename-col": "Rename this column\u2026",
        "core-views/move-to-beg": "Move column to beginning",
        "core-views/move-to-end": "Move column to end",
        "core-views/move-to-left": "Move column left",
        "core-views/move-to-right": "Move column right",
        "core-views/show-as": "Show as",
        "core-views/first": "first",
        "core-views/previous": "previous",
        "core-views/next": "next",
        "core-views/last": "last",
        "core-views/all": "All",
        "core-views/table-schema-validate": "Validate",
        "core-views/facet-star": "Facet by star",
        "core-views/starred-rows": "Starred rows",
        "core-views/facet-flag": "Facet by flag",
        "core-views/flagged-rows": "Flagged rows",
        "core-views/blank-rows": "Blank rows",
        "core-views/blank-values": "Blank values per column",
        "core-views/blank-records": "Blank records per column",
        "core-views/non-blank-values": "Non-blank values per column",
        "core-views/non-blank-records": "Non-blank records per column",
        "core-views/edit-rows": "Edit rows",
        "core-views/star-rows": "Star rows",
        "core-views/unstar-rows": "Unstar rows",
        "core-views/flag-rows": "Flag rows",
        "core-views/unflag-rows": "Unflag rows",
        "core-views/remove-matching": "Remove matching rows",
        "core-views/remove-duplicates": "Remove duplicate rows",
        "core-views/keep-only-matching": "Keep only matching rows",
        "core-views/edit-col": "Edit columns",
        "core-views/reorder-remove": "Re-order / remove columns\u2026",
        "core-views/view": "Hide / Show",
        "core-views/collapse-all": "Hide all columns",
        "core-views/expand-all": "Show all columns",
        "core-views/display-null": "Show / Hide null values in cells",
        "core-views/reorder-perma": "Reorder rows permanently",
        "core-views/by": "By",
        "core-views/custom-text-trans": "Custom text transform on column",
        "core-views/keep-or": "keep original",
        "core-views/re-trans": "Re-transform up to",
        "core-views/times-chang": "times until no change",
        "core-views/enter-separator": "Enter separator to use between values",
        "core-views/what-separator": "What separator currently separates the values?",
        "core-views/transform": "Transform\u2026",
        "core-views/transform/header": "Transform",
        "core-views/common-transform": "Common transforms",
        "core-views/trim-all": "Trim leading and trailing whitespace\u2026",
        "core-views/trim-all/header": "Trim leading and trailing whitespace",
        "core-views/trim-all/single": "Trim leading and trailing whitespace",
        "core-views/collapse-white": "Collapse consecutive whitespace\u2026",
        "core-views/collapse-white/header": "Collapse consecutive whitespace",
        "core-views/collapse-white/single": "Collapse consecutive whitespace",
        "core-views/unescape-html": "Unescape HTML entities\u2026",
        "core-views/unescape-html/header": "Unescape HTML entities",
        "core-views/unescape-html/single": "Unescape HTML entities",
        "core-views/replace-smartquotes": "Replace smart quotes with ASCII\u2026",
        "core-views/replace-smartquotes/header": "Replace smart quotes with ASCII",
        "core-views/replace-smartquotes/single": "Replace smart quotes with ASCII",
        "core-views/titlecase": "To titlecase\u2026",
        "core-views/titlecase/header": "To titlecase",
        "core-views/titlecase/single": "To titlecase",
        "core-views/uppercase": "To uppercase\u2026",
        "core-views/uppercase/header": "To uppercase",
        "core-views/uppercase/single": "To uppercase",
        "core-views/lowercase": "To lowercase\u2026",
        "core-views/lowercase/header": "To lowercase",
        "core-views/lowercase/single": "To lowercase",
        "core-views/to-number": "To number\u2026",
        "core-views/to-number/header": "To number",
        "core-views/to-number/single": "To number",
        "core-views/to-date": "To date\u2026",
        "core-views/to-date/header": "To date",
        "core-views/to-date/single": "To date",
        "core-views/to-text": "To text\u2026",
        "core-views/to-text/header": "To text",
        "core-views/to-text/single": "To text",
        "core-views/blank-out": "To null\u2026",
        "core-views/blank-out/header": "To null",
        "core-views/blank-out/single": "To null",
        "core-views/blank-out-empty": "To empty string\u2026",
        "core-views/blank-out-empty/header": "To empty string",
        "core-views/blank-out-empty/single": "To empty string",
        "core-views/replace": "Replace\u2026",
        "core-views/replace/header": "Replace",
        "core-views/fill-down": "Fill down",
        "core-views/blank-down": "Blank down",
        "core-views/split-cells": "Split multi-valued cells\u2026",
        "core-views/split-cells/header": "Split multi-valued cells",
        "core-views/join-cells": "Join multi-valued cells\u2026",
        "core-views/cluster-edit": "Cluster and edit\u2026",
        "core-views/transp-cell": "Transpose cells across columns into rows",
        "core-views/from-col": "From column",
        "core-views/to-col": "To column",
        "core-views/transp-into": "Transpose into",
        "core-views/two-new-col": "Two new columns",
        "core-views/key-col": "Key column",
        "core-views/contain-names": "(containing original columns' names)",
        "core-views/val-col": "Value column",
        "core-views/contain-val": "(containing original cells' values)",
        "core-views/one-col": "One column",
        "core-views/prepend-name": "prepend the original column's name to each cell",
        "core-views/follow-by": "followed by",
        "core-views/before-val": "before the cell's value",
        "core-views/ignore-blank": "Ignore blank cells",
        "core-views/fill-other": "Fill down in other columns",
        "core-views/spec-new-name": "Please specify the new key column's name.",
        "core-views/spec-new-val": "Please specify the new value column's name.",
        "core-views/spec-col-name": "Please specify the new column's name.",
        "core-views/spec-separator": "Please specify the separator between original column names and cell values.",
        "core-views/how-many-rows": "How many rows to transpose?",
        "core-views/expect-two": "Expected an integer at least 2.",
        "core-views/columnize": "Columnize by key/value columns",
        "core-views/new-column-name": "New column name",
        "core-views/note-col": "Note column (optional)",
        "core-views/sel-col-val": "Please select one key column and one value column that are different from one another.",
        "core-views/cannot-same": "If specified, the note column cannot be the same as the key column or the value column.",
        "core-views/transp-cell-row": "Transpose cells across columns into rows\u2026",
        "core-views/transp-cell-col": "Transpose cells in rows into columns\u2026",
        "core-views/columnize-col": "Columnize by key/value columns\u2026",
        "core-views/data-type": "Data type:",
        "core-views/cell-content": "Cell content",
        "core-views/number": "number",
        "core-views/boolean": "boolean",
        "core-views/date": "date",
        "core-views/ctrl-enter": "Ctrl-Enter",
        "core-views/rows": "rows",
        "core-views/records": "records",
        "core-views/show": "Show",
        "core-views/hide": "Hide",
        "core-views/text-to-find": "Find",
        "core-views/replacement-text": "Replace with",
        "core-views/case-insensitive": "case insensitive",
        "core-views/whole-word": "whole word",
        "core-views/finding-info1": "Leave blank to add the replacement string after each character.",
        "core-views/finding-info2": "Check \"regular expression\" to find special characters (new lines, tabulations\u2026) or complex patterns.",
        "core-views/replacement-info": "If \"regular expression\" option is checked and finding pattern contains groups delimited with parentheses, $0 will return the complete string matching the pattern, and $1, $2\u2026 the 1st, 2nd\u2026 group.",
        "core-views/replace-dont-escape": "use \\n for new lines, \\t for tabulation, \\\\n for \\n, \\\\t for \\t.",
        "core-views/warning-regex": "Invalid regular expression : $1",
        "core-views/use-values-as-identifiers-note": "Reconciliation identifiers will not be validated.",
        "core-views/use-values-as-identifiers": "Use values as identifiers\u2026",
        "core-views/use-values-as-identifiers/header": "Use values as identifiers",
        "core-views/use-values-as-identifiers2": "Mark cells as reconciled with their values as identifiers",
        "core-views/choose-reconciliation-service": "Choose a reconciliation service",
        "core-views/entity-URL": "Entity URL",
        "core-views/service-does-not-associate-URLs-to-the-entities-it-contains": "The reconciliation service does not associate URLs to the entities it contains.",
        "core-views/choose-reconciliation-service-alert": "Please choose a reconciliation service first.",
        "core-views/column-join": "Join columns",
        "core-views/column-join-before-column-picker": "Select and order columns to join",
        "core-views/column-join-before-options": "Select options",
        "core-views/column-join-field-separator": "Separator between the content of each column",
        "core-views/column-join-field-separator-advice": "Enter one or more characters, or keep blank to join the columns without separator.",
        "core-views/column-join-replace-nulls": "Replace nulls with",
        "core-views/column-join-skip-nulls": "Skip nulls.",
        "core-views/column-join-replace-nulls-advice": "Enter one or more characters, or keep blank to replace nulls with blank strings.",
        "core-views/column-join-write-selected-column": "Write result in selected column.",
        "core-views/column-join-copy-to-new-column": "Write result in new column named",
        "core-views/column-join-delete-joined-columns": "Delete joined columns.",
        "core-views/column-join-dont-escape": "In separator and nulls substitutes, use \\n for new lines, \\t for tabulation, \\\\n for \\n, \\\\t for \\t.",
        "core-views/cell-edit-date-help": "Input in ISO 8601 date format such as 1987-03-04T03:43:30Z",
        "core-views/total-rows": "$1 rows",
        "core-views/total-records": "$1 records",
        "core-views/total-matching-rows": "$1 matching rows <span id=\"summary-total\">($2 total)</span>",
        "core-views/total-matching-records": "$1 matching records <span id=\"summary-total\">($2 total)</span>",
        "core-views/add-rows": "Add blank rows",
        "core-views/add-rows/header": "Add new rows",
        "core-views/add-rows/prepend-blank": "Prepend one row",
        "core-views/add-rows/append-blank": "Append one row",
        "core-views/add-rows/open-dialog": "Add multiple rows",
        "core-views/add-rows/count-label": "Number of blank rows",
        "core-views/add-rows/insertion-label": "Insertion point",
        "core-views/add-rows/description": "Use the form to prepend new rows",
        "core-views/add-rows/label": "Create more rows",
        "core-views/add-rows/beginning-option": "Beginning",
        "core-views/add-rows/end-option": "End",
        "core-buttons/cancel": "Cancel",
        "core-buttons/ok": "&nbsp;&nbsp;OK&nbsp;&nbsp;",
        "core-buttons/import-proj": "Import project",
        "core-buttons/apply-all": "Apply all",
        "core-buttons/select-all": "Select all",
        "core-buttons/deselect-all": "Deselect all",
        "core-buttons/select": "Select",
        "core-buttons/deselect": "Deselect",
        "core-buttons/startover": "&laquo; start over",
        "core-buttons/conf-pars-opt": "Configure parsing options &raquo;",
        "core-buttons/reselect-files": "&laquo; re-select files",
        "core-buttons/create-project": "Create project &raquo;",
        "core-buttons/next": "Next &raquo;",
        "core-buttons/previous": "Back",
        "core-buttons/add-url": "Add another URL",
        "core-buttons/update-preview": "Update&nbsp;preview",
        "core-buttons/pick-record": "Pick record elements",
        "core-buttons/merge-cluster": "Merge selected &amp; re-cluster",
        "core-buttons/merge-close": "Merge selected &amp; Close",
        "core-buttons/export-cluster": "Export clusters",
        "core-buttons/close": "Close",
        "core-buttons/reset": "Reset",
        "core-buttons/reset-template": "Reset template",
        "core-buttons/export": "Export",
        "core-buttons/preview": "Preview",
        "core-buttons/download": "Download",
        "core-buttons/upload": "Upload",
        "core-buttons/apply": "Apply",
        "core-buttons/enter": "Enter",
        "core-buttons/esc": "Esc",
        "core-buttons/refresh": "Refresh",
        "core-buttons/reset-all": "Reset all",
        "core-buttons/remove-all": "Remove all",
        "core-buttons/perform-op": "Run operations",
        "core-buttons/add-std-svc": "Add standard service",
        "core-buttons/start-recon": "Start reconciling...",
        "core-buttons/add-service": "Add service",
        "core-buttons/dont-reconcile": "Don't reconcile cell",
        "core-buttons/new-topic": "New item",
        "core-buttons/match": "Match",
        "core-buttons/copy": "Copy",
        "core-buttons/transpose": "Transpose",
        "core-buttons/apply-to-all": "Apply to all identical cells",
        "core-buttons/discover-services": "Discover services...",
        "core-buttons/yes": "Yes",
        "core-buttons/no": "No",
        "core-buttons/manage-clustering": "Manage clustering fuctions",
        "core-buttons/add-keying-function": "Add new keying function",
        "core-buttons/add-distance-function": "Add new distance function",
        "core-buttons/apply-anyway": "Apply anyway",
        "core-buttons/edit": "Edit",
        "core-buttons/remove": "Remove",
        "core-import-formats/text/line-based": "Line-based text files",
        "core-import-formats/text/line-based/*sv": "CSV / TSV / separator-based files",
        "core-import-formats/text/line-based/fixed-width": "Fixed-width field text files",
        "core-import-formats/text/rdf/nt": "RDF/N-Triples files",
        "core-import-formats/text/rdf/n3": "RDF/N3 files",
        "core-import-formats/text/rdf/ttl": "RDF/Turtle files",
        "core-import-formats/text/rdf/xml": "RDF/XML files",
        "core-import-formats/text/rdf/ld+json": "JSON-LD files",
        "core-import-formats/text/xml": "XML files",
        "core-import-formats/binary/text/xml/xls/xlsx": "Excel files",
        "core-import-formats/text/xml/ods": "Open Document Format spreadsheets (.ods)",
        "core-import-formats/text/json": "JSON files",
        "core-import-formats/text/marc": "MARC files",
        "core-import-formats/text/wiki": "Wikitext",
        "core-import-formats/text": "Text files",
        "core-import-formats/binary": "Binary files",
        "core-import-formats/service": "Services"
    }
    ✓ • 0ms

## Activity

    $ git status --short
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/langs/translation-en.json
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    ✓ • 0ms

## Assistant

Implemented **Translate column** beneath **Add columns from reconciled values**. The dialog loads supported language pairs and the character limit from local LibreTranslate, previews visible rows, and uses the existing Add Column error choices. The backend translates filtered rows in cancellable batches and creates one undoable column only after the operation succeeds. Settings are documented in [refine.ini](/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/refine.ini).

Lint, JavaScript syntax, JSON validation, and whitespace checks passed. **The feature is not fully verified:** the repository build fails in existing importer code, so the new Java code and focused client test could not be run through a clean build.

## User

Do i have to rebuild this or something?

## Assistant

Yes. The change includes Java backend code, so **rebuild OpenRefine and restart it**, then refresh the browser:

```bash
./refine build
./refine
```

The build currently fails on importer compilation errors outside the translation changes, so the feature will not be usable until that build succeeds. I can investigate those errors next.

## User

Build fails: ./refine
Using refine.ini for configuration
-------------------------------------------------------------------------------------------------
You have 30678M of free memory.
Your current configuration is set to use 1400M of memory.
OpenRefine can run better when given more memory. Read our FAQ on how to allocate more memory here:
https://openrefine.org/docs/manual/installing#increasing-memory-allocation
-------------------------------------------------------------------------------------------------

11:34:44.044 [            refine_server] Java runtime version 21.0.13.0.3+1-1-26.04.1-Ubuntu from java.home: /usr/lib/jvm/java-21-openjdk-amd64 (0ms)
11:34:44.046 [            refine_server] Java VM: Ubuntu OpenJDK 64-Bit Server VM 21.0.13.0.3+1-1-26.04.1-Ubuntu mixed mode, sharing (2ms)
11:34:44.047 [            refine_server] refine.memory size: 1400M JVM Max heap: 1400.0 MBytes (0ms)
11:34:44.076 [            refine_server] Starting Server bound to http://127.0.0.1:3333 (29ms)
11:34:44.079 [            refine_server] Initializing context: '/' from '/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp' (3ms)
11:34:44.123 [            refine_server] Starting autoreloading scanner...  (43ms)
11:34:44.139 [..pse.jetty.server.Server] jetty-10.0.19; built: 2023-12-15T20:38:32.477Z; git: 8492d1c78f122bb30cce20aecfa07e7283facd47; jvm 21.0.13.0.3+1-1-26.04.1-Ubuntu (16ms)
11:34:44.428 [..dardDescriptorProcessor] NO JSP Support for /, did not find org.eclipse.jetty.jsp.JettyJspServlet (288ms)
11:34:44.434 [..DefaultSessionIdManager] Session workerName=node0 (6ms)
11:34:44.446 [...handler.ContextHandler] Started o.e.j.w.WebAppContext@2f162cc0{OpenRefine,/,file:///home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/,AVAILABLE}{/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp} (11ms)
11:34:44.456 [..erver.AbstractConnector] Started ServerConnector@dd05255{HTTP/1.1, (http/1.1)}{127.0.0.1:3333} (9ms)
11:34:44.476 [..pse.jetty.server.Server] Started RefineServer@4d465b11{STARTING}[10.0.19,sto=30000] @678ms (19ms)
Gtk-Message: 23:34:44.599: Failed to load module "canberra-gtk-module"
Gtk-Message: 23:34:44.600: Failed to load module "canberra-gtk-module"
11:34:44.871 [                   refine] Starting OpenRefine 3.10-SNAPSHOT [TRUNK] ... (395ms)
11:34:44.871 [                   refine] Initializing FileProjectManager with data dir: /home/ryan/.local/share/openrefine (0ms)
11:34:44.873 [       FileProjectManager] Using workspace directory: /home/ryan/.local/share/openrefine (2ms)
11:34:44.874 [       FileProjectManager] Loading workspace: /home/ryan/.local/share/openrefine/workspace.json (0ms)
11:34:44.950 [                butterfly] Starting butterfly ... (75ms)
11:34:44.950 [                butterfly] Properties loaded from /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/WEB-INF/butterfly.properties (0ms)
11:34:44.950 [                butterfly] Autoreloading is enabled (0ms)
11:34:44.966 [                butterfly] > process properties (15ms)
11:34:44.966 [                butterfly]  Butterfly home: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp (0ms)
11:34:44.966 [                butterfly] < process properties (0ms)
11:34:44.967 [                butterfly] > load modules (0ms)
11:34:44.973 [                butterfly] < load modules (6ms)
11:34:44.973 [                butterfly] > create modules (0ms)
11:34:44.978 [                butterfly] < create modules (5ms)
11:34:44.978 [                butterfly] > load module wirings (0ms)
11:34:44.978 [                butterfly]  Loaded module wirings from: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/WEB-INF/modules.properties (0ms)
11:34:44.979 [                butterfly] < load module wirings (0ms)
11:34:44.979 [                butterfly] > wire modules (0ms)
11:34:44.979 [                butterfly]  mounting modules (0ms)
11:34:44.979 [                butterfly]  No mount point defined for module 'database', mounting to '/extension/database' (0ms)
11:34:44.979 [                butterfly]  No mount point defined for module 'jython', mounting to '/extension/jython' (0ms)
11:34:44.979 [                butterfly]  No mount point defined for module 'pc-axis', mounting to '/extension/pc-axis' (0ms)
11:34:44.979 [                butterfly]  No mount point defined for module 'wikidata', mounting to '/extension/wikidata' (0ms)
11:34:44.979 [                butterfly] < wire modules (0ms)
11:34:44.979 [                butterfly] > configure modules (0ms)
11:34:45.120 [                butterfly] < configure modules (140ms)
11:34:45.120 [                butterfly] > initialize modules (0ms)
11:34:45.198 [         butterfly.module]  Error initializing module core by script function init() (78ms)
org.mozilla.javascript.EcmaError: TypeError: [JavaPackage com.google.refine.commands.column.AddColumnByTranslationCommand] is not a function, it is object. (file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js#111)
        at org.mozilla.javascript.ScriptRuntime.constructError(ScriptRuntime.java:4692)
        at org.mozilla.javascript.ScriptRuntime.constructError(ScriptRuntime.java:4673)
        at org.mozilla.javascript.ScriptRuntime.typeError(ScriptRuntime.java:4705)
        at org.mozilla.javascript.ScriptRuntime.typeErrorById(ScriptRuntime.java:4710)
        at org.mozilla.javascript.ScriptRuntime.notFunctionError(ScriptRuntime.java:4774)
        at org.mozilla.javascript.ScriptRuntime.notFunctionError(ScriptRuntime.java:4765)
        at org.mozilla.javascript.ScriptRuntime.newObject(ScriptRuntime.java:2748)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2._c_registerCommands_1(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js:111)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2._c_init_8(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js:380)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2.call(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js)
        at org.mozilla.javascript.ContextFactory.doTopCall(ContextFactory.java:383)
        at org.mozilla.javascript.ScriptRuntime.doTopCall(ScriptRuntime.java:3940)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2.call(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js)
        at edu.mit.simile.butterfly.ButterflyModuleImpl.scriptInit(ButterflyModuleImpl.java:642)
        at edu.mit.simile.butterfly.ButterflyModuleImpl.init(ButterflyModuleImpl.java:96)
        at edu.mit.simile.butterfly.Butterfly.initializeModule(Butterfly.java:463)
        at edu.mit.simile.butterfly.Butterfly.configure(Butterfly.java:438)
        at edu.mit.simile.butterfly.Butterfly.init(Butterfly.java:295)
        at org.eclipse.jetty.servlet.ServletHolder$Wrapper.init(ServletHolder.java:1305)
        at org.eclipse.jetty.servlet.ServletHolder.initServlet(ServletHolder.java:633)
        at org.eclipse.jetty.servlet.ServletHolder.getServlet(ServletHolder.java:486)
        at org.eclipse.jetty.servlet.ServletHolder.prepare(ServletHolder.java:731)
        at org.eclipse.jetty.servlet.ServletHandler.doHandle(ServletHandler.java:524)
        at org.eclipse.jetty.server.handler.ScopedHandler.handle(ScopedHandler.java:131)
        at org.eclipse.jetty.security.SecurityHandler.handle(SecurityHandler.java:598)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextHandle(ScopedHandler.java:223)
        at org.eclipse.jetty.server.session.SessionHandler.doHandle(SessionHandler.java:1580)
        at org.eclipse.jetty.server.handler.ScopedHandler.handle(ScopedHandler.java:131)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.handler.gzip.GzipHandler.handle(GzipHandler.java:822)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextHandle(ScopedHandler.java:223)
        at org.eclipse.jetty.server.handler.ContextHandler.doHandle(ContextHandler.java:1384)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextScope(ScopedHandler.java:176)
        at org.eclipse.jetty.servlet.ServletHandler.doScope(ServletHandler.java:484)
        at org.eclipse.jetty.server.session.SessionHandler.doScope(SessionHandler.java:1553)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextScope(ScopedHandler.java:174)
        at org.eclipse.jetty.server.handler.ContextHandler.doScope(ContextHandler.java:1306)
        at org.eclipse.jetty.server.handler.ScopedHandler.handle(ScopedHandler.java:129)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at com.google.refine.ValidateHostHandler.handle(ValidateHostHandler.java:97)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.Server.handle(Server.java:563)
        at org.eclipse.jetty.server.HttpChannel$RequestDispatchable.dispatch(HttpChannel.java:1598)
        at org.eclipse.jetty.server.HttpChannel.dispatch(HttpChannel.java:753)
        at org.eclipse.jetty.server.HttpChannel.handle(HttpChannel.java:501)
        at org.eclipse.jetty.server.HttpConnection.onFillable(HttpConnection.java:287)
        at org.eclipse.jetty.io.AbstractConnection$ReadCallback.succeeded(AbstractConnection.java:314)
        at org.eclipse.jetty.io.FillInterest.fillable(FillInterest.java:100)
        at org.eclipse.jetty.io.SelectableChannelEndPoint$1.run(SelectableChannelEndPoint.java:53)
        at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1144)
        at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:642)
        at java.base/java.lang.Thread.run(Thread.java:1583)
11:34:45.254 [                butterfly] < initialize modules (55ms)
11:34:45.255 [                butterfly] GET / [main] (0ms)
11:34:45.400 [                butterfly] GET /extension/database/styles/database-import.css [main] (145ms)
11:34:45.400 [                butterfly] GET /index-bundle.js [main] (0ms)
11:34:45.400 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (145ms)
11:34:45.400 [                butterfly] GET /wirings.js [main] (145ms)
11:34:45.400 [                butterfly] GET /images/logo-gem-126.svg [main] (0ms)
11:34:49.819 [                butterfly] GET / [main] (4418ms)
11:34:49.886 [                butterfly] GET /images/logo-gem-126.svg [main] (67ms)
11:34:49.886 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (67ms)
11:34:49.886 [                butterfly] GET /wirings.js [main] (0ms)
11:34:49.886 [                butterfly] GET /index-bundle.js [main] (0ms)
11:34:49.886 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:34:49.914 [                butterfly] GET /images/favicon.png [main] (27ms)
11:34:50.512 [                butterfly] GET / [main] (598ms)
11:34:50.571 [                butterfly] GET /wirings.js [main] (58ms)
11:34:50.571 [                butterfly] GET /index-bundle.js [main] (58ms)
11:34:50.571 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:34:50.571 [                butterfly] GET /images/logo-gem-126.svg [main] (58ms)
11:34:50.571 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (58ms)
11:34:50.602 [                butterfly] GET /images/favicon.png [main] (30ms)
11:34:50.973 [                butterfly] GET / [main] (371ms)
11:34:51.021 [                butterfly] GET /images/logo-gem-126.svg [main] (47ms)
11:34:51.021 [                butterfly] GET /extension/database/styles/database-import.css [main] (47ms)
11:34:51.021 [                butterfly] GET /wirings.js [main] (0ms)
11:34:51.021 [                butterfly] GET /index-bundle.js [main] (0ms)
11:34:51.021 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (0ms)
11:34:51.053 [                butterfly] GET /images/favicon.png [main] (32ms)
11:34:51.139 [                butterfly] GET / [main] (86ms)
11:34:51.210 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (70ms)
11:34:51.211 [                butterfly] GET /wirings.js [main] (0ms)
11:34:51.211 [                butterfly] GET /images/logo-gem-126.svg [main] (0ms)
11:34:51.211 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:34:51.211 [                butterfly] GET /index-bundle.js [main] (0ms)
11:34:51.239 [                butterfly] GET /images/favicon.png [main] (28ms)
11:34:58.059 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (6819ms)
11:34:58.059 [                butterfly] GET /extension/database/styles/database-import.css [main] (6819ms)
11:34:58.078 [                butterfly] GET /.well-known/appspecific/com.chrome.devtools.json [main] (19ms)
11:35:01.020 [                butterfly] GET / [main] (2942ms)
11:35:01.075 [                butterfly] GET /.well-known/appspecific/com.chrome.devtools.json [main] (54ms)
11:35:01.078 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (2ms)
11:35:01.078 [                butterfly] GET /index-bundle.js [main] (0ms)
11:35:01.078 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:35:01.078 [                butterfly] GET /wirings.js [main] (0ms)
11:35:01.078 [                butterfly] GET /images/logo-gem-126.svg [main] (0ms)
11:35:01.110 [                butterfly] GET /images/favicon.png [main] (32ms)
11:35:07.337 [                butterfly] GET / [main] (6226ms)
11:35:07.395 [                butterfly] GET /.well-known/appspecific/com.chrome.devtools.json [main] (58ms)
11:35:07.395 [                butterfly] GET /wirings.js [main] (0ms)
11:35:07.395 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (0ms)
11:35:07.396 [                butterfly] GET /images/logo-gem-126.svg [main] (0ms)
11:35:07.396 [                butterfly] GET /index-bundle.js [main] (0ms)
11:35:07.396 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:35:07.428 [                butterfly] GET /images/favicon.png [main] (32ms)
^C^C^C^C^C11:35:32.311 [..pse.jetty.server.Server] Stopped RefineServer@4d465b11{STOPPING}[10.0.19,sto=30000] (24882ms)
11:35:32.311 [..gle.refine.RefineServer] Shutdown RefineServer@4d465b11{STOPPING}[10.0.19,sto=30000] (0ms)
11:35:33.325 [..erver.AbstractConnector] Stopped ServerConnector@dd05255{HTTP/1.1, (http/1.1)}{127.0.0.1:3333} (1014ms)
11:35:33.327 [                butterfly] Stopping Butterfly... (2ms)
11:35:33.328 [                butterfly] done. (0ms)
11:35:33.330 [...handler.ContextHandler] Stopped o.e.j.w.WebAppContext@2f162cc0{OpenRefine,/,null,STOPPED}{/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp} (2ms)
ryan@ryan-laptop:~/Desktop/projects/openRefine-ryan11037-vincent1nguyen$ ./refine
Using refine.ini for configuration
-------------------------------------------------------------------------------------------------
You have 30678M of free memory.
Your current configuration is set to use 1400M of memory.
OpenRefine can run better when given more memory. Read our FAQ on how to allocate more memory here:
https://openrefine.org/docs/manual/installing#increasing-memory-allocation
-------------------------------------------------------------------------------------------------

11:35:52.528 [            refine_server] Java runtime version 21.0.13.0.3+1-1-26.04.1-Ubuntu from java.home: /usr/lib/jvm/java-21-openjdk-amd64 (0ms)
11:35:52.531 [            refine_server] Java VM: Ubuntu OpenJDK 64-Bit Server VM 21.0.13.0.3+1-1-26.04.1-Ubuntu mixed mode, sharing (2ms)
11:35:52.531 [            refine_server] refine.memory size: 1400M JVM Max heap: 1400.0 MBytes (0ms)
11:35:52.556 [            refine_server] Starting Server bound to http://127.0.0.1:3333 (25ms)
11:35:52.559 [            refine_server] Initializing context: '/' from '/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp' (2ms)
11:35:52.591 [            refine_server] Starting autoreloading scanner...  (32ms)
11:35:52.611 [..pse.jetty.server.Server] jetty-10.0.19; built: 2023-12-15T20:38:32.477Z; git: 8492d1c78f122bb30cce20aecfa07e7283facd47; jvm 21.0.13.0.3+1-1-26.04.1-Ubuntu (19ms)
11:35:52.886 [..dardDescriptorProcessor] NO JSP Support for /, did not find org.eclipse.jetty.jsp.JettyJspServlet (275ms)
11:35:52.891 [..DefaultSessionIdManager] Session workerName=node0 (4ms)
11:35:52.907 [...handler.ContextHandler] Started o.e.j.w.WebAppContext@2f162cc0{OpenRefine,/,file:///home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/,AVAILABLE}{/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp} (15ms)
11:35:52.919 [..erver.AbstractConnector] Started ServerConnector@dd05255{HTTP/1.1, (http/1.1)}{127.0.0.1:3333} (12ms)
11:35:52.939 [..pse.jetty.server.Server] Started RefineServer@4d465b11{STARTING}[10.0.19,sto=30000] @676ms (19ms)
Gtk-Message: 23:35:53.063: Failed to load module "canberra-gtk-module"
Gtk-Message: 23:35:53.063: Failed to load module "canberra-gtk-module"
11:35:53.349 [                   refine] Starting OpenRefine 3.10-SNAPSHOT [TRUNK] ... (410ms)
11:35:53.349 [                   refine] Initializing FileProjectManager with data dir: /home/ryan/.local/share/openrefine (0ms)
11:35:53.351 [       FileProjectManager] Using workspace directory: /home/ryan/.local/share/openrefine (2ms)
11:35:53.352 [       FileProjectManager] Loading workspace: /home/ryan/.local/share/openrefine/workspace.json (0ms)
11:35:53.420 [                butterfly] Starting butterfly ... (67ms)
11:35:53.420 [                butterfly] Properties loaded from /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/WEB-INF/butterfly.properties (0ms)
11:35:53.420 [                butterfly] Autoreloading is enabled (0ms)
11:35:53.432 [                butterfly] > process properties (11ms)
11:35:53.432 [                butterfly]  Butterfly home: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp (0ms)
11:35:53.432 [                butterfly] < process properties (0ms)
11:35:53.432 [                butterfly] > load modules (0ms)
11:35:53.437 [                butterfly] < load modules (4ms)
11:35:53.437 [                butterfly] > create modules (0ms)
11:35:53.440 [                butterfly] < create modules (3ms)
11:35:53.440 [                butterfly] > load module wirings (0ms)
11:35:53.440 [                butterfly]  Loaded module wirings from: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/WEB-INF/modules.properties (0ms)
11:35:53.440 [                butterfly] < load module wirings (0ms)
11:35:53.440 [                butterfly] > wire modules (0ms)
11:35:53.440 [                butterfly]  mounting modules (0ms)
11:35:53.441 [                butterfly]  No mount point defined for module 'database', mounting to '/extension/database' (0ms)
11:35:53.441 [                butterfly]  No mount point defined for module 'jython', mounting to '/extension/jython' (0ms)
11:35:53.441 [                butterfly]  No mount point defined for module 'pc-axis', mounting to '/extension/pc-axis' (0ms)
11:35:53.441 [                butterfly]  No mount point defined for module 'wikidata', mounting to '/extension/wikidata' (0ms)
11:35:53.441 [                butterfly] < wire modules (0ms)
11:35:53.441 [                butterfly] > configure modules (0ms)
11:35:53.573 [                butterfly] < configure modules (131ms)
11:35:53.573 [                butterfly] > initialize modules (0ms)
11:35:53.679 [         butterfly.module]  Error initializing module core by script function init() (106ms)
org.mozilla.javascript.EcmaError: TypeError: [JavaPackage com.google.refine.commands.column.AddColumnByTranslationCommand] is not a function, it is object. (file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js#111)
        at org.mozilla.javascript.ScriptRuntime.constructError(ScriptRuntime.java:4692)
        at org.mozilla.javascript.ScriptRuntime.constructError(ScriptRuntime.java:4673)
        at org.mozilla.javascript.ScriptRuntime.typeError(ScriptRuntime.java:4705)
        at org.mozilla.javascript.ScriptRuntime.typeErrorById(ScriptRuntime.java:4710)
        at org.mozilla.javascript.ScriptRuntime.notFunctionError(ScriptRuntime.java:4774)
        at org.mozilla.javascript.ScriptRuntime.notFunctionError(ScriptRuntime.java:4765)
        at org.mozilla.javascript.ScriptRuntime.newObject(ScriptRuntime.java:2748)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2._c_registerCommands_1(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js:111)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2._c_init_8(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js:380)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2.call(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js)
        at org.mozilla.javascript.ContextFactory.doTopCall(ContextFactory.java:383)
        at org.mozilla.javascript.ScriptRuntime.doTopCall(ScriptRuntime.java:3940)
        at org.mozilla.javascript.gen.file__home_ryan_Desktop_projects_openRefine_ryan11037_vincent1nguyen_main_webapp_modules_core_MOD_INF_controller_js_2.call(file:/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/modules/core/MOD-INF/controller.js)
        at edu.mit.simile.butterfly.ButterflyModuleImpl.scriptInit(ButterflyModuleImpl.java:642)
        at edu.mit.simile.butterfly.ButterflyModuleImpl.init(ButterflyModuleImpl.java:96)
        at edu.mit.simile.butterfly.Butterfly.initializeModule(Butterfly.java:463)
        at edu.mit.simile.butterfly.Butterfly.configure(Butterfly.java:438)
        at edu.mit.simile.butterfly.Butterfly.init(Butterfly.java:295)
        at org.eclipse.jetty.servlet.ServletHolder$Wrapper.init(ServletHolder.java:1305)
        at org.eclipse.jetty.servlet.ServletHolder.initServlet(ServletHolder.java:633)
        at org.eclipse.jetty.servlet.ServletHolder.getServlet(ServletHolder.java:486)
        at org.eclipse.jetty.servlet.ServletHolder.prepare(ServletHolder.java:731)
        at org.eclipse.jetty.servlet.ServletHandler.doHandle(ServletHandler.java:524)
        at org.eclipse.jetty.server.handler.ScopedHandler.handle(ScopedHandler.java:131)
        at org.eclipse.jetty.security.SecurityHandler.handle(SecurityHandler.java:598)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextHandle(ScopedHandler.java:223)
        at org.eclipse.jetty.server.session.SessionHandler.doHandle(SessionHandler.java:1580)
        at org.eclipse.jetty.server.handler.ScopedHandler.handle(ScopedHandler.java:131)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.handler.gzip.GzipHandler.handle(GzipHandler.java:822)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextHandle(ScopedHandler.java:223)
        at org.eclipse.jetty.server.handler.ContextHandler.doHandle(ContextHandler.java:1384)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextScope(ScopedHandler.java:176)
        at org.eclipse.jetty.servlet.ServletHandler.doScope(ServletHandler.java:484)
        at org.eclipse.jetty.server.session.SessionHandler.doScope(SessionHandler.java:1553)
        at org.eclipse.jetty.server.handler.ScopedHandler.nextScope(ScopedHandler.java:174)
        at org.eclipse.jetty.server.handler.ContextHandler.doScope(ContextHandler.java:1306)
        at org.eclipse.jetty.server.handler.ScopedHandler.handle(ScopedHandler.java:129)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at com.google.refine.ValidateHostHandler.handle(ValidateHostHandler.java:97)
        at org.eclipse.jetty.server.handler.HandlerWrapper.handle(HandlerWrapper.java:122)
        at org.eclipse.jetty.server.Server.handle(Server.java:563)
        at org.eclipse.jetty.server.HttpChannel$RequestDispatchable.dispatch(HttpChannel.java:1598)
        at org.eclipse.jetty.server.HttpChannel.dispatch(HttpChannel.java:753)
        at org.eclipse.jetty.server.HttpChannel.handle(HttpChannel.java:501)
        at org.eclipse.jetty.server.HttpConnection.onFillable(HttpConnection.java:287)
        at org.eclipse.jetty.io.AbstractConnection$ReadCallback.succeeded(AbstractConnection.java:314)
        at org.eclipse.jetty.io.FillInterest.fillable(FillInterest.java:100)
        at org.eclipse.jetty.io.SelectableChannelEndPoint$1.run(SelectableChannelEndPoint.java:53)
        at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1144)
        at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:642)
        at java.base/java.lang.Thread.run(Thread.java:1583)
11:35:53.749 [                butterfly] < initialize modules (70ms)
11:35:53.750 [                butterfly] GET / [main] (0ms)
11:35:53.878 [                butterfly] GET /wirings.js [main] (128ms)
11:35:53.879 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:35:53.879 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (0ms)
11:35:53.879 [                butterfly] GET /images/logo-gem-126.svg [main] (0ms)
11:35:53.879 [                butterfly] GET /index-bundle.js [main] (0ms)
11:35:55.620 [                butterfly] GET / [main] (1740ms)
11:35:55.696 [                butterfly] GET /wirings.js [main] (76ms)
11:35:55.698 [                butterfly] GET /index-bundle.js [main] (2ms)
11:35:55.698 [                butterfly] GET /extension/database/styles/jquery.contextMenu.css [main] (2ms)
11:35:55.698 [                butterfly] GET /images/logo-gem-126.svg [main] (2ms)
11:35:55.699 [                butterfly] GET /extension/database/styles/database-import.css [main] (0ms)
11:35:55.725 [                butterfly] GET /images/favicon.png [main] (26ms)
^C^C^C^C^C11:36:14.130 [..pse.jetty.server.Server] Stopped RefineServer@4d465b11{STOPPING}[10.0.19,sto=30000] (18405ms)
11:36:14.131 [..gle.refine.RefineServer] Shutdown RefineServer@4d465b11{STOPPING}[10.0.19,sto=30000] (0ms)
11:36:15.140 [..erver.AbstractConnector] Stopped ServerConnector@dd05255{HTTP/1.1, (http/1.1)}{127.0.0.1:3333} (1008ms)
11:36:15.141 [                butterfly] Stopping Butterfly... (1ms)
11:36:15.141 [                butterfly] done. (0ms)
11:36:15.143 [...handler.ContextHandler] Stopped o.e.j.w.WebAppContext@2f162cc0{OpenRefine,/,null,STOPPED}{/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp} (1ms)
ryan@ryan-laptop:~/Desktop/projects/openRefine-ryan11037-vincent1nguyen$ ./refine build
Using refine.ini for configuration
Using NPM version 9.2.0
npm WARN EBADENGINE Unsupported engine {
npm WARN EBADENGINE   package: undefined,
npm WARN EBADENGINE   required: { node: '>=24.0.0', npm: '>=11.16.0', yarn: '>=4.17.1' },
npm WARN EBADENGINE   current: { node: 'v22.22.1', npm: '9.2.0' }
npm WARN EBADENGINE }
npm WARN EBADENGINE Unsupported engine {
npm WARN EBADENGINE   package: 'select2@4.1.0',
npm WARN EBADENGINE   required: { node: '>=24' },
npm WARN EBADENGINE   current: { node: 'v22.22.1', npm: '9.2.0' }
npm WARN EBADENGINE }

> postinstall
> node copy-dependencies.js

node_modules/tablesorter/dist/js/jquery.tablesorter.js was copied to modules/core/3rdparty/tablesorter/jquery.tablesorter.js
node_modules/tablesorter/dist/css/theme.blue.css was copied to modules/core/3rdparty/tablesorter/theme.blue.css
node_modules/underscore/underscore.js was copied to modules/core/3rdparty/underscore.js
node_modules/js-cookie/dist/js.cookie.js was copied to modules/core/3rdparty/js.cookie.js
node_modules/jquery-migrate/dist/jquery-migrate.js was copied to modules/core/3rdparty/jquery-migrate.js
node_modules/jquery/dist/jquery.js was copied to modules/core/3rdparty/jquery.js
node_modules/select2/dist/css/select2.css was copied to modules/core/3rdparty/select2/select2.css
node_modules/select2/dist/js/select2.js was copied to modules/core/3rdparty/select2/select2.js
node_modules/@wikimedia/jquery.i18n/libs/CLDRPluralRuleParser/src/CLDRPluralRuleParser.js was copied to modules/core/3rdparty/jquery.i18n/CLDRPluralRuleParser.js
node_modules/@wikimedia/jquery.i18n/src/languages/bs.js was copied to modules/core/3rdparty/jquery.i18n/languages/bs.js
node_modules/@wikimedia/jquery.i18n/src/languages/dsb.js was copied to modules/core/3rdparty/jquery.i18n/languages/dsb.js
node_modules/@wikimedia/jquery.i18n/src/languages/fi.js was copied to modules/core/3rdparty/jquery.i18n/languages/fi.js
node_modules/@wikimedia/jquery.i18n/src/languages/ga.js was copied to modules/core/3rdparty/jquery.i18n/languages/ga.js
node_modules/@wikimedia/jquery.i18n/src/languages/he.js was copied to modules/core/3rdparty/jquery.i18n/languages/he.js
node_modules/@wikimedia/jquery.i18n/src/languages/hsb.js was copied to modules/core/3rdparty/jquery.i18n/languages/hsb.js
node_modules/@wikimedia/jquery.i18n/src/languages/hu.js was copied to modules/core/3rdparty/jquery.i18n/languages/hu.js
node_modules/@wikimedia/jquery.i18n/src/languages/hy.js was copied to modules/core/3rdparty/jquery.i18n/languages/hy.js
node_modules/@wikimedia/jquery.i18n/src/languages/la.js was copied to modules/core/3rdparty/jquery.i18n/languages/la.js
node_modules/@wikimedia/jquery.i18n/src/languages/ml.js was copied to modules/core/3rdparty/jquery.i18n/languages/ml.js
node_modules/@wikimedia/jquery.i18n/src/languages/os.js was copied to modules/core/3rdparty/jquery.i18n/languages/os.js
node_modules/@wikimedia/jquery.i18n/src/languages/ru.js was copied to modules/core/3rdparty/jquery.i18n/languages/ru.js
node_modules/@wikimedia/jquery.i18n/src/languages/sl.js was copied to modules/core/3rdparty/jquery.i18n/languages/sl.js
node_modules/@wikimedia/jquery.i18n/src/languages/uk.js was copied to modules/core/3rdparty/jquery.i18n/languages/uk.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.emitter.bidi.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.emitter.bidi.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.emitter.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.emitter.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.fallbacks.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.fallbacks.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.language.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.language.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.messagestore.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.messagestore.js
node_modules/@wikimedia/jquery.i18n/src/jquery.i18n.parser.js was copied to modules/core/3rdparty/jquery.i18n/jquery.i18n.parser.js
node_modules/jquery-ui/dist/jquery-ui.js was copied to modules/core/3rdparty/jquery-ui/jquery-ui.js
node_modules/jquery-ui/dist/jquery-ui.min.js was copied to modules/core/3rdparty/jquery-ui/jquery-ui.min.js
node_modules/jquery-ui/dist/themes/ui-lightness/jquery-ui.css was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/jquery-ui.css
node_modules/jquery-ui/dist/themes/ui-lightness/jquery-ui.min.css was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/jquery-ui.min.css
node_modules/jquery-ui/dist/themes/ui-lightness/theme.css was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/theme.css
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_diagonals-thick_18_b81900_40x40.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_diagonals-thick_18_b81900_40x40.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_diagonals-thick_20_666666_40x40.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_diagonals-thick_20_666666_40x40.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_glass_100_f6f6f6_1x400.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_glass_100_f6f6f6_1x400.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_glass_100_fdf5ce_1x400.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_glass_100_fdf5ce_1x400.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_glass_65_ffffff_1x400.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_glass_65_ffffff_1x400.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_gloss-wave_35_f6a828_500x100.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_gloss-wave_35_f6a828_500x100.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_highlight-soft_100_eeeeee_1x100.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_highlight-soft_100_eeeeee_1x100.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-bg_highlight-soft_75_ffe45c_1x100.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-bg_highlight-soft_75_ffe45c_1x100.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_222222_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_222222_256x240.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_228ef1_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_228ef1_256x240.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_ef8c08_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_ef8c08_256x240.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_ffd27a_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_ffd27a_256x240.png
node_modules/jquery-ui/dist/themes/ui-lightness/images/ui-icons_ffffff_256x240.png was copied to modules/core/3rdparty/jquery-ui/css/ui-lightness/images/ui-icons_ffffff_256x240.png

up to date, audited 9 packages in 319ms

found 0 vulnerabilities
[INFO] Scanning for projects...
[INFO] Inspecting build with total of 12 modules...
[INFO] Installing Nexus Staging features:
[INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Build Order:
[INFO] 
[INFO] OpenRefine                                                         [pom]
[INFO] OpenRefine - core                                                  [jar]
[INFO] OpenRefine - GREL                                                  [jar]
[INFO] OpenRefine - main                                                  [jar]
[INFO] OpenRefine - server                                                [jar]
[INFO] OpenRefine - extensions                                            [pom]
[INFO] OpenRefine - Jython extension                                      [jar]
[INFO] OpenRefine - Wikibase extension                                    [jar]
[INFO] OpenRefine - Database extension                                    [jar]
[INFO] OpenRefine - PC-axis extension                                     [jar]
[INFO] OpenRefine - packaging                                             [pom]
[INFO] OpenRefine Java JMH benchmarks                                     [jar]
[INFO] 
[INFO] ---------------------< org.openrefine:openrefine >----------------------
[INFO] Building OpenRefine 3.10-SNAPSHOT                                 [1/12]
[INFO]   from pom.xml
[INFO] --------------------------------[ pom ]---------------------------------
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ openrefine ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ openrefine ---
[INFO] Processed 0 files in 00:00.001 (Already Sorted: 0, Needed Sorting: 0)
[INFO] 
[INFO] ------------------------< org.openrefine:core >-------------------------
[INFO] Building OpenRefine - core 3.10-SNAPSHOT                          [2/12]
[INFO]   from modules/core/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ core ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ core ---
[INFO] Processed 272 files in 00:00.033 (Already Sorted: 272, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ core ---
[INFO] Copying 47 resources from src/main/resources to target/classes
[INFO] 
[INFO] ------------------------< org.openrefine:grel >-------------------------
[INFO] Building OpenRefine - GREL 3.10-SNAPSHOT                          [3/12]
[INFO]   from modules/grel/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ grel ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ grel ---
[INFO] Processed 209 files in 00:00.013 (Already Sorted: 209, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ grel ---
[INFO] Copying 186 resources from src/main/resources to target/classes
[INFO] 
[INFO] ------------------------< org.openrefine:main >-------------------------
[INFO] Building OpenRefine - main 3.10-SNAPSHOT                          [4/12]
[INFO]   from main/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- git-commit-id:4.9.10:revision (get-the-git-infos) @ main ---
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ main ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/src added.
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/target/generated-sources added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ main ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ main ---
[INFO] Processed 290 files in 00:00.007 (Already Sorted: 290, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ main ---
[INFO] Copying 164 resources from src to target/classes
[INFO] Copying 94 resources from resources to target/classes
[INFO] 
[INFO] -----------------------< org.openrefine:server >------------------------
[INFO] Building OpenRefine - server 3.10-SNAPSHOT                        [5/12]
[INFO]   from server/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ server ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/server/src added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ server ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ server ---
[INFO] Processed 6 files in 00:00.000 (Already Sorted: 6, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ server ---
[INFO] Copying 6 resources from src to classes
[INFO] 
[INFO] ---------------------< org.openrefine:extensions >----------------------
[INFO] Building OpenRefine - extensions 3.10-SNAPSHOT                    [6/12]
[INFO]   from extensions/pom.xml
[INFO] --------------------------------[ pom ]---------------------------------
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ extensions ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/src added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ extensions ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ extensions ---
[INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
[INFO] 
[INFO] -----------------------< org.openrefine:jython >------------------------
[INFO] Building OpenRefine - Jython extension 3.10-SNAPSHOT              [7/12]
[INFO]   from extensions/jython/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ jython ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/jython/src added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ jython ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ jython ---
[INFO] Processed 5 files in 00:00.000 (Already Sorted: 5, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ jython ---
[INFO] Copying 3 resources from src to target/classes
[INFO] 
[INFO] ----------------------< org.openrefine:wikibase >-----------------------
[INFO] Building OpenRefine - Wikibase extension 3.10-SNAPSHOT            [8/12]
[INFO]   from extensions/wikibase/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ wikibase ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/wikibase/src added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ wikibase ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ wikibase ---
[INFO] Processed 246 files in 00:00.004 (Already Sorted: 246, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ wikibase ---
[INFO] Copying 141 resources from src to target/classes
[INFO] 
[INFO] ----------------------< org.openrefine:database >-----------------------
[INFO] Building OpenRefine - Database extension 3.10-SNAPSHOT            [9/12]
[INFO]   from extensions/database/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ database ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/database/src added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ database ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ database ---
[INFO] Processed 57 files in 00:00.001 (Already Sorted: 57, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ database ---
[INFO] Copying 31 resources from src to target/classes
[INFO] 
[INFO] -----------------------< org.openrefine:pc-axis >-----------------------
[INFO] Building OpenRefine - PC-axis extension 3.10-SNAPSHOT            [10/12]
[INFO]   from extensions/pc-axis/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- build-helper:3.6.2:add-source (default) @ pc-axis ---
[INFO] Source directory: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/pc-axis/src added.
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ pc-axis ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ pc-axis ---
[INFO] Processed 2 files in 00:00.000 (Already Sorted: 2, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ pc-axis ---
[INFO] Copying 2 resources from src to target/classes
[INFO] 
[INFO] ----------------------< org.openrefine:packaging >----------------------
[INFO] Building OpenRefine - packaging 3.10-SNAPSHOT                    [11/12]
[INFO]   from packaging/pom.xml
[INFO] --------------------------------[ pom ]---------------------------------
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ packaging ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ packaging ---
[INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
[INFO] 
[INFO] ----------------------< org.openrefine:benchmark >----------------------
[INFO] Building OpenRefine Java JMH benchmarks 3.10-SNAPSHOT            [12/12]
[INFO]   from benchmark/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ benchmark ---
[INFO] Processed 3 files in 00:00.000 (Already Sorted: 3, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ benchmark ---
[INFO] skip non existing resourceDirectory /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/src/main/resources
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
[INFO] 
[INFO] OpenRefine ......................................... SUCCESS [  0.260 s]
[INFO] OpenRefine - core .................................. SUCCESS [  0.157 s]
[INFO] OpenRefine - GREL .................................. SUCCESS [  0.041 s]
[INFO] OpenRefine - main .................................. SUCCESS [  0.468 s]
[INFO] OpenRefine - server ................................ SUCCESS [  0.010 s]
[INFO] OpenRefine - extensions ............................ SUCCESS [  0.004 s]
[INFO] OpenRefine - Jython extension ...................... SUCCESS [  0.007 s]
[INFO] OpenRefine - Wikibase extension .................... SUCCESS [  0.019 s]
[INFO] OpenRefine - Database extension .................... SUCCESS [  0.010 s]
[INFO] OpenRefine - PC-axis extension ..................... SUCCESS [  0.005 s]
[INFO] OpenRefine - packaging ............................. SUCCESS [  0.002 s]
[INFO] OpenRefine Java JMH benchmarks ..................... SUCCESS [  0.004 s]
[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  1.610 s
[INFO] Finished at: 2026-11-10T23:36:26-08:00
[INFO] ------------------------------------------------------------------------
[INFO] Scanning for projects...
[INFO] Inspecting build with total of 12 modules...
[INFO] Installing Nexus Staging features:
[INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Build Order:
[INFO] 
[INFO] OpenRefine                                                         [pom]
[INFO] OpenRefine - core                                                  [jar]
[INFO] OpenRefine - GREL                                                  [jar]
[INFO] OpenRefine - main                                                  [jar]
[INFO] OpenRefine - server                                                [jar]
[INFO] OpenRefine - extensions                                            [pom]
[INFO] OpenRefine - Jython extension                                      [jar]
[INFO] OpenRefine - Wikibase extension                                    [jar]
[INFO] OpenRefine - Database extension                                    [jar]
[INFO] OpenRefine - PC-axis extension                                     [jar]
[INFO] OpenRefine - packaging                                             [pom]
[INFO] OpenRefine Java JMH benchmarks                                     [jar]
[INFO] 
[INFO] ---------------------< org.openrefine:openrefine >----------------------
[INFO] Building OpenRefine 3.10-SNAPSHOT                                 [1/12]
[INFO]   from pom.xml
[INFO] --------------------------------[ pom ]---------------------------------
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ openrefine ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ openrefine ---
[INFO] Processed 0 files in 00:00.001 (Already Sorted: 0, Needed Sorting: 0)
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ openrefine ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ openrefine ---
[INFO] Processed 0 files in 00:00.000 (Already Sorted: 0, Needed Sorting: 0)
[INFO] 
[INFO] --- jacoco:0.8.15:prepare-agent (prepare-agent) @ openrefine ---
[INFO] surefireArgs set to -javaagent:/home/ryan/.m2/repository/org/jacoco/org.jacoco.agent/0.8.15/org.jacoco.agent-0.8.15-runtime.jar=destfile=/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/target/report/OpenRefine.exec,excludes=org/openrefine/messages/**/*
[INFO] 
[INFO] ------------------------< org.openrefine:core >-------------------------
[INFO] Building OpenRefine - core 3.10-SNAPSHOT                          [2/12]
[INFO]   from modules/core/pom.xml
[INFO] --------------------------------[ jar ]---------------------------------
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ core ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ core ---
[INFO] Processed 272 files in 00:00.022 (Already Sorted: 272, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ core ---
[INFO] Copying 47 resources from src/main/resources to target/classes
[INFO] 
[INFO] --- compiler:3.16.0:compile (default-compile) @ core ---
[INFO] Nothing to compile - all classes are up to date.
[INFO] 
[INFO] --- jar:3.5.1:jar (default-jar) @ core ---
[INFO] 
[INFO] --- localizer:1.31:generate (default) @ core ---
[INFO] 
[INFO] --- impsort:1.13.0:sort (sort-imports) @ core ---
[INFO] Processed 272 files in 00:00.013 (Already Sorted: 272, Needed Sorting: 0)
[INFO] 
[INFO] --- resources:3.5.0:resources (default-resources) @ core ---
[INFO] Copying 47 resources from src/main/resources to target/classes
[INFO] 
[INFO] --- compiler:3.16.0:compile (default-compile) @ core ---
[INFO] Nothing to compile - all classes are up to date.
[WARNING] Overwriting artifact's file from /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/openrefine-core.jar to /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/classes
[INFO] 
[INFO] --- jar:3.5.1:jar (default-jar) @ core ---
[INFO] 
[INFO] --- resources:3.5.0:testResources (default-testResources) @ core ---
[INFO] Copying 6 resources from src/test/resources to target/test-classes
[INFO] 
[INFO] --- jacoco:0.8.15:prepare-agent (prepare-agent) @ core ---
[INFO] surefireArgs set to "-javaagent:/home/ryan/.m2/repository/org/jacoco/org.jacoco.agent/0.8.15/org.jacoco.agent-0.8.15-runtime.jar=destfile=/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target/report/OpenRefine - core.exec,excludes=org/openrefine/messages/**/*"
[INFO] 
[INFO] --- compiler:3.16.0:testCompile (default-testCompile) @ core ---
[INFO] Recompiling the module because of changed source code.
[INFO] Compiling 62 source files with javac [debug release 21] to target/test-classes
[INFO] Annotation processing is enabled because one or more processors were found
  on the class path. A future release of javac may disable annotation processing
  unless at least one processor is specified by name (-processor), or a search
  path is specified (--processor-path, --processor-module-path), or annotation
  processing is enabled explicitly (-proc:only, -proc:full).
  Use -Xlint:-options to suppress this message.
  Use -proc:none to disable annotation processing.
[INFO] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/browsing/EngineConfigTests.java: Some input files use or override a deprecated API.
[INFO] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/browsing/EngineConfigTests.java: Recompile with -Xlint:deprecation for details.
[INFO] Some messages have been simplified; recompile with -Xdiags:verbose to get full output
[INFO] -------------------------------------------------------------
[ERROR] COMPILATION ERROR : 
[INFO] -------------------------------------------------------------
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[90,15] cannot access Project
  class file for Project not found
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[105,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[120,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[136,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[147,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[160,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[179,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
    method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
      (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[202,17] incompatible types: com.google.refine.model.Project cannot be converted to Project
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[218,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
[INFO] 9 errors 
[INFO] -------------------------------------------------------------
[INFO] ------------------------------------------------------------------------
[INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
[INFO] 
[INFO] OpenRefine ......................................... SUCCESS [  0.311 s]
[INFO] OpenRefine - core .................................. FAILURE [  1.545 s]
[INFO] OpenRefine - GREL .................................. SKIPPED
[INFO] OpenRefine - main .................................. SKIPPED
[INFO] OpenRefine - server ................................ SKIPPED
[INFO] OpenRefine - extensions ............................ SKIPPED
[INFO] OpenRefine - Jython extension ...................... SKIPPED
[INFO] OpenRefine - Wikibase extension .................... SKIPPED
[INFO] OpenRefine - Database extension .................... SKIPPED
[INFO] OpenRefine - PC-axis extension ..................... SKIPPED
[INFO] OpenRefine - packaging ............................. SKIPPED
[INFO] OpenRefine Java JMH benchmarks ..................... SKIPPED
[INFO] ------------------------------------------------------------------------
[INFO] BUILD FAILURE
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  2.284 s
[INFO] Finished at: 2026-11-10T23:36:29-08:00
[INFO] ------------------------------------------------------------------------
[ERROR] Failed to execute goal org.apache.maven.plugins:maven-compiler-plugin:3.16.0:testCompile (default-testCompile) on project core: Compilation failure: Compilation failure: 
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[90,15] cannot access Project
[ERROR]   class file for Project not found
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[105,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
[ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[120,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
[ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.ImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[136,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[147,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[160,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.InputStream,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[179,15] no suitable method found for parseOneFile(com.google.refine.model.Project,com.google.refine.ProjectMetadata,com.google.refine.importing.ImportingJob,java.lang.String,java.io.Reader,com.google.refine.importers.tree.ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,com.fasterxml.jackson.databind.node.ObjectNode,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>,com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.Reader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,java.io.InputStream,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR]     method com.google.refine.importers.tree.TreeImportingParserBase.parseOneFile(Project,ProjectMetadata,ImportingJob,java.lang.String,com.google.refine.importers.tree.TreeReader,ImportColumnGroup,int,com.fasterxml.jackson.databind.node.ObjectNode,java.util.List<java.lang.Exception>) is not applicable
[ERROR]       (argument mismatch; com.google.refine.model.Project cannot be converted to Project)
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[202,17] incompatible types: com.google.refine.model.Project cannot be converted to Project
[ERROR] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/src/test/java/com/google/refine/importers/ImporterTest.java:[218,52] incompatible types: com.google.refine.model.Project cannot be converted to Project
[ERROR] -> [Help 1]
[ERROR] 
[ERROR] To see the full stack trace of the errors, re-run Maven with the -e switch.
[ERROR] Re-run Maven using the -X switch to enable full debug logging.
[ERROR] 
[ERROR] For more information about the errors and possible solutions, please read the following articles:
[ERROR] [Help 1] http://cwiki.apache.org/confluence/display/MAVEN/MojoFailureException
[ERROR] 
[ERROR] After correcting the problems, you can resume the build with the command
[ERROR]   mvn <args> -rf :core
Error: Error while running maven task 'compile test-compile'

## Assistant

The startup trace confirms the new command class was never compiled, so Rhino sees its package name instead of a Java class. I’ll trace the importer compile errors blocking the build and fix that path first.

## Activity

    $ sed -n '1,115p' modules/core/src/main/java/com/google/refine/importers/ImportingParserBase.java
    /*
    
    Copyright 2011, Google Inc.
    Copyright 2012,2020 OpenRefine contributors
    All rights reserved.
    
    Redistribution and use in source and binary forms, with or without
    modification, are permitted provided that the following conditions are
    met:
    
        * Redistributions of source code must retain the above copyright
    notice, this list of conditions and the following disclaimer.
        * Redistributions in binary form must reproduce the above
    copyright notice, this list of conditions and the following disclaimer
    in the documentation and/or other materials provided with the
    distribution.
        * Neither the name of Google Inc. nor the names of its
    contributors may be used to endorse or promote products derived from
    this software without specific prior written permission.
    
    THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
    "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT
    LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR
    A PARTICULAR PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT
    OWNER OR CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL,
    SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT
    LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE,
    DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY
    THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
    (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
    OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
    
    */
    
    package com.google.refine.importers;
    
    import java.io.File;
    import java.io.IOException;
    import java.io.InputStream;
    import java.io.Reader;
    import java.util.ArrayList;
    import java.util.HashSet;
    import java.util.List;
    import java.util.Set;
    import java.util.stream.Collectors;
    import java.util.stream.IntStream;
    
    import com.fasterxml.jackson.databind.node.ObjectNode;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;
    
    import com.google.refine.ProjectMetadata;
    import com.google.refine.importers.ImporterUtilities.MultiFileReadingProgress;
    import com.google.refine.importing.EncodingGuesser;
    import com.google.refine.importing.ImportingJob;
    import com.google.refine.importing.ImportingParser;
    import com.google.refine.importing.ImportingUtilities;
    import com.google.refine.model.Cell;
    import com.google.refine.model.Column;
    import com.google.refine.model.ModelException;
    import com.google.refine.model.Project;
    import com.google.refine.model.Row;
    import com.google.refine.util.JSONUtilities;
    import com.google.refine.util.NotImplementedException;
    import com.google.refine.util.ParsingUtilities;
    
    abstract public class ImportingParserBase implements ImportingParser {
    
        final static Logger logger = LoggerFactory.getLogger("ImportingParserBase");
    
        final protected boolean useInputStream;
    
        /**
         * @param useInputStream
         *            true if parser takes an InputStream, false if it takes a Reader.
         */
        protected ImportingParserBase(boolean useInputStream) {
            this.useInputStream = useInputStream;
        }
    
        @Override
        public ObjectNode createParserUIInitializationData(ImportingJob job,
                List<ObjectNode> fileRecords, String format) {
            ObjectNode options = ParsingUtilities.mapper.createObjectNode();
            JSONUtilities.safePut(options, "includeFileSources", fileRecords.size() > 1);
            JSONUtilities.safePut(options, "includeArchiveFileName", ImportingUtilities.hasArchiveFileField(fileRecords));
            EncodingGuesser.guessInitialEncoding(fileRecords, options);
            return options;
        }
    
        @Override
        public void parse(Project project, ProjectMetadata metadata,
                final ImportingJob job, List<ObjectNode> fileRecords, String format,
                int limit, ObjectNode options, List<Exception> exceptions) {
            MultiFileReadingProgress progress = ImporterUtilities.createMultiFileReadingProgress(job, fileRecords);
            for (ObjectNode fileRecord : fileRecords) {
                if (job.canceled) {
                    break;
                }
    
                try {
                    parseOneFile(project, metadata, job, fileRecord, limit, options, exceptions, progress);
                } catch (IOException e) {
                    exceptions.add(e);
                }
    
                if (limit > 0 && project.rows.size() >= limit) {
                    break;
                }
            }
    
            // if user set 'storeBlankColumns' to false, delete all empty columns.
            boolean storeBlankColumns = JSONUtilities.getBoolean(options, "storeBlankColumns", true);
            if (!storeBlankColumns) {
                deleteBlankColumns(project, exceptions);
    ✓ • 0ms

## Activity

    $ rg --files modules/core/src/main/java/com/google/refine/importers | head -35
    modules/core/src/main/java/com/google/refine/importers/ImportException.java
    modules/core/src/main/java/com/google/refine/importers/BinaryFormatGuesser.java
    modules/core/src/main/java/com/google/refine/importers/ImportingParserBase.java
    modules/core/src/main/java/com/google/refine/importers/ImporterUtilities.java
    modules/core/src/main/java/com/google/refine/importers/TabularImportingParserBase.java
    modules/core/src/main/java/com/google/refine/importers/TextFormatGuesser.java
    modules/core/src/main/java/com/google/refine/importers/tree/TreeReader.java
    modules/core/src/main/java/com/google/refine/importers/tree/RecordElementCandidate.java
    modules/core/src/main/java/com/google/refine/importers/tree/TreeImportUtilities.java
    modules/core/src/main/java/com/google/refine/importers/tree/ImportColumnGroup.java
    modules/core/src/main/java/com/google/refine/importers/tree/XmlImportUtilities.java
    modules/core/src/main/java/com/google/refine/importers/tree/TreeReaderException.java
    modules/core/src/main/java/com/google/refine/importers/tree/ImportColumn.java
    modules/core/src/main/java/com/google/refine/importers/tree/ImportVertical.java
    modules/core/src/main/java/com/google/refine/importers/tree/TreeImportingParserBase.java
    modules/core/src/main/java/com/google/refine/importers/tree/ImportParameters.java
    modules/core/src/main/java/com/google/refine/importers/tree/ImportRecord.java
    ✓ • 0ms

## Activity

    $ rg --files modules/core/target/classes | rg '/(Project|ImportingJob|TreeReaderException)\.class$|Importer' | head -30
    ✓ • 0ms

## Activity

    $ git status --short
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/langs/translation-en.json
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    ✓ • 0ms

## Activity

    $ find modules/core/target/classes -maxdepth 1 -type f | head
    ✓ • 0ms

## Activity

    $ rg -n 'maven-compiler-plugin|outputDirectory|testOutputDirectory|build-helper|openrefine-core.jar' modules/core/pom.xml pom.xml | head -80
    pom.xml:120:    <build-helper-maven-plugin.version>3.6.2</build-helper-maven-plugin.version>
    pom.xml:121:    <maven-compiler-plugin.version>3.16.0</maven-compiler-plugin.version>
    pom.xml:146:        <artifactId>maven-compiler-plugin</artifactId>
    pom.xml:147:        <version>${maven-compiler-plugin.version}</version>
    pom.xml:213:              <outputDirectory>${project.reporting.outputDirectory}/jacoco</outputDirectory>
    ✓ • 0ms

## Activity

    $ ls -l modules/core/target/classes/com/google/refine/importers/ImportingParserBase.class modules/core/target/classes/com/google/refine/model/Project.class modules/core/target/classes/com/google/refine/importing/ImportingJob.class
    -rw-rw-r-- 1 ryan ryan  7731 Nov 10 21:28 modules/core/target/classes/com/google/refine/importers/ImportingParserBase.class
    -rw-rw-r-- 1 ryan ryan  6598 Nov 10 21:28 modules/core/target/classes/com/google/refine/importing/ImportingJob.class
    -rw-rw-r-- 1 ryan ryan 10702 Nov 10 21:28 modules/core/target/classes/com/google/refine/model/Project.class
    ✓ • 0ms

## Activity

    $ javap -classpath modules/core/target/classes com.google.refine.importers.ImportingParserBase | head -35
    Compiled from "ImportingParserBase.java"
    public abstract class com.google.refine.importers.ImportingParserBase {
      static final org.slf4j.Logger logger;
      protected final boolean useInputStream;
      protected com.google.refine.importers.ImportingParserBase(boolean);
      public com.fasterxml.jackson.databind.node.ObjectNode createParserUIInitializationData(ImportingJob, java.util.List<com.fasterxml.jackson.databind.node.ObjectNode>, java.lang.String);
      public void parse(Project, ProjectMetadata, ImportingJob, java.util.List<com.fasterxml.jackson.databind.node.ObjectNode>, java.lang.String, int, com.fasterxml.jackson.databind.node.ObjectNode, java.util.List<java.lang.Exception>);
      public void parseOneFile(Project, ProjectMetadata, ImportingJob, com.fasterxml.jackson.databind.node.ObjectNode, int, com.fasterxml.jackson.databind.node.ObjectNode, java.util.List<java.lang.Exception>, com.google.refine.importers.ImporterUtilities$MultiFileReadingProgress) throws java.io.IOException;
      public void parseOneFile(Project, ProjectMetadata, ImportingJob, java.lang.String, java.io.Reader, int, com.fasterxml.jackson.databind.node.ObjectNode, java.util.List<java.lang.Exception>);
      public void parseOneFile(Project, ProjectMetadata, ImportingJob, java.lang.String, java.io.InputStream, int, com.fasterxml.jackson.databind.node.ObjectNode, java.util.List<java.lang.Exception>);
      protected static int addFilenameColumn(Project, boolean);
      protected static int addArchiveColumn(Project);
      static int addColumn(Project, java.lang.String, int);
      static void deleteBlankColumns(Project, java.util.List<java.lang.Exception>);
    }
    ✓ • 130ms

## Assistant

The importer source uses the correct packages, but its existing compiled `.class` file refers to `Project` and `ImportingJob` as if they were in the default package. That stale bytecode explains the misleading importer errors. I’ll clean generated build output and rebuild from source.

## Activity

    $ ./refine clean
    Using refine.ini for configuration
    [INFO] Scanning for projects...
    [INFO] Inspecting build with total of 12 modules...
    [INFO] Installing Nexus Staging features:
    [INFO]   ... total of 12 executions of maven-deploy-plugin replaced with nexus-staging-maven-plugin
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Build Order:
    [INFO]
    [INFO] OpenRefine                                                         [pom]
    [INFO] OpenRefine - core                                                  [jar]
    [INFO] OpenRefine - GREL                                                  [jar]
    [INFO] OpenRefine - main                                                  [jar]
    [INFO] OpenRefine - server                                                [jar]
    [INFO] OpenRefine - extensions                                            [pom]
    [INFO] OpenRefine - Jython extension                                      [jar]
    [INFO] OpenRefine - Wikibase extension                                    [jar]
    [INFO] OpenRefine - Database extension                                    [jar]
    [INFO] OpenRefine - PC-axis extension                                     [jar]
    [INFO] OpenRefine - packaging                                             [pom]
    [INFO] OpenRefine Java JMH benchmarks                                     [jar]
    [INFO]
    [INFO] ---------------------< org.openrefine:openrefine >----------------------
    [INFO] Building OpenRefine 3.10-SNAPSHOT                                 [1/12]
    [INFO]   from pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- clean:3.2.0:clean (default-clean) @ openrefine ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/target
    [INFO]
    [INFO] ------------------------< org.openrefine:core >-------------------------
    [INFO] Building OpenRefine - core 3.10-SNAPSHOT                          [2/12]
    [INFO]   from modules/core/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.2.0:clean (default-clean) @ core ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/core/target
    [INFO]
    [INFO] ------------------------< org.openrefine:grel >-------------------------
    [INFO] Building OpenRefine - GREL 3.10-SNAPSHOT                          [3/12]
    [INFO]   from modules/grel/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.2.0:clean (default-clean) @ grel ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/modules/grel/target
    [INFO]
    [INFO] ------------------------< org.openrefine:main >-------------------------
    [INFO] Building OpenRefine - main 3.10-SNAPSHOT                          [4/12]
    [INFO]   from main/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ main ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/target
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/main/webapp/WEB-INF/lib
    [INFO]
    [INFO] -----------------------< org.openrefine:server >------------------------
    [INFO] Building OpenRefine - server 3.10-SNAPSHOT                        [5/12]
    [INFO]   from server/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.2.0:clean (default-clean) @ server ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/server/target
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/server/classes
    [INFO]
    [INFO] ---------------------< org.openrefine:extensions >----------------------
    [INFO] Building OpenRefine - extensions 3.10-SNAPSHOT                    [6/12]
    [INFO]   from extensions/pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ extensions ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/target
    [INFO]
    [INFO] -----------------------< org.openrefine:jython >------------------------
    [INFO] Building OpenRefine - Jython extension 3.10-SNAPSHOT              [7/12]
    [INFO]   from extensions/jython/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ jython ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/jython/target
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/jython/module/MOD-INF/lib
    [INFO]
    [INFO] ----------------------< org.openrefine:wikibase >-----------------------
    [INFO] Building OpenRefine - Wikibase extension 3.10-SNAPSHOT            [8/12]
    [INFO]   from extensions/wikibase/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ wikibase ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/wikibase/target
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/wikibase/module/MOD-INF/lib
    [INFO]
    [INFO] ----------------------< org.openrefine:database >-----------------------
    [INFO] Building OpenRefine - Database extension 3.10-SNAPSHOT            [9/12]
    [INFO]   from extensions/database/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ database ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/database/target
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/database/module/MOD-INF/lib
    [INFO]
    [INFO] -----------------------< org.openrefine:pc-axis >-----------------------
    [INFO] Building OpenRefine - PC-axis extension 3.10-SNAPSHOT            [10/12]
    [INFO]   from extensions/pc-axis/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ pc-axis ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/pc-axis/target
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/extensions/pc-axis/module/MOD-INF/lib
    [INFO]
    [INFO] ----------------------< org.openrefine:packaging >----------------------
    [INFO] Building OpenRefine - packaging 3.10-SNAPSHOT                    [11/12]
    [INFO]   from packaging/pom.xml
    [INFO] --------------------------------[ pom ]---------------------------------
    [INFO]
    [INFO] --- clean:3.2.0:clean (default-clean) @ packaging ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/packaging/target
    [INFO]
    [INFO] ----------------------< org.openrefine:benchmark >----------------------
    [INFO] Building OpenRefine Java JMH benchmarks 3.10-SNAPSHOT            [12/12]
    [INFO]   from benchmark/pom.xml
    [INFO] --------------------------------[ jar ]---------------------------------
    [INFO]
    [INFO] --- clean:3.5.0:clean (default-clean) @ benchmark ---
    [INFO] Deleting /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/target
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
    [INFO]
    [INFO] OpenRefine ......................................... SUCCESS [  0.147 s]
    [INFO] OpenRefine - core .................................. SUCCESS [  0.022 s]
    [INFO] OpenRefine - GREL .................................. SUCCESS [  0.015 s]
    [INFO] OpenRefine - main .................................. SUCCESS [  0.085 s]
    [INFO] OpenRefine - server ................................ SUCCESS [  0.008 s]
    [INFO] OpenRefine - extensions ............................ SUCCESS [  0.003 s]
    [INFO] OpenRefine - Jython extension ...................... SUCCESS [  0.009 s]
    [INFO] OpenRefine - Wikibase extension .................... SUCCESS [  0.021 s]
    [INFO] OpenRefine - Database extension .................... SUCCESS [  0.009 s]
    [INFO] OpenRefine - PC-axis extension ..................... SUCCESS [  0.004 s]
    [INFO] OpenRefine - packaging ............................. SUCCESS [  0.003 s]
    [INFO] OpenRefine Java JMH benchmarks ..................... SUCCESS [  0.006 s]
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD SUCCESS
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  1.123 s
    [INFO] Finished at: 2026-11-11T11:27:17-08:00
    [INFO] ------------------------------------------------------------------------
    ✓ • 1.98s

## Activity

    $ ./refine build > /tmp/translate-rebuild.log 2>&1
    ✓ • 21.64s

## Activity

    $ tail -35 /tmp/translate-rebuild.log
    [INFO] Benchmark entries for org.openrefine.benchmark.ApacheLevenshteinBenchmark already exist, overwriting
    [INFO] Benchmark entries for org.openrefine.benchmark.KNNLevenshteinClusteringBenchmark already exist, overwriting
    [INFO] Benchmark entries for org.openrefine.benchmark.ToNumberBenchmark already exist, overwriting
    [INFO] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/src/main/java/org/openrefine/benchmark/ApacheLevenshteinBenchmark.java: /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/src/main/java/org/openrefine/benchmark/ApacheLevenshteinBenchmark.java uses or overrides a deprecated API.
    [INFO] /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/src/main/java/org/openrefine/benchmark/ApacheLevenshteinBenchmark.java: Recompile with -Xlint:deprecation for details.
    [INFO]
    [INFO] --- resources:3.5.0:testResources (default-testResources) @ benchmark ---
    [INFO] skip non existing resourceDirectory /home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/src/test/resources
    [INFO]
    [INFO] --- jacoco:0.8.15:prepare-agent (prepare-agent) @ benchmark ---
    [INFO] surefireArgs set to "-javaagent:/home/ryan/.m2/repository/org/jacoco/org.jacoco.agent/0.8.15/org.jacoco.agent-0.8.15-runtime.jar=destfile=/home/ryan/Desktop/projects/openRefine-ryan11037-vincent1nguyen/benchmark/target/report/OpenRefine Java JMH benchmarks.exec,excludes=org/openrefine/messages/**/*"
    [INFO]
    [INFO] --- compiler:3.16.0:testCompile (default-testCompile) @ benchmark ---
    [INFO] No sources to compile
    [INFO] ------------------------------------------------------------------------
    [INFO] Reactor Summary for OpenRefine 3.10-SNAPSHOT:
    [INFO]
    [INFO] OpenRefine ......................................... SUCCESS [  0.540 s]
    [INFO] OpenRefine - core .................................. SUCCESS [  4.191 s]
    [INFO] OpenRefine - GREL .................................. SUCCESS [  1.300 s]
    [INFO] OpenRefine - main .................................. SUCCESS [  3.258 s]
    [INFO] OpenRefine - server ................................ SUCCESS [  0.489 s]
    [INFO] OpenRefine - extensions ............................ SUCCESS [  0.005 s]
    [INFO] OpenRefine - Jython extension ...................... SUCCESS [  0.378 s]
    [INFO] OpenRefine - Wikibase extension .................... SUCCESS [  1.344 s]
    [INFO] OpenRefine - Database extension .................... SUCCESS [  0.443 s]
    [INFO] OpenRefine - PC-axis extension ..................... SUCCESS [  0.176 s]
    [INFO] OpenRefine - packaging ............................. SUCCESS [  0.371 s]
    [INFO] OpenRefine Java JMH benchmarks ..................... SUCCESS [  0.442 s]
    [INFO] ------------------------------------------------------------------------
    [INFO] BUILD SUCCESS
    [INFO] ------------------------------------------------------------------------
    [INFO] Total time:  13.798 s
    [INFO] Finished at: 2026-11-11T11:27:43-08:00
    [INFO] ------------------------------------------------------------------------
    ✓ • 0ms

## Assistant

The clean rebuild succeeded. The translation command class is now compiled; I’m checking the build output and workspace state before handing it back.

## Activity

    $ rg -n 'BUILD SUCCESS|BUILD FAILURE' /tmp/translate-rebuild.log | tail -2
    272:[INFO] BUILD SUCCESS
    1229:[INFO] BUILD SUCCESS
    ✓ • 0ms

## Activity

    $ git status --short
     M main/webapp/modules/core/MOD-INF/controller.js
     M main/webapp/modules/core/langs/translation-en.json
     M main/webapp/modules/core/scripts/views/data-table/menu-edit-column.js
     M refine.ini
    ?? main/src/com/google/refine/commands/column/AddColumnByTranslationCommand.java
    ?? main/src/com/google/refine/commands/column/PreviewTranslationCommand.java
    ?? main/src/com/google/refine/operations/column/ColumnAdditionByTranslationOperation.java
    ?? main/src/com/google/refine/operations/column/LibreTranslateClient.java
    ?? main/tests/server/src/com/google/refine/operations/column/LibreTranslateClientTests.java
    ?? main/webapp/modules/core/scripts/views/data-table/add-column-by-translation-dialog.html
    ✓ • 0ms

## Activity

    $ javap -classpath main/target/classes com.google.refine.commands.column.AddColumnByTranslationCommand
    Compiled from "AddColumnByTranslationCommand.java"
    public class com.google.refine.commands.column.AddColumnByTranslationCommand extends com.google.refine.commands.EngineDependentCommand {
      public com.google.refine.commands.column.AddColumnByTranslationCommand();
      protected com.google.refine.model.AbstractOperation createOperation(com.google.refine.model.Project, javax.servlet.http.HttpServletRequest, com.google.refine.browsing.EngineConfig);
    }
    ✓ • 18ms

## Assistant

The startup error came from stale compiled classes. I ran `./refine clean` followed by `./refine build`; **the build now succeeds**, and `AddColumnByTranslationCommand` is present in the compiled output.

Start OpenRefine again with `./refine`, then refresh the browser. No source change was needed to fix this build issue.
