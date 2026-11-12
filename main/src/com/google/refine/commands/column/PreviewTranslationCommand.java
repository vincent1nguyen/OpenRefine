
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
import com.google.refine.operations.column.TranslationInput;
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
                Object cellValue = value.isNull() ? null
                        : value.isTextual() || value.isNumber() || value.isBoolean() ? value.asText() : value;
                TranslationInput input = TranslationInput.prepare(cellValue, source, target, languages, limit);
                String translation = input.text();
                String error = input.error();
                if (input.action() == TranslationInput.Action.TRANSLATE) {
                    try {
                        translation = client.translate(List.of(input.text()), input.language(), target).get(0);
                    } catch (LibreTranslateClient.TranslationException e) {
                        translation = "";
                        error = e.getMessage();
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
