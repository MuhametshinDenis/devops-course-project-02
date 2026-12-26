package github.devops.course.api.modules.auth;

import github.devops.course.api.modules.auth.dto.SignInDto;
import github.devops.course.api.modules.sessions.SessionService;
import github.devops.course.api.modules.users.dto.SignUpDto;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication")
class AuthController {
    private final AuthService auth;

    AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/sign-up")
    @Operation(
            operationId = "AuthController_signUp",
            summary = "Register an account and start a session")
    @ApiResponse(
            responseCode = "201",
            description = "Account created.",
            useReturnTypeSchema = true,
            headers =
                    @Header(
                            name = HttpHeaders.SET_COOKIE,
                            description = "New __Host-sid session cookie.",
                            schema = @Schema(type = "string")))
    @ApiResponse(
            responseCode = "400",
            description = "Invalid email or password format.",
            content = @Content)
    @ApiResponse(
            responseCode = "403",
            description = "Cross-origin write rejected.",
            content = @Content)
    @ApiResponse(
            responseCode = "409",
            description = "Email is already registered.",
            content = @Content)
    ResponseEntity<UserProfileDto> signUp(
            @Valid @RequestBody SignUpDto input,
            @Parameter(hidden = true) @CookieValue(name = SessionService.COOKIE, required = false)
                    String previous) {
        return response(auth.signUp(input, previous), HttpStatus.CREATED);
    }

    @PostMapping("/sign-in")
    @Operation(operationId = "AuthController_signIn", summary = "Sign in with email and password")
    @ApiResponse(
            responseCode = "200",
            description = "Signed in.",
            useReturnTypeSchema = true,
            headers =
                    @Header(
                            name = HttpHeaders.SET_COOKIE,
                            description = "New __Host-sid session cookie.",
                            schema = @Schema(type = "string")))
    @ApiResponse(
            responseCode = "400",
            description = "Invalid email or password format.",
            content = @Content)
    @ApiResponse(
            responseCode = "401",
            description = "Invalid email or password.",
            content = @Content)
    @ApiResponse(
            responseCode = "403",
            description = "Cross-origin write rejected.",
            content = @Content)
    ResponseEntity<UserProfileDto> signIn(
            @Valid @RequestBody SignInDto input,
            @Parameter(hidden = true) @CookieValue(name = SessionService.COOKIE, required = false)
                    String previous) {
        return response(auth.signIn(input, previous), HttpStatus.OK);
    }

    private ResponseEntity<UserProfileDto> response(AuthService.Login login, HttpStatus status) {
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, login.cookie().toString())
                .body(login.profile());
    }
}
