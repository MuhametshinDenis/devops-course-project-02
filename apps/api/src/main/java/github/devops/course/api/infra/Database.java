package github.devops.course.api.infra;

import com.zaxxer.hikari.HikariDataSource;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
class Database {
    @Bean
    HikariDataSource dataSource(Environment env) {
        String url = env.getRequiredProperty("DATABASE_URL");
        // The dotenv file uses a quoted PostgreSQL URL with variable references.
        if (url.startsWith("\"") && url.endsWith("\"")) {
            url = url.substring(1, url.length() - 1);
        }
        URI uri = URI.create(url);
        if (!"postgres".equals(uri.getScheme()) && !"postgresql".equals(uri.getScheme())) {
            throw new IllegalArgumentException("Expected a PostgreSQL DATABASE_URL");
        }
        String authority = uri.getRawAuthority();
        int separator = authority.lastIndexOf('@');
        String host = authority.substring(separator + 1);
        String query = uri.getRawQuery();
        String jdbcUrl = "jdbc:postgresql://" + host + uri.getRawPath();
        if (query != null) {
            jdbcUrl += "?" + query.replaceFirst("(^|&)schema=", "$1currentSchema=");
        }

        HikariDataSource source = new HikariDataSource();
        source.setJdbcUrl(jdbcUrl);
        if (separator >= 0) {
            String[] credentials = authority.substring(0, separator).split(":", 2);
            source.setUsername(decode(credentials[0]));
            source.setPassword(credentials.length == 2 ? decode(credentials[1]) : "");
        }
        return source;
    }

    private String decode(String value) {
        return URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8);
    }
}
