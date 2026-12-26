package github.devops.course.api;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
@Tag("integration")
class ApiApplicationTests {

    @Test
    void contextLoads(@Autowired Flyway flyway) {
        assertThat(flyway.info().pending()).isEmpty();
    }
}
