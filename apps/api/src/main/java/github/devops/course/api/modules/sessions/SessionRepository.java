package github.devops.course.api.modules.sessions;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class SessionRepository {
    private final JdbcClient db;

    SessionRepository(JdbcClient db) {
        this.db = db;
    }

    void insert(byte[] hash, UUID userId, Duration lifetime) {
        db.sql("DELETE FROM sessions WHERE expires_at <= now()").update();
        db.sql(
                        """
                        INSERT INTO sessions (token_hash, user_id, expires_at)
                        VALUES (?, ?, now() + ? * interval '1 second')
                        """)
                .params(hash, userId, lifetime.toSeconds())
                .update();
    }

    Optional<UUID> findActiveUser(byte[] hash) {
        return db.sql("SELECT user_id FROM sessions WHERE token_hash = ? AND expires_at > now()")
                .param(hash)
                .query(UUID.class)
                .optional();
    }

    void delete(byte[] hash) {
        db.sql("DELETE FROM sessions WHERE token_hash = ?").param(hash).update();
    }
}
