package github.devops.course.api.modules.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import github.devops.course.api.modules.auth.dto.SignInDto;
import github.devops.course.api.modules.sessions.SessionService;
import github.devops.course.api.modules.users.UserCredentials;
import github.devops.course.api.modules.users.UserService;
import github.devops.course.api.modules.users.dto.SignUpDto;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import github.devops.course.api.shared.PasswordProvider;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    private static final String OLD_SESSION = "old-session";
    private static final String HASH = "hash";

    @Mock UserService users;
    @Mock SessionService sessions;
    @Mock PasswordProvider passwords;
    @InjectMocks AuthService auth;

    private final UserProfileDto profile =
            new UserProfileDto(UUID.randomUUID(), "user@example.test", "CUSTOMER");
    private final SignInDto input = new SignInDto(profile.email(), "test-password");
    private final ResponseCookie cookie =
            ResponseCookie.from(SessionService.COOKIE, "new-session").build();

    @Test
    void signUpRegistersUserAndStartsSession() {
        var registration = new SignUpDto(input.email(), input.password());
        when(users.register(registration)).thenReturn(profile);
        when(sessions.start(profile.id(), null)).thenReturn(cookie);

        assertThat(auth.signUp(registration, null))
                .isEqualTo(new AuthService.Login(profile, cookie));
    }

    @Test
    void failedRegistrationDoesNotStartSession() {
        var registration = new SignUpDto(input.email(), input.password());
        when(users.register(registration))
                .thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));

        assertThatThrownBy(() -> auth.signUp(registration, OLD_SESSION))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        verifyNoInteractions(sessions);
    }

    @Test
    void signInVerifiesPasswordAndReplacesPreviousSession() {
        when(users.findCredentials(input.email()))
                .thenReturn(Optional.of(new UserCredentials(profile, HASH)));
        when(passwords.matches(input.password(), HASH)).thenReturn(true);
        when(sessions.start(profile.id(), OLD_SESSION)).thenReturn(cookie);

        assertThat(auth.signIn(input, OLD_SESSION))
                .isEqualTo(new AuthService.Login(profile, cookie));
    }

    @Test
    void unknownEmailIsUnauthorized() {
        when(users.findCredentials(input.email())).thenReturn(Optional.empty());

        assertUnauthorized();
        verifyNoInteractions(passwords);
    }

    @Test
    void wrongPasswordIsUnauthorized() {
        when(users.findCredentials(input.email()))
                .thenReturn(Optional.of(new UserCredentials(profile, HASH)));
        when(passwords.matches(input.password(), HASH)).thenReturn(false);

        assertUnauthorized();
    }

    private void assertUnauthorized() {
        assertThatThrownBy(() -> auth.signIn(input, OLD_SESSION))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error ->
                                assertThat(error.getStatusCode())
                                        .isEqualTo(HttpStatus.UNAUTHORIZED));
        verifyNoInteractions(sessions);
    }
}
