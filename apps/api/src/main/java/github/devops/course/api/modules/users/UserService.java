package github.devops.course.api.modules.users;

import github.devops.course.api.modules.users.dto.SignUpDto;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import github.devops.course.api.shared.PasswordProvider;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordProvider passwords;

    UserService(UserRepository users, PasswordProvider passwords) {
        this.users = users;
        this.passwords = passwords;
    }

    @Transactional
    public UserProfileDto initialize(SignUpDto input) {
        String hash = passwords.hash(input.password());
        if (!users.lockAndCheckEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT);
        }
        return create(input.email(), hash, "ADMIN");
    }

    public UserProfileDto register(SignUpDto input) {
        return create(input.email(), passwords.hash(input.password()), "CUSTOMER");
    }

    public Optional<UserCredentials> findCredentials(String email) {
        return users.findCredentials(email.toLowerCase(Locale.ROOT));
    }

    public Optional<UserProfileDto> findProfile(UUID id) {
        return users.findProfile(id);
    }

    private UserProfileDto create(String email, String hash, String role) {
        return users.insert(email.toLowerCase(Locale.ROOT), hash, role)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT));
    }
}
