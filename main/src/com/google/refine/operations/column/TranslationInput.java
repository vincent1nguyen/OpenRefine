
package com.google.refine.operations.column;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.google.refine.util.DetectLanguageUtils;

/** Shared cell preparation for translation previews and full-column execution. */
public record TranslationInput(Action action, String text, String language, String error) {

    public enum Action {
        BLANK, PRESERVE, TRANSLATE, ERROR
    }

    public static TranslationInput prepare(Object value, String source, String target,
            Map<String, List<String>> languages, int limit) {
        if (value == null) {
            return new TranslationInput(Action.BLANK, "", source, "");
        }
        if (!(value instanceof String || value instanceof Number || value instanceof Boolean)) {
            return failure("Unsupported cell value");
        }
        String text = value.toString();
        if (text.isBlank()) {
            return new TranslationInput(Action.BLANK, "", source, "");
        }
        if (text.codePoints().noneMatch(Character::isLetterOrDigit)) {
            return new TranslationInput(Action.PRESERVE, text, source, "");
        }
        if (limit >= 0 && text.codePointCount(0, text.length()) > limit) {
            return failure("Text exceeds LibreTranslate character limit of " + limit);
        }
        String language = source;
        if ("auto".equals(source)) {
            try {
                var detected = DetectLanguageUtils.detect(text);
                if (!detected.isPresent()) {
                    return failure("Cannot detect language");
                }
                language = detected.get().getLanguage();
                // The detector uses zh, while some LibreTranslate installations advertise zh-Hans.
                if ("zh".equals(language) && !languages.containsKey(language) && languages.containsKey("zh-Hans")) {
                    language = "zh-Hans";
                }
            } catch (IOException e) {
                return failure("Cannot detect language: " + e.getMessage());
            }
        }
        if (language.equals(target)) {
            return new TranslationInput(Action.PRESERVE, text, language, "");
        }
        if (!languages.getOrDefault(language, List.of()).contains(target)) {
            return failure("Language package " + language + " \u2192 " + target + " is not installed");
        }
        return new TranslationInput(Action.TRANSLATE, text, language, "");
    }

    private static TranslationInput failure(String message) {
        return new TranslationInput(Action.ERROR, "", "", message);
    }
}
