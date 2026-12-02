package com.jfcbxp.supervendedor.security;

import com.jfcbxp.supervendedor.enums.UserSecurityRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JWTUtilTest {

    private JWTUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JWTUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef");
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", "3600");
        jwtUtil.init();
    }

    @Test
    void generatesAndValidatesTokenForUser() {
        String token = jwtUtil.generateToken(user());

        assertThat(jwtUtil.validateToken(token)).isTrue();
        assertThat(jwtUtil.getUsernameFromToken(token)).isEqualTo("seller-1");
        assertThat(jwtUtil.getAllClaimsFromToken(token).get("fullName", String.class))
                .isEqualTo("Ana Silva");
        assertThat(jwtUtil.getAllClaimsFromToken(token).get("role", List.class))
                .contains("ROLE_USER");
    }

    @Test
    void renewsTokenWithoutChangingSubject() {
        String renewedToken = jwtUtil.updateToken(jwtUtil.generateToken(user()));

        assertThat(jwtUtil.validateToken(renewedToken)).isTrue();
        assertThat(jwtUtil.getUsernameFromToken(renewedToken)).isEqualTo("seller-1");
    }

    @Test
    void rejectsExpiredToken() {
        ReflectionTestUtils.setField(jwtUtil, "expirationTime", "-1");
        String expiredToken = jwtUtil.generateToken(user());

        assertThat(jwtUtil.validateToken(expiredToken)).isFalse();
    }

    private UserSecurity user() {
        return UserSecurity.builder()
                .username("seller-1")
                .password("encoded-password")
                .fullName("Ana Silva")
                .enabled(true)
                .roles(List.of(UserSecurityRole.ROLE_USER))
                .build();
    }
}
