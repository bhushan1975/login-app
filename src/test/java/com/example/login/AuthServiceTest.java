package com.example.login;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class AuthServiceTest {
    private final UserRepository repo = mock(UserRepository.class);
    private final JwtService jwt = new JwtService("test-secret-test-secret-test-secret", 5);
    private final AuthService auth = new AuthService(repo, jwt);

    @Test
    void duplicateUsernameIsRejected() {
        when(repo.createIfAbsent(any())).thenReturn(false);
        var e = assertThrows(ResponseStatusException.class, () -> auth.register("deva", "password123"));
        assertEquals(409, e.getStatusCode().value());
    }

    @Test
    void unknownUserCannotLogIn() {
        when(repo.find("nobody")).thenReturn(Optional.empty());
        var e = assertThrows(ResponseStatusException.class, () -> auth.login("nobody", "password123"));
        assertEquals(401, e.getStatusCode().value());
    }

    @Test
    void tokenRoundTrip() {
        assertEquals("deva", jwt.verify(jwt.issue("deva")));
    }
}
