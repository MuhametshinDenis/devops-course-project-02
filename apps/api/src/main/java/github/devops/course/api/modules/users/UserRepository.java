package github.devops.course.api.modules.users;

import github.devops.course.api.modules.users.dto.UserProfileDto;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class UserRepository {
    private final JdbcClient db;

    UserRepository(JdbcClient db) {
        this.db = db;
    }

    boolean lockAndCheckEmpty() {
        // The lock conflicts with concurrent inserts, including public registrations.
        db.sql("LOCK TABLE users IN SHARE ROW EXCLUSIVE MODE").update();
        return !db.sql("SELECT EXISTS (SELECT 1 FROM users)").query(Boolean.class).single();
    }

    Optional<UserProfileDto> insert(String email, String hash, String role) {
        return db.sql(
                        """
                        INSERT INTO users (email, password_hash, role) VALUES (?, ?, ?)
                        ON CONFLICT (email) DO NOTHING RETURNING id, email, role
                        """)
                .params(email, hash, role)
                .query(UserProfileDto.class)
                .optional();
    }

    Optional<UserCredentials> findCredentials(String email) {
        return db.sql("SELECT id, email, role, password_hash FROM users WHERE email = ?")
                .param(email)
                .query((rs, row) ->
                        new UserCredentials(
                                new UserProfileDto(
                                        rs.getObject("id", UUID.class),
                                        rs.getString("email"),
                                        rs.getString("role")),
                                rs.getString("password_hash")))
                .optional();
    }

    Optional<UserProfileDto> findProfile(UUID id) {
        return db.sql("SELECT id, email, role FROM users WHERE id = ?")
                .param(id)
                .query(UserProfileDto.class)
                .optional();
    }
}
