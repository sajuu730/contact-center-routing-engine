package io.routing;

import org.junit.jupiter.api.Test;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {
    @Test
    void acceptsBase64EncodedSecretOfAtLeastThirtyTwoBytes() {
        byte[] expected = new byte[32];
        for (int i = 0; i < expected.length; i++) expected[i] = (byte) i;
        assertArrayEquals(expected, SecurityConfig.decodeSecret(Base64.getEncoder().encodeToString(expected)));
    }

    @Test
    void rejectsMissingSecretOutsideExplicitDevelopmentMode() {
        assertThrows(IllegalStateException.class, () -> SecurityConfig.decodeSecret(""));
        assertThrows(IllegalStateException.class, () -> SecurityConfig.decodeSecret("   "));
        assertThrows(IllegalStateException.class, () -> SecurityConfig.decodeSecret(null));
    }

    @Test
    void rejectsMalformedBase64Secret() {
        var error = assertThrows(IllegalStateException.class,
                () -> SecurityConfig.decodeSecret("not-valid-base64!"));
        assertTrue(error.getMessage().contains("Base64"));
        assertInstanceOf(IllegalArgumentException.class, error.getCause());
    }

    @Test
    void rejectsDecodedSecretShorterThanThirtyTwoBytes() {
        String shortSecret = Base64.getEncoder().encodeToString(new byte[31]);
        var error = assertThrows(IllegalStateException.class,
                () -> SecurityConfig.decodeSecret(shortSecret));
        assertTrue(error.getMessage().contains("32 bytes"));
    }
}
