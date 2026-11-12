# Assignment 3 — Process Journal

## 1. Feature exploration and requirements

We started by considering a GREL translation function, for example `value.translate("es")`. This seemed natural because OpenRefine already provides an expression editor, a preview, and operations that create columns from expressions. We planned to use a separately installed local LibreTranslate server, with source language set explicitly or automatically detected, and ISO 639-1 language codes.

We then compared three approaches: (1) a GREL function, (2) adapting **Add column by fetching URLs**, and (3) adding **Translate column…** to a column menu. URL fetching seemed relevant because it already performs network operations, but LibreTranslate's normal `/translate` API uses POST with JSON, and asking users to construct requests would make translation unnecessarily technical. GREL would minimize initial UI work but raises questions about repeated preview calls and long-running operations. We chose the dedicated menu as the **proposed design**, prioritizing a straightforward user workflow over the smallest initial code change.

To meet the feature’s requirements, we had made to make many decisions such as locally hosted vs. cloud translation models, handling error cases with the translation api, and whether or not LibreTranslate should be an optional or required dependency in OpenRefine’s installation.

**Proposed UX:** Users separately install and start LibreTranslate, select a source column, choose source/target languages and a destination column name, and see actual translated sample rows in a dialog. OK remains disabled while preview requests are pending. After OK, the dialog closes and a background operation translates rows included by active filters/facets. A new column should appear only after completion. Cancellation or an operation-level failure should not leave a partial column. Previewed cells may be translated again during full execution because we are not planning caching for the first version.

**AI collaboration:** We used ChatGPT to compare the alternatives and expose design tradeoffs rather than immediately implement the first idea. A meaningful exchange was: **Our prompt:** “so instead of grel functions, what if we just did the add column by fetching URLs? … select whats the best way to implement this feature for the user? where, and why”. **AI suggestion accepted provisionally:** a dedicated Translate Column operation, while investigating whether existing OpenRefine operation infrastructure can be reused. **Our follow-up:** “what's the workload and effort using a grel compared to adding another menu option?” This helped distinguish a minimal prototype from our desired full user experience.

The main method in how we familiarized ourselves with OpenRefine was by using it. We specifically spent a lot of time using the various ‘Add to Column” features, because we knew that our feature would be similar to it. Besides this, we also frequently asked Codex CLI where specific parts of the code lived and how certain features were implemented.




## 2. Comprehension process: navigating OpenRefine

We have discussed the parts of OpenRefine most relevant to the feature: **Add column based on this column** (expression preview and new-column behavior), **Add column by fetching URLs** (network-oriented operation), and the **column dropdown menu** (entry point for a dedicated operation).

For the first half of research time for this feature, we were set on implementing it as a GREL function. As a result, we studied the official GREL function documentation and used Codex to navigate to the GREL functions’ code in the repository. The “Find Definition” shortcut was pretty helpful to us during this part.

We also used Codex extensively to explain entire classes/files to us rather than reading hundreds of lines of code.

## 3. Implementation process and pair programming

| Step | Work performed / planned | Driver | Navigator | Outcome / role switch |
|---|---|---|---|---|
| 1 | Explore GREL, URL fetching, and dedicated menu designs | Ryan | Vincent + Codex | Dedicated menu selected as proposed UX |
| 2 | Investigate existing OpenRefine operation classes | Vincent | Ryan + Codex | Within our own time, we used codex to explain the implementation made to our feature. |
| 3 | Implement LibreTranslate HTTP client | Ryan | Vincent + Codex | Codex proposed creating this class to handle outgoing requests to the libretranslate server |
| 4 | Implement dialog and real translation preview | Vincent + Ryan + Codex | Vincent + Ryan + Codex | Codex helped us generate the functions/classes and plan the design |
| 5 | Implement background execution, cancellation, and column commit | Ryan + Codex | Vincent + Codex | Codex helped us design this feature and navigate the codebase |

More General Overview:

1.
Initial Research

Driver: Both
Navigator: Both

Before we even interacted with the agent, we spent around three hours thinking about the best way to implement this feature. Our most important discussions during this time were whether or not to implement this as a GREL function and how to handle the various error cases with LibreTranslate. While we researched and discussed, we recorded all of our design decisions inside Google Docs, so that we would be able to just copy and paste them into the Codex CLI.

This part consumed an overwhelming majority of the time we spent on this project. But it made the rest of the feature very easy, because we had thought out so much of it already.

2.
First Implementation

Driver: Ryan
Navigator: Vincent

After a very long research process, we were finally ready to have Codex begin implementing the feature. Ryan used the grill-me skill shown in lecture before Codex wrote any code. We spent around 20 extra minutes answering the 20+ questions that Codex subsequently asked us.

Once Codex had finalized the design, it only took around 10 minutes for it to finish writing the code. It worked correctly on the first try, but there were still clearly some tweaks that we wanted to do. All of our design choices did appear to be successfully implemented, though.

3.
Tweaking various things

Driver: Vincent
Navigator: Ryan

