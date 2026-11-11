# Assignment 3 — Process Journal

## 1. Feature exploration and requirements

We started by considering a GREL translation function, for example `value.translate("es")`. This seemed natural because OpenRefine already provides an expression editor, a preview, and operations that create columns from expressions. We planned to use a separately installed local LibreTranslate server, with source language set explicitly or automatically detected, and ISO 639-1 language codes.

We then compared three approaches: (1) a GREL function, (2) adapting **Add column by fetching URLs**, and (3) adding **Translate column…** to a column menu. URL fetching seemed relevant because it already performs network operations, but LibreTranslate's normal `/translate` API uses POST with JSON, and asking users to construct requests would make translation unnecessarily technical. GREL would minimize initial UI work but raises questions about repeated preview calls and long-running operations. We chose the dedicated menu as the **proposed design**, prioritizing a straightforward user workflow over the smallest initial code change.

**Proposed UX:** Users separately install and start LibreTranslate, select a source column, choose source/target languages and a destination column name, and see actual translated sample rows in a dialog. OK remains disabled while preview requests are pending. After OK, the dialog closes and a background operation translates rows included by active filters/facets. A new column should appear only after completion. Cancellation or an operation-level failure should not leave a partial column. Previewed cells may be translated again during full execution because we are not planning caching for the first version.

**AI collaboration:** We used ChatGPT to compare the alternatives and expose design tradeoffs rather than immediately implement the first idea. A meaningful exchange was: **Our prompt:** “so instead of grel functions, what if we just did the add column by fetching URLs? … select whats the best way to implement this feature for the user? where, and why”. **AI suggestion accepted provisionally:** a dedicated Translate Column operation, while investigating whether existing OpenRefine operation infrastructure can be reused. **Our follow-up:** “what's the workload and effort using a grel compared to adding another menu option?” This helped distinguish a minimal prototype from our desired full user experience.

**Still to verify:** Whether existing OpenRefine operations support the desired background execution, progress, cancellation, and atomic column creation. These are requirements, not completed capabilities.

## 2. Comprehension process: navigating OpenRefine

We have discussed the parts of OpenRefine most relevant to the feature: **Add column based on this column** (expression preview and new-column behavior), **Add column by fetching URLs** (network-oriented operation), and the **column dropdown menu** (entry point for a dedicated operation). We have not yet documented a verified code-navigation trace through the specific source files and functions.

**Repository / branch:** [Fill in]  
**Files and functions inspected:** [Fill in exact paths and functions after inspection]  
**Search terms / IDE navigation:** [Fill in actual searches, Go to Definition usage, or other methods]  
**Debugger breakpoints / findings:** [Fill in, or state none used]

## 3. Implementation process and pair programming

**Current implementation status:** [Fill in after confirming changes in the repository]. Our conversations establish a design and a local LibreTranslate setup workflow, but do not establish that the new OpenRefine menu, dialog, or background operation has been implemented.

| Step | Work performed / planned | Driver | Navigator | Outcome / role switch |
|---|---|---|---|---|
| 1 | Explore GREL, URL fetching, and dedicated menu designs | [Fill in] | [Fill in] | Dedicated menu selected as proposed UX |
| 2 | Investigate existing OpenRefine operation classes | [Fill in] | [Fill in] | [Pending / fill in] |
| 3 | Implement LibreTranslate HTTP client | [Fill in] | [Fill in] | [Pending / fill in] |
| 4 | Implement dialog and real translation preview | [Fill in] | [Fill in] | [Pending / fill in] |
| 5 | Implement background execution, cancellation, and column commit | [Fill in] | [Fill in] | [Pending / fill in] |

**When we switched driver/navigator roles and how that affected our work:** [Fill in from actual pair-programming sessions].

**AI collaboration:** ChatGPT helped us refine scope and identify likely components, but those suggestions are not a substitute for verifying the actual code. **Agent-generated code or changes accepted/rejected, with prompt snippets:** [Fill in when implementation begins]. **Skills used:** [Fill in].

## 4. Running and testing

Installing libretranslate:

```powershell
python -m pip install libretranslate
libretranslate --load-only en,es,fr
```

