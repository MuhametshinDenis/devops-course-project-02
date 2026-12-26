package github.devops.course.api.modules.sessions;

import github.devops.course.api.modules.users.UserService;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SessionService {
    public static final String COOKIE = "__Host-sid";
    private static final Duration LIFETIME = Duration.ofDays(7);
    private final SecureRandom random = new SecureRandom();
    private final SessionRepository sessions;
    private final UserService users;

    SessionService(SessionRepository sessions, UserService users) {
        this.sessions = sessions;
        this.users = users;
    }

    @Transactional
    public ResponseCookie start(UUID userId, String previous) {
        if (previous != null) {
            sessions.delete(digest(previous));
        }
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        sessions.insert(digest(token), userId, LIFETIME);
        return sessionCookie(token, LIFETIME);
    }

    public UserProfileDto require(String token) {
        if (token == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return sessions.findActiveUser(digest(token))
                .flatMap(users::findProfile)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    ResponseCookie revoke(String token) {
        sessions.delete(digest(token));
        return sessionCookie("", Duration.ZERO);
    }

    private ResponseCookie sessionCookie(String value, Duration age) {
        return ResponseCookie.from(COOKIE, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(age)
                .build();
    }

    private byte[] digest(String token) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
