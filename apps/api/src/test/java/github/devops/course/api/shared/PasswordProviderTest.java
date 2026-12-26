package github.devops.course.api.shared;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class PasswordProviderTest {
    private final PasswordProvider passwords = new PasswordProvider();

    @Test
    void samePasswordProducesDifferentHashesAndBothVerify() {
        String password = "тестовый пароль 🔑";
        String first = passwords.hash(password);
        String second = passwords.hash(password);

        assertThat(first).isNotEqualTo(second).doesNotContain(password);
        assertThat(passwords.matches(password, first)).isTrue();
        assertThat(passwords.matches(password, second)).isTrue();
        assertThat(passwords.matches(password + "!", first)).isFalse();
    }
}
