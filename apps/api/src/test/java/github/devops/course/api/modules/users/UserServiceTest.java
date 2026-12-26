package github.devops.course.api.modules.users;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    private static final String HASH = "hash";

    @Mock UserRepository users;
    @Mock PasswordProvider passwords;
    @InjectMocks UserService service;

    private final SignUpDto input = new SignUpDto("User@Example.Test", "test-password");
    private final String email = "user@example.test";

    @Test
    void firstAccountIsAdministrator() {
        var admin = new UserProfileDto(UUID.randomUUID(), email, "ADMIN");
        when(users.lockAndCheckEmpty()).thenReturn(true);
        when(passwords.hash(input.password())).thenReturn(HASH);
        when(users.insert(email, HASH, "ADMIN")).thenReturn(Optional.of(admin));

        assertThat(service.initialize(input)).isEqualTo(admin);
    }

    @Test
    void initializationRejectsNonEmptyUsersTable() {
        when(users.lockAndCheckEmpty()).thenReturn(false);

        assertThatThrownBy(() -> service.initialize(input))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
        verify(users, never()).insert(anyString(), anyString(), anyString());
    }

    @Test
    void registrationStoresNormalizedEmailAndHashedPasswordForCustomer() {
        var customer = new UserProfileDto(UUID.randomUUID(), email, "CUSTOMER");
        when(passwords.hash(input.password())).thenReturn(HASH);
        when(users.insert(email, HASH, "CUSTOMER")).thenReturn(Optional.of(customer));

        assertThat(service.register(input)).isEqualTo(customer);
    }

    @Test
    void duplicateEmailReturnsConflict() {
        when(passwords.hash(input.password())).thenReturn(HASH);
        when(users.insert(email, HASH, "CUSTOMER")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.register(input))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error -> assertThat(error.getStatusCode()).isEqualTo(HttpStatus.CONFLICT));
    }

    @Test
    void credentialLookupNormalizesEmail() {
        service.findCredentials(input.email());

        verify(users).findCredentials(email);
    }
}
