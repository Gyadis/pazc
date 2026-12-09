package sk.upjs.ics.users;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MysqlUserDao implements UserDao {

    private final JdbcTemplate jdbcTemplate;

    public MysqlUserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> new User(
            rs.getLong("id"),
            rs.getString("firstName"),
            rs.getString("lastName"),
            rs.getString("phone"),
            rs.getString("email"),
            User.Role.valueOf(rs.getString("role"))
    );

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, firstName, lastName, phone, email, role FROM User";
        return jdbcTemplate.query(sql, userRowMapper);
    }

    @Override
    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM User WHERE id = ?";
        List<User> users = jdbcTemplate.query(sql, userRowMapper, id);
        return users.stream().findFirst();
    }

    @Override
    public User save(User user) {
        if (user.id() == null) {
            String sql = "INSERT INTO User (firstName, lastName, phone, email, role) VALUES (?, ?, ?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, user.firstName());
                ps.setString(2, user.lastName());
                ps.setString(3, user.phone());
                ps.setString(4, user.email());
                ps.setString(5, user.role().name());
                return ps;
            }, keyHolder);

            long newId = Objects.requireNonNull(keyHolder.getKey()).longValue();
            return new User(newId, user.firstName(), user.lastName(), user.phone(), user.email(), user.role());
        } else {
            String sql = "UPDATE User SET firstName = ?, lastName = ?, phone = ?, email = ?, role = ? WHERE id = ?";
            jdbcTemplate.update(sql,
                    user.firstName(),
                    user.lastName(),
                    user.phone(),
                    user.email(),
                    user.role().name(),
                    user.id()
            );
            return user;
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM User WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }
}
