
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

    /** Preserve nonblank symbol-only text without language detection or translation. */
    public static boolean shouldPreserveUntranslated(String text) {
        return !text.isBlank() && text.codePoints().noneMatch(Character::isLetterOrDigit);
    }

    public LibreTranslateClient() {
        endpoint = URI.create(setting("refine.libretranslate.url", "REFINE_LIBRETRANSLATE_URL", "http://127.0.0.1:5000"));
        String host = endpoint.getHost();
        if (!"http".equals(endpoint.getScheme()) || host == null
                || !(host.equals("localhost") || host.equals("127.0.0.1") || host.equals("[::1]") || host.equals("::1"))
                || endpoint.getRawUserInfo() != null || endpoint.getRawQuery() != null || endpoint.getRawFragment() != null) {
            throw new IllegalArgumentException("LibreTranslate URL must be a local HTTP endpoint");
        }
        timeout = Duration.ofSeconds(Integer.parseInt(setting("refine.libretranslate.timeout", "REFINE_LIBRETRANSLATE_TIMEOUT", "30")));
        batchSize = Integer.parseInt(setting("refine.libretranslate.batch_size", "REFINE_LIBRETRANSLATE_BATCH_SIZE", "20"));
        retries = Integer.parseInt(setting("refine.libretranslate.retries", "REFINE_LIBRETRANSLATE_RETRIES", "2"));
        if (batchSize < 1 || timeout.isNegative() || timeout.isZero() || retries < 0) {
            throw new IllegalArgumentException("Invalid LibreTranslate configuration");
        }
        client = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    private static String setting(String property, String environment, String defaultValue) {
        String configured = System.getProperty(property);
        if (configured == null || configured.isBlank()) {
            configured = System.getenv(environment);
        }
        return configured == null || configured.isBlank() ? defaultValue : configured;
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
