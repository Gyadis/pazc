
package sk.upjs.ics.devices;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserDao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MysqlDeviceDao implements DeviceDao {

    private final JdbcTemplate jdbcTemplate;
    private final UserDao userDao;
    private final RowMapper<Device> deviceRowMapper;

    public MysqlDeviceDao(JdbcTemplate jdbcTemplate, UserDao userDao) {
        this.jdbcTemplate = jdbcTemplate;
        this.userDao = userDao;

        this.deviceRowMapper = (rs, rowNum) -> {
            Long userId = rs.getLong("userId");

            User user = this.userDao.findById(userId)
                    .orElseThrow(() -> new IllegalStateException(
                            "User not found: " + userId
                    ));

            return new Device(
                    rs.getLong("id"),
                    user,
                    Device.DeviceType.valueOf(rs.getString("deviceType")),
                    rs.getString("manufacturer"),
                    rs.getString("model"),
                    rs.getString("serialNumber"),
                    rs.getString("description")
            );
        };
    }

    @Override
    public List<Device> findAll() {
        String sql = "SELECT * FROM Device";

        return jdbcTemplate.query(sql, deviceRowMapper);
    }

    @Override
    public Optional<Device> findById(Long id) {
        String sql = "SELECT * FROM Device WHERE id = ?";

        List<Device> devices = jdbcTemplate.query(
                sql, deviceRowMapper, id
        );

        return devices.stream().findFirst();
    }

    @Override
    public Device save(Device device) {
        if (device.id() == null) {
            String sql = """
                    INSERT INTO Device
                    (userId, deviceType, manufacturer, model, serialNumber, description)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS
                );

                ps.setLong(1, device.user().id());
                ps.setString(2, device.deviceType().name());
                ps.setString(3, device.manufacturer());
                ps.setString(4, device.model());
                ps.setString(5, device.serialNumber());
                ps.setString(6, device.description());

                return ps;
            }, keyHolder);

            long newId = Objects.requireNonNull(
                    keyHolder.getKey()
            ).longValue();

            return new Device(
                    newId,
                    device.user(),
                    device.deviceType(),
                    device.manufacturer(),
                    device.model(),
                    device.serialNumber(),
                    device.description()
            );

        } else {
            String sql = """
                    UPDATE Device
                    SET userId = ?, deviceType = ?, manufacturer = ?,
                        model = ?, serialNumber = ?, description = ?
                    WHERE id = ?
                    """;

            jdbcTemplate.update(
                    sql,
                    device.user().id(),
                    device.deviceType().name(),
                    device.manufacturer(),
                    device.model(),
                    device.serialNumber(),
                    device.description(),
                    device.id()
            );

            return device;
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Device WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
