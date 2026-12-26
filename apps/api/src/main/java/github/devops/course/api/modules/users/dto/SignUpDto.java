package github.devops.course.api.modules.users.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.CodePointLength;

public record SignUpDto(
        @Schema(format = "email", example = "user@example.com")
                @NotNull
                @Email
                @Size(max = 254)
                @Pattern(regexp = EMAIL)
                String email,
        @Schema(
                        format = "password",
                        accessMode = Schema.AccessMode.WRITE_ONLY,
                        minLength = 12,
                        maxLength = 128)
                @NotNull
                @CodePointLength(min = 12, max = 128)
                @Pattern(regexp = "[^\\x00]*")
                String password) {
    public static final String EMAIL =
            "[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-zA-Z0-9!#$%&'*+/=?^_`{|}~-]+)*@"
                    + "(?:[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?\\.)+[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?";
}
