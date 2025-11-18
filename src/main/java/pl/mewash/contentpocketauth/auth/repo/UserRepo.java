package pl.mewash.contentpocketauth.auth.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.mewash.contentpocketauth.auth.model.User;

import java.util.Optional;

public interface UserRepo extends JpaRepository<User, String> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
}
