package github.devops.course.api.modules.authorization;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import github.devops.course.api.modules.sessions.SessionService;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import jakarta.servlet.http.Cookie;
import java.util.UUID;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AccessInterceptorTest {
    private static final String POST = "POST";
    private static final String PUBLIC_ROUTE = "publicRoute";

    @Mock SessionService sessions;
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @ParameterizedTest
    @ValueSource(strings = {"/init", "/auth/sign-up", "/auth/sign-in"})
    void publicRoutesAllowRequestsWithoutSession(String path) {
        assertThat(allow(request(POST, path), PUBLIC_ROUTE)).isTrue();
        verifyNoInteractions(sessions);
    }

    @ParameterizedTest
    @CsvSource({"GET, /me", "GET, /products", "POST, /auth/sign-out", "POST, /products"})
    void protectedRoutesRequireCookie(String method, String path) {
        when(sessions.require(null))
                .thenThrow(new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        assertThatThrownBy(() -> allow(request(method, path), PUBLIC_ROUTE))
                .isInstanceOfSatisfying(
                        ResponseStatusException.class,
                        error ->
                                assertThat(error.getStatusCode())
                                        .isEqualTo(HttpStatus.UNAUTHORIZED));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADMIN", "CUSTOMER"})
    void catalogReadExposesProfileAndDisablesCaching(String role) {
        var request = request("GET", "/products");
        var profile = authenticate(request, role);

        assertThat(allow(request, PUBLIC_ROUTE)).isTrue();
        assertThat(request.getAttribute("profile")).isEqualTo(profile);
        assertThat(response.getHeader("Cache-Control")).isEqualTo("no-store");
    }

    @ParameterizedTest
    @CsvSource({"ADMIN, true, 200", "CUSTOMER, false, 403"})
    void adminOnlyHandlerChecksRole(String role, boolean allowed, int status) {
        var request = request(POST, "/products");
        authenticate(request, role);

        assertThat(allow(request, "adminRoute")).isEqualTo(allowed);
        assertThat(response.getStatus()).isEqualTo(status);
    }

    @ParameterizedTest
    @CsvSource({
        "Origin, https://other.example.test",
        "Origin, http://localhost:3000",
        "Origin, null",
        "Referer, https://other.example.test/page",
        "Sec-Fetch-Site, cross-site"
    })
    void crossOriginWritesAreRejectedBeforeAuthentication(String header, String value) {
        var request = request(POST, "/auth/sign-in");
        request.addHeader(header, value);

        assertThat(allow(request, PUBLIC_ROUTE)).isFalse();
        assertThat(response.getStatus()).isEqualTo(403);
        verifyNoInteractions(sessions);
    }

    @ParameterizedTest
    @CsvSource({
        "Origin, http://localhost:8000",
        "Origin, https://shop.example.test:443",
        "Referer, https://shop.example.test/catalog"
    })
    void acceptsRequestOriginOrConfiguredPublicOrigin(String header, String value) {
        var request = request(POST, "/auth/sign-in");
        request.addHeader(header, value);

        assertThat(allow(request, PUBLIC_ROUTE)).isTrue();
    }

    private MockHttpServletRequest request(String method, String path) {
        var request = new MockHttpServletRequest(method, path);
        request.setServletPath(path);
        request.setServerPort(8000);
        return request;
    }

    private UserProfileDto authenticate(MockHttpServletRequest request, String role) {
        var profile = new UserProfileDto(UUID.randomUUID(), "user@example.test", role);
        request.setCookies(new Cookie(SessionService.COOKIE, "session"));
        when(sessions.require("session")).thenReturn(profile);
        return profile;
    }

    private boolean allow(MockHttpServletRequest request, String method) {
        var interceptor = new AccessInterceptor(sessions, "https://shop.example.test");
        try {
            return interceptor.preHandle(
                    request, response, new HandlerMethod(new Routes(), method));
        } catch (NoSuchMethodException error) {
            throw new AssertionError(error);
        }
    }

    static class Routes {
        public void publicRoute() {}

        @AdminOnly
        public void adminRoute() {}
    }
}
