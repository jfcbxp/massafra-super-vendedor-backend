package com.jfcbxp.supervendedor.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class PBKDF2EncoderTest {

    private PBKDF2Encoder encoder;

    @BeforeEach
    void setUp() {
        encoder = new PBKDF2Encoder();
        ReflectionTestUtils.setField(encoder, "secret", "test-only-pepper");
        ReflectionTestUtils.setField(encoder, "iteration", 1000);
        ReflectionTestUtils.setField(encoder, "keylength", 256);
    }

    @Test
    void encodesPasswordDeterministically() {
        assertThat(encoder.encode("correct-password"))
                .isEqualTo(encoder.encode("correct-password"));
    }

    @Test
    void matchesOnlyTheOriginalPassword() {
        String encoded = encoder.encode("correct-password");

        assertThat(encoder.matches("correct-password", encoded)).isTrue();
        assertThat(encoder.matches("incorrect-password", encoded)).isFalse();
    }
}
