package github.devops.course.api.modules.auth.dto;

import static org.assertj.core.api.Assertions.assertThat;

import github.devops.course.api.modules.users.dto.SignUpDto;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CredentialsValidationTest {
    private static final ValidatorFactory FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = FACTORY.getValidator();
    private static final String EMAIL = "User@Example.Test";

    @AfterAll
    static void closeFactory() {
        FACTORY.close();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 11, 12, 128, 129})
    void passwordLengthDependsOnOperation(int length) {
        String password = "🔑".repeat(length);

        assertThat(VALIDATOR.validate(new SignUpDto(EMAIL, password)).isEmpty())
                .isEqualTo(length >= 12 && length <= 128);
        assertThat(VALIDATOR.validate(new SignInDto(EMAIL, password)).isEmpty())
                .isEqualTo(length <= 128);
    }

    @ParameterizedTest
    @ValueSource(
            strings = {
                "",
                "user",
                "user@",
                "a..b@example.test",
                "user@-example.test",
                "user@example"
            })
    void invalidEmailIsRejectedForBothOperations(String email) {
        assertThat(VALIDATOR.validate(new SignInDto(email, "password"))).isNotEmpty();
        assertThat(VALIDATOR.validate(new SignUpDto(email, "test-password"))).isNotEmpty();
    }

    @Test
    void missingCredentialsAreInvalid() {
        assertThat(VALIDATOR.validate(new SignUpDto(null, null))).hasSize(2);
        assertThat(VALIDATOR.validate(new SignInDto(null, null))).hasSize(2);
    }
}
