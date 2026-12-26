package github.devops.course.api.modules.sessions;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SessionController {
    private final SessionService sessions;

    SessionController(SessionService sessions) {
        this.sessions = sessions;
    }

    @PostMapping("/auth/sign-out")
    @Operation(
            operationId = "SessionsController_signOut",
            tags = "Sessions",
            summary = "Sign out of the current session")
    @SecurityRequirement(name = "sessionCookie")
    @ApiResponse(
            responseCode = "204",
            description = "Session revoked.",
            headers =
                    @Header(
                            name = HttpHeaders.SET_COOKIE,
                            description = "Clears the __Host-sid cookie.",
                            schema = @Schema(type = "string")))
    @ApiResponse(
            responseCode = "401",
            description = "A valid session is required.",
            content = @Content)
    @ApiResponse(
            responseCode = "403",
            description = "Cross-origin write rejected.",
            content = @Content)
    ResponseEntity<Void> signOut(
            @Parameter(hidden = true) @CookieValue(SessionService.COOKIE) String token) {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, sessions.revoke(token).toString())
                .build();
    }
}
