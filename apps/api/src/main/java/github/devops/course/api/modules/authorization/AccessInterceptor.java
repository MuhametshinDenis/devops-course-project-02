package github.devops.course.api.modules.authorization;

import github.devops.course.api.modules.sessions.SessionService;
import github.devops.course.api.modules.users.dto.UserProfileDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.net.URI;
import java.util.Set;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.util.WebUtils;

@Configuration
class AccessInterceptor implements WebMvcConfigurer, HandlerInterceptor {
    private static final Set<String> PUBLIC_ROUTES =
            Set.of("/init", "/auth/sign-up", "/auth/sign-in");
    private static final String CROSS_SITE = "cross-site";
    private final SessionService sessions;
    private final URI publicUrl;

    AccessInterceptor(SessionService sessions, @Value("${API_URL:}") String publicUrl) {
        this.sessions = sessions;
        this.publicUrl = URI.create(publicUrl);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(this)
                .addPathPatterns("/auth/**", "/init", "/me", "/products", "/products/{id}");
    }

    @Override
    public boolean preHandle(
            HttpServletRequest request, HttpServletResponse response, Object handler) {
        boolean write = !"GET".equals(request.getMethod()) && !"HEAD".equals(request.getMethod());
        if (write && !allowedOrigin(request)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return false;
        }
        if (PUBLIC_ROUTES.contains(request.getServletPath())) {
            return true;
        }

        var cookie = WebUtils.getCookie(request, SessionService.COOKIE);
        UserProfileDto profile = sessions.require(cookie == null ? null : cookie.getValue());
        response.setHeader("Cache-Control", "no-store");
        if (handler instanceof HandlerMethod method
                && method.hasMethodAnnotation(AdminOnly.class)
                && !"ADMIN".equals(profile.role())) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return false;
        }
        request.setAttribute("profile", profile);
        return true;
    }

    private boolean allowedOrigin(HttpServletRequest request) {
        if (CROSS_SITE.equals(request.getHeader("Sec-Fetch-Site"))) {
            return false;
        }
        String source = request.getHeader("Origin");
        if (source == null) {
            source = request.getHeader("Referer");
        }
        if (source == null) {
            return true;
        }
        try {
            URI origin = URI.create(source);
            return sameOrigin(origin, URI.create(request.getRequestURL().toString()))
                    || sameOrigin(origin, publicUrl);
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }

    private boolean sameOrigin(URI origin, URI target) {
        return origin.getHost() != null
                && origin.getHost().equalsIgnoreCase(target.getHost())
                && target.getScheme().equalsIgnoreCase(origin.getScheme())
                && port(origin) == port(target);
    }

    private int port(URI uri) {
        if (uri.getPort() != -1) {
            return uri.getPort();
        }
        return "https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80;
    }
}
