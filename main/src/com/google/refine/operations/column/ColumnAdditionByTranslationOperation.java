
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

    @JsonProperty("baseColumnName")
    public String getBaseColumnName() {
        return baseColumnName;
    }

    @JsonProperty("newColumnName")
    public String getNewColumnName() {
        return newColumnName;
    }

    @JsonProperty("columnInsertIndex")
    public int getColumnInsertIndex() {
        return columnInsertIndex;
    }

    @JsonProperty("source")
    public String getSource() {
        return source;
    }

    @JsonProperty("target")
    public String getTarget() {
        return target;
    }

    @JsonProperty("onError")
    public OnError getOnError() {
        return onError;
    }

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

        @Override
        protected Runnable getRunnable() {
            return this;
        }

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
                if (!"auto".equals(source) && !languages.get(source).contains(target)) {
                    throw new IOException("Language package " + source + " → " + target + " is not installed");
                }
                List<CellAtRow> output = new ArrayList<>();
                Map<String, List<Input>> groups = new HashMap<>();
                engine.getAllFilteredRows().accept(project, new RowVisitor() {

                    @Override
                    public void start(Project p) {
                    }

                    @Override
                    public void end(Project p) {
                    }

                    @Override
                    public boolean visit(Project p, int rowIndex, Row row) {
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
                        if (LibreTranslateClient.shouldPreserveUntranslated(text)) {
                            output.add(new CellAtRow(rowIndex, new Cell(cell.value, null)));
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
                        if (_canceled) {
                            return;
                        }
                        List<Input> batch = inputs.subList(i, Math.min(i + client.batchSize, inputs.size()));
                        translateBatch(client, group.getKey(), batch, output);
                        done += batch.size();
                        _progress = total == 0 ? 100 : done * 100 / total;
                    }
                }
                if (_canceled) {
                    return;
                }
                project.history.addEntry(new HistoryEntry(historyId, project, _description,
                        ColumnAdditionByTranslationOperation.this,
                        new ColumnAdditionChange(newColumnName, columnInsertIndex, output)));
                project.processManager.onDoneProcess(this);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                if (!_canceled) {
                    project.processManager.onFailedProcess(this, e);
                }
            } catch (Exception e) {
                if (!_canceled) {
                    project.processManager.onFailedProcess(this, e);
                }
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
