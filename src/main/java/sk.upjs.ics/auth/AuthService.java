package sk.upjs.ics.auth;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import sk.upjs.ics.DaoFactory;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserDao;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao = DaoFactory.INSTANCE.getUserDao();
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public Optional<User> authenticate(String email, String password) {
        if (email == null || password == null || email.isBlank() || password.isEmpty()) {
            return Optional.empty();
        }

        Optional<User> user = userDao.findByEmail(email.trim());
        if (user.isEmpty() || user.get().role() == User.Role.CUSTOMER) {
            return Optional.empty();
        }

        Optional<String> hash = userDao.findPasswordHashByEmail(email.trim());
        if (hash.isEmpty() || !passwordEncoder.matches(password, hash.get())) {
            return Optional.empty();
        }
        return user;
    }

    public boolean isInitialAdminSetupAvailable() {
        return !userDao.hasAdminWithPassword();
    }

    public void setInitialAdminPassword(String email, String password) {
        if (userDao.hasAdminWithPassword()) {
            throw new IllegalStateException("Initial administrator account is already configured.");
        }
        User admin = userDao.findByEmail(email.trim())
                .filter(u -> u.role() == User.Role.ADMIN)
                .orElseThrow(() -> new IllegalArgumentException("Administrator account was not found."));
        validatePassword(password);
        userDao.updatePasswordHash(admin.id(), passwordEncoder.encode(password));
    }

    public void createEmployee(String firstName, String lastName, String phone, String email, String password) {
        if (!Session.isAdmin()) {
            throw new SecurityException("Only an administrator can create employee accounts.");
        }
        if (userDao.findByEmail(email.trim()).isPresent()) {
            throw new IllegalArgumentException("A user with this email already exists.");
        }
        validatePassword(password);
        User employee = userDao.save(new User(
                null, firstName.trim(), lastName.trim(), phone.trim(), email.trim(), User.Role.EMPLOYEE
        ));
        userDao.updatePasswordHash(employee.id(), passwordEncoder.encode(password));
    }

    private void validatePassword(String password) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException("Password must contain at least 8 characters.");
        }
    }
}
