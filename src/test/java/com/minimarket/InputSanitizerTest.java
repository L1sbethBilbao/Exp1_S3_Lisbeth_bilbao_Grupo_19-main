package com.minimarket;

import com.minimarket.util.InputSanitizer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class InputSanitizerTest {

    @Autowired
    private InputSanitizer inputSanitizer;

    @Test
    void sanitize_removesScriptTag() {
        String dirty = "Bueno <script>alert('xss')</script> bueno";
        String clean = inputSanitizer.sanitize(dirty);
        assertFalse(clean.contains("<script>"));
        assertFalse(clean.contains("alert"));
    }

    @Test
    void sanitizeStrict_removesAllHtml() {
        String dirty = "<b>negrita</b> texto";
        String clean = inputSanitizer.sanitizeStrict(dirty);
        assertFalse(clean.contains("<b>"));
        assertTrue(clean.contains("negrita"));
    }
}
