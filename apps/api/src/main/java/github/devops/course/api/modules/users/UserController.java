package github.devops.course.api.modules.users;

import github.devops.course.api.modules.users.dto.SignUpDto;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
class UserController {
    private final UserService users;

    UserController(UserService users) {
        this.users = users;
    }

    @PostMapping("/init")
    @Operation(
            operationId = "InitController_initialize",
            tags = "Initialization",
            summary = "Create the first administrator in an empty users table")
    @ApiResponse(
            responseCode = "201",
            description = "Administrator created.",
            useReturnTypeSchema = true)
    @ApiResponse(
            responseCode = "400",
            description = "Invalid email or password.",
            content = @Content)
    @ApiResponse(
            responseCode = "403",
            description = "Cross-origin write rejected.",
            content = @Content)
    @ApiResponse(
            responseCode = "409",
            description = "The system is already initialized.",
            content = @Content)
    @ResponseStatus(HttpStatus.CREATED)
    UserProfileDto initialize(@Valid @RequestBody SignUpDto input) {
        return users.initialize(input);
    }

    @GetMapping("/me")
    @Operation(
            operationId = "MeController_me",
            tags = "Users",
            summary = "Read the current user profile")
    @SecurityRequirement(name = "sessionCookie")
    @ApiResponse(
            responseCode = "200",
            description = "Current user profile.",
            useReturnTypeSchema = true)
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    UserProfileDto me(@Parameter(hidden = true) @RequestAttribute UserProfileDto profile) {
        return profile;
    }
}