Vincent was mainly fixing the various issues that Codex was unable to get right on the first try.
Emoji handling.
Text issue in the “Ok” button.
Shared cell validation for preview and actual translation columns.


**When we switched driver/navigator roles and how that affected our work:** If either of us are the driver, then usually we are the ones talking to codex and planning out the design. The navigator will make sure we are following our proposed design doc and help clairfy any confusion between the driver/codex. Once the driver pushes the changes, we switch roles so that each of us has a chance to interact with codex.

## 4. Running and testing

Installing libretranslate:

```powershell
python -m pip install libretranslate
libretranslate --load-only en,es,zh
```

In a separate terminal while the server is running on our machine, we send a request "Hello World" expecting the translation to be Spanish. The command below:

```powershell
$body = @{ q = 'Hello world'; source = 'en'; target = 'es' } | ConvertTo-Json
Invoke-RestMethod -Uri 'http://localhost:5000/translate' -Method Post -ContentType 'application/json' -Body $body
```

**Expected result:** a response containing `translatedText`, “Hola mundo”.

**Planned manual tests:** preview shows real results; OK is disabled while preview is pending; changing language ignores outdated preview responses; only filtered rows are processed; blank cells remain blank; unsupported language pairs report errors; server shutdown aborts without a partial column; cancellation discards uncommitted results; duplicate destination names are validated; long or mixed-language cells are handled consistently. For each test, record **Write → Run/Test → Debug/Obstacle**, with expected and actual results.

**Additional manual tests (expected result → actual result → fix or limitation):**
We tested the data set manually. We had codex create a csv file filled with edge cases we came up from our edge cases table. To our surprise, most of the edge cases passed such as mixed languages or blank cell. Two edge cases that didn't pass was HTML only text and text with emojis. Those two tests produced incorrect output than what we had expected. We are still deciding if we want to handle those specific cases.

- Prompt: “Can you generate me another csv file that handles these specific states. Make the file as small as possible.”
- AI assistance: Codex created a small CSV covering blank, preserve, translate, and error states.
- Verification: We imported the data into OpenRefine and manually checked the preview and translated output.

Manual testing confirmed that punctuation-only and emoji-only cells are preserved after adding a shared check for nonblank strings with no letters or digits. Both preview and full-column execution use this check because the full operation independently reads and translates the filtered rows rather than reusing preview results.

- **Emoji mixed with text:** Manual testing showed that LibreTranslate can drop emoji while translating surrounding text. Consider preserving emoji separately and restoring them without changing their order or placement. This is not implemented yet.
- **HTML-only cells:** Manual testing showed incorrect translation when HTML was sent as plain text. Investigate LibreTranslate's `format: "html"` option and decide how to distinguish HTML containing readable text from markup with no readable text. Mixed HTML/plain-text batches also need consideration because the format applies to the request. This is not implemented yet.


## 5. Obstacles encountered

**Architectural uncertainty.** We could not assume the existing Add Column operation supports cancellation or background progress just because its dialog has OK and Cancel buttons. We responded by treating these as codebase-investigation tasks rather than claiming they already work.

**Findings after inspection:** Codex traced the translation operation and found that TranslationProcess extends OpenRefine’s LongRunningProcess. It updates progress as batches finish and checks for cancellation between batches and before committing results. Translations are collected in memory, and the new column is added through OpenRefine’s history system only after completion. This means cancellation or an operation-wide failure should leave no partial column, although an in-flight request may finish before cancellation takes effect. These findings came from code inspection; cancellation and progress still need manual verification.

## 6. Resources consulted

| Resource | How it helped |
|---|---|
| ChatGPT | Compared GREL, URL fetching, and a dedicated operation; discussed preview, API requests, cancellation, and Windows setup |
| Codex / other agentic tool | Assisted with OpenRefine startup configuration, code navigation, code creation |
| OpenRefine code and documentation | Reference for existing column operations and UI patterns |
| LibreTranslate local installation/API | Reference for local server and `/translate` endpoint |

**Skills used with AI tools (if any):** [List exact skills, what they did, and whether their results were verified; otherwise write 'none']. Do not invent consulted sources.

## 7. Reflection

We think that we definitely used less AI for planning than most software engineers. Considering that we spent 3 hours debating the best design implementation, we probably could have cut down on it a lot if we had used AI. AI was primarily used for the coding portion of our feature and less for the design.

Because we were so actively involved in the design process, we were always on the same page while pair programming. Most of what the pair programming came down to was one person doing independent research with Codex and Google while the other tinkered with the specific issue. We didn’t run into any big problems.

Writing the process journal helped us think about our mistakes in how we used/did not use AI. Verbalizing the good and bad parts of our AI usage makes it clear what we should and should not do next time.

Our main takeaway from this specific experience is to have a balance of both humans and AI in the design process. If the design is solely made up by humans, it will take a long time to finish and probably have some slight oversights. On the other hand, a design solely made by AI can be executed perfectly, but have much more severe oversights than if it was made by a human. I feel like our balance was 80-20 human-to-AI, which is probably something we should focus on balancing more in the future.