In a separate terminal while the server is running on our machine, we send a request "Hello World" expecting the translation to be Spanish. The command below:

```powershell
$body = @{ q = 'Hello world'; source = 'en'; target = 'es' } | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:5000/translate' -Method Post -ContentType 'application/json' -Body $body
```

**Expected result:** a response containing `translatedText`, approximately “Hola mundo”. **Actual output / evidence:** [Fill in; do not assume the test passed].

**Planned manual tests:** preview shows real results; OK is disabled while preview is pending; changing language ignores outdated preview responses; only filtered rows are processed; blank cells remain blank; unsupported language pairs report errors; server shutdown aborts without a partial column; cancellation discards uncommitted results; duplicate destination names are validated; long or mixed-language cells are handled consistently. For each test, record **Write → Run/Test → Debug/Obstacle**, with expected and actual results.

**AI collaboration:** We asked whether a second PowerShell window needed to activate the environment. ChatGPT explained that the HTTP client only needs the server URL. **What we independently verified:** [Fill in].

## 5. Obstacles encountered

**Architectural uncertainty.** We could not assume the existing Add Column operation supports cancellation or background progress just because its dialog has OK and Cancel buttons. We responded by treating these as codebase-investigation tasks rather than claiming they already work. **Findings after inspection:** [Fill in].

**AI collaboration:** We used AI explanations to narrow troubleshooting steps and distinguish a UI cancel button from canceling work already in progress. **Advice we rejected or revised:** [Fill in if applicable].

## 6. Resources consulted

| Resource | How it helped | Evidence / details to add |
|---|---|---|
| ChatGPT | Compared GREL, URL fetching, and a dedicated operation; discussed preview, API requests, cancellation, and Windows setup | Prompts excerpted in sections 1, 4, and 5 |
| Codex / other agentic tool | Assisted with OpenRefine startup configuration | [Exact tool/session, prompts, changes, and how outputs were evaluated] |
| OpenRefine code and documentation | Reference for existing column operations and UI patterns | [Actual files/URLs inspected] |
| LibreTranslate local installation/API | Reference for local server and `/translate` endpoint | [Documentation URL/version and actual test output] |
| Teammate / peers / office hours | [Fill in if consulted] | [What was learned] |

**Skills used with AI tools (if any):** [List exact skills, what they did, and whether their results were verified; otherwise write 'none']. Do not invent consulted sources.

## 7. Reflection

The design discussion showed that choosing the shortest implementation path is not always the same as choosing the clearest user experience. GREL initially looked attractive because it reused an existing interface, but thinking through previews, external requests, and cancellation led us to a dedicated menu operation. AI was useful for proposing alternatives and pointing out edge cases; the team still needs to verify those suggestions against the codebase and test the real behavior.

**How my partner and I divided work, switched roles, and kept shared context while pair programming:** [Fill in].  
**How we directed and evaluated the agent, including suggestions we disagreed with:** [Fill in].  
**What writing this journal taught us and what we will do differently next time:** [Fill in].

## 8. Edge-case follow-up (2026-11-11)

Manual testing confirmed that punctuation-only and emoji-only cells are preserved after adding a shared check for nonblank strings with no letters or digits. Both preview and full-column execution use this check because the full operation independently reads and translates the filtered rows rather than reusing preview results. The build and formatter passed; two temporary regression tests passed and were removed at our request pending the final testing phase.

We may consider handling these remaining cases later today, if time permits:

- **Emoji mixed with text:** Manual testing showed that LibreTranslate can drop emoji while translating surrounding text. Consider preserving emoji separately and restoring them without changing their order or placement. This is not implemented yet.
- **HTML-only cells:** Manual testing showed incorrect translation when HTML was sent as plain text. Investigate LibreTranslate's `format: "html"` option and decide how to distinguish HTML containing readable text from markup with no readable text. Mixed HTML/plain-text batches also need consideration because the format applies to the request. This is not implemented yet.

---

**Next journal update:** Add exact file paths, partner roles, implementation commits, actual commands/results, errors, and meaningful agent transcript snippets as the work proceeds. Remove instructional placeholders before submission and revise the prose into the team's own voice.
