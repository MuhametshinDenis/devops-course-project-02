package github.devops.course.api.modules.auth.dto;

import github.devops.course.api.modules.users.dto.SignUpDto;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.CodePointLength;

public record SignInDto(
        @Schema(format = "email", example = "user@example.com")
                @NotNull
                @Email
                @Size(max = 254)
                @Pattern(regexp = SignUpDto.EMAIL)
                String email,
        @Schema(
                        format = "password",
                        accessMode = Schema.AccessMode.WRITE_ONLY,
                        minLength = 1,
                        maxLength = 128)
                @NotNull
                @CodePointLength(min = 1, max = 128)
                @Pattern(regexp = "[^\\x00]*")
                String password) {}
