package com.fazbear.orden.checkout;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;

class CheckoutNotificationEmailTest {
    @Test
    void choosesFirstValidMailboxFromTheAccount() {
        assertEquals("cliente@example.org", CheckoutService.notificationEmail(token(Map.of(
            "email", "cliente@example.org", "preferred_username", "otro@example.org"))));
        assertEquals("cliente+ev3@duocuc.cl", CheckoutService.notificationEmail(token(Map.of(
            "email", "cliente@example.org\r\nBcc: otro@example.org", "preferred_username", "cliente+ev3@duocuc.cl"))));
        assertEquals("cliente@duocuc.cl", CheckoutService.notificationEmail(token(Map.of(
            "preferred_username", "cliente", "upn", "cliente@duocuc.cl"))));
    }

    @Test
    void leavesMissingOrUnusableMailboxBlank() {
        assertEquals("", CheckoutService.notificationEmail(token(Map.of(
            "email", "cliente@example.org,otro@example.org", "upn", "usuario#EXT#@tenant.onmicrosoft.com"))));
        assertEquals("", CheckoutService.notificationEmail(token(Map.of())));
    }

    private Jwt token(Map<String, Object> claims) {
        return Jwt.withTokenValue("local").header("alg", "RS256").subject("cliente")
            .claims(values -> values.putAll(claims)).build();
    }
}
