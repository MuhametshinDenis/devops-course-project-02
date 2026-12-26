package github.devops.course.api.modules.sessions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import github.devops.course.api.modules.users.UserService;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SessionServiceTest {
    private static final String ACTIVE_TOKEN = "active";

    @Mock SessionRepository sessions;
    @Mock UserService users;
    @InjectMocks SessionService service;

    private final UUID userId = UUID.randomUUID();

    @Test
    void startStoresTokenDigestAndReturnsSecureCookie() {
        var cookie = service.start(userId, null);

        assertThat(cookie.getName()).isEqualTo("__Host-sid");
        assertThat(cookie.getValue()).isNotBlank();
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.getDomain()).isNull();
        assertThat(cookie.isSecure()).isTrue();
        assertThat(cookie.isHttpOnly()).isTrue();
        assertThat(cookie.getSameSite()).isEqualTo("Lax");
        assertThat(cookie.getMaxAge()).isEqualTo(Duration.ofDays(7));
        verify(sessions).insert(digest(cookie.getValue()), userId, cookie.getMaxAge());
    }

    @Test
    void startRevokesPreviousSessionBeforeIssuingNewToken() {
        var cookie = service.start(userId, "previous");

        var order = inOrder(sessions);
        order.verify(sessions).delete(digest("previous"));
        order.verify(sessions).insert(digest(cookie.getValue()), userId, Duration.ofDays(7));
        assertThat(cookie.getValue()).isNotEqualTo("previous");
    }

    @Test
    void activeSessionResolvesCurrentProfile() {
        var profile = new UserProfileDto(userId, "user@example.test", "CUSTOMER");
        when(sessions.findActiveUser(digest(ACTIVE_TOKEN))).thenReturn(Optional.of(userId));
        when(users.findProfile(userId)).thenReturn(Optional.of(profile));

        assertThat(service.require(ACTIVE_TOKEN)).isEqualTo(profile);
    }

    @Test
    void missingCookieIsRejectedWithoutRepositoryLookup() {
        assertUnauthorized(null);
        verifyNoInteractions(sessions, users);
    }

    @Test
    void expiredOrUnknownTokenIsRejected() {
        when(sessions.findActiveUser(digest("expired"))).thenReturn(Optional.empty());

        assertUnauthorized("expired");
        verifyNoInteractions(users);
    }

    @Test
    void missingUserInvalidatesSession() {
        when(sessions.findActiveUser(digest(ACTIVE_TOKEN))).thenReturn(Optional.of(userId));
        when(users.findProfile(userId)).thenReturn(Optional.empty());

        assertUnauthorized(ACTIVE_TOKEN);
    }

    @Test
    void revokeDeletesSessionAndExpiresCookie() {
        var cookie = service.revoke(ACTIVE_TOKEN);

        verify(sessions).delete(digest(ACTIVE_TOKEN));
        assertThat(cookie.getName()).isEqualTo("__Host-sid");
        assertThat(cookie.getValue()).isEmpty();
        assertThat(cookie.getMaxAge()).isZero();
        assertThat(cookie.getPath()).isEqualTo("/");
        assertThat(cookie.isSecure()).isTrue();
    }

    private void assertUnauthorized(String token) {
        assertThatThrownBy(() -> service.require(token))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error ->
                                assertThat(error.getStatusCode())
                                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    private byte[] digest(String token) {
        try {
            return MessageDigest.getInstance("SHA-256")
                    .digest(token.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException error) {
            throw new AssertionError(error);
        }
    }
}
