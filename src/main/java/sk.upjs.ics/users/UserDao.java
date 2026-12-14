package sk.upjs.ics.users;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    List<User> findAll();
    Optional<User> findById(Long id);
    Optional<User> findByEmail(String email);
    Optional<String> findPasswordHashByEmail(String email);
    void updatePasswordHash(Long userId, String passwordHash);
    boolean hasAdminWithPassword();
    User save(User user);
    void deleteById(Long id);
}
