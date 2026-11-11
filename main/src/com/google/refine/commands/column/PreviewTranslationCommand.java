
package com.google.refine.commands.column;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.JsonNode;

import com.google.refine.commands.Command;
import com.google.refine.operations.column.LibreTranslateClient;
import com.google.refine.util.DetectLanguageUtils;
import com.google.refine.util.ParsingUtilities;

public class PreviewTranslationCommand extends Command {

    @Override
    public void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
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
                if (!value.isNull() && !value.isTextual() && !value.isNumber() && !value.isBoolean()) {
                    error = "Unsupported cell value";
                } else if (LibreTranslateClient.shouldPreserveUntranslated(text)) {
                    translation = text;
                } else if (!text.isBlank()) {
                    String language = source;
                    if (limit >= 0 && text.codePointCount(0, text.length()) > limit) {
                        error = "Text exceeds LibreTranslate character limit of " + limit;
                    } else if ("auto".equals(source)) {
                        try {
                            var detected = DetectLanguageUtils.detect(text);
                            if (detected.isPresent()) {
                                language = detected.get().getLanguage();
                            } else {
                                error = "Cannot detect language";
                            }
                        } catch (IOException e) {
                            error = "Cannot detect language: " + e.getMessage();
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
