package io.javafxboot;

import io.javafxboot.toolbox.service.ToolboxService;
import io.javafxboot.toolbox.util.MorseCodeUtil;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(properties = "selenium.enabled=false")
@ActiveProfiles("demo")
class ToolboxServiceTest {

    @Autowired
    private ToolboxService toolboxService;

    @Test
    void formatJsonPretty() {
        String result = toolboxService.formatJson("{\"a\":1,\"b\":[2,3]}");
        assertTrue(result.contains("\n"));
    }

    @Test
    void base64RoundTrip() {
        String encoded = toolboxService.transformText("Base64 编码", "hello", null);
        String decoded = toolboxService.transformText("Base64 解码", encoded, null);
        assertEquals("hello", decoded);
    }

    @Test
    void morseEncodeDecode() {
        String morse = MorseCodeUtil.encode("SOS");
        assertEquals("SOS", MorseCodeUtil.decode(morse));
    }
}
