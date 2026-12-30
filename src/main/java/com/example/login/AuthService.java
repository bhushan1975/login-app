package com.example.login;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserRepository users;
    private final JwtService jwt;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
    // Compared against for unknown users so response time doesn't reveal who exists
    private final String dummyHash = encoder.encode("dummy-password");

    public AuthService(UserRepository users, JwtService jwt) {
        this.users = users;
        this.jwt = jwt;
    }

    public void register(String username, String password) {
        checkLength(password);
        var user = new User();
        user.setUsername(normalize(username));
        user.setPasswordHash(encoder.encode(password));
        user.setCreatedAt(Instant.now().toString());
        if (!users.createIfAbsent(user)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already taken");
        }
    }

    public String login(String username, String password) {
        checkLength(password);
        var user = users.find(normalize(username));
        String hash = user.map(User::getPasswordHash).orElse(dummyHash);
        boolean matches = encoder.matches(password, hash);
        if (user.isEmpty() || !matches) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        return jwt.issue(user.get().getUsername());
    }

    private static String normalize(String username) {
        return username.toLowerCase(Locale.ROOT);
    }

    private static void checkLength(String password) {
        // BCrypt only supports 72 bytes
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password too long");
        }
    }
}
