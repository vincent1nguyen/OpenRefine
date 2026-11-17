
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
    public void resolvesDetectedChineseToInstalledSimplifiedChinese() {
        TranslationInput input = TranslationInput.prepare("今天天气很好，我们一起去公园散步，欣赏美丽的花草树木。",
                "auto", "en", Map.of("zh-Hans", List.of("en")), -1);
        assertEquals(input.action(), TranslationInput.Action.TRANSLATE);
        assertEquals(input.language(), "zh-Hans");
    }

    @Test
    public void readsInstalledPairsLimitAndBatchTranslation() throws Exception {
        String previous = System.getProperty("refine.libretranslate.url");
        try (MockWebServer server = new MockWebServer()) {
            server.start();
            System.setProperty("refine.libretranslate.url", server.url("/").toString());
            server.enqueue(new MockResponse.Builder()
                    .body("[{\"code\":\"en\",\"targets\":[\"fr\",\"zh-Hans\",\"\",null,123]},"
                            + "{\"code\":\"fr\",\"targets\":[\"en\"]},"
                            + "{\"code\":\"zh-Hans\",\"targets\":[\"en\"]},"
                            + "{\"code\":\"\",\"targets\":[\"en\"]}]")
                    .build());
            server.enqueue(new MockResponse.Builder().body("{\"charLimit\":100}").build());
            server.enqueue(new MockResponse.Builder().body("{\"translatedText\":[\"bonjour\",\"salut\"]}").build());
            LibreTranslateClient client = new LibreTranslateClient();
            Map<String, List<String>> languages = client.languages();
            assertEquals(languages.get("en"), List.of("fr", "zh-Hans", "en"));
            assertEquals(languages.get("zh-Hans"), List.of("en", "zh-Hans"));
            assertFalse(languages.containsKey(""));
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
