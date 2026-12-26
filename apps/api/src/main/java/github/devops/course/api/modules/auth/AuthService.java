package github.devops.course.api.modules.auth;

import github.devops.course.api.modules.auth.dto.SignInDto;
import github.devops.course.api.modules.sessions.SessionService;
import github.devops.course.api.modules.users.UserService;
import github.devops.course.api.modules.users.dto.SignUpDto;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import github.devops.course.api.shared.PasswordProvider;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class AuthService {
    private final UserService users;
    private final SessionService sessions;
    private final PasswordProvider passwords;

    AuthService(UserService users, SessionService sessions, PasswordProvider passwords) {
        this.users = users;
        this.sessions = sessions;
        this.passwords = passwords;
    }

    @Transactional
    public Login signUp(SignUpDto input, String previous) {
        return startSession(users.register(input), previous);
    }

    @Transactional
    public Login signIn(SignInDto input, String previous) {
        var account =
                users.findCredentials(input.email())
                        .filter(user -> passwords.matches(input.password(), user.passwordHash()))
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return startSession(account.profile(), previous);
    }

    private Login startSession(UserProfileDto profile, String previous) {
        return new Login(profile, sessions.start(profile.id(), previous));
    }

    record Login(UserProfileDto profile, ResponseCookie cookie) {}
}
