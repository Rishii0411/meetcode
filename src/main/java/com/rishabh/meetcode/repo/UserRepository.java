package com.rishabh.meetcode.repo;

import com.rishabh.meetcode.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);


    interface Standing {
        String getUsername();
        long getSolved();
        long getPlace();
        double getAcceptance();
    }

    @org.springframework.data.jpa.repository.Query(value = """
            WITH scores AS (
                SELECT u.username,
                       COUNT(DISTINCT s.problem_id) FILTER (WHERE s.verdict = 'Accepted') AS solved,
                       COALESCE(ROUND(100.0 * COUNT(*) FILTER (WHERE s.verdict = 'Accepted')
                                / NULLIF(COUNT(s.id), 0), 1), 0) AS acceptance
                FROM users u
                LEFT JOIN submission s ON s.user_id = u.id
                WHERE u.role = 'USER'
                GROUP BY u.id, u.username
            )
            SELECT username, solved, acceptance, RANK() OVER (ORDER BY solved DESC) AS place
            FROM scores
            ORDER BY place, username
            """, nativeQuery = true)
    java.util.List<Standing> leaderboard();
}
