
package sk.upjs.ics.serviceRequests;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.upjs.ics.devices.Device;
import sk.upjs.ics.devices.DeviceDao;
import sk.upjs.ics.users.User;
import sk.upjs.ics.users.UserDao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MysqlServiceRequestDao implements ServiceRequestDao {

    private final JdbcTemplate jdbcTemplate;
    private final UserDao userDao;
    private final DeviceDao deviceDao;
    private final RowMapper<ServiceRequest> serviceRequestRowMapper;

    public MysqlServiceRequestDao(
            JdbcTemplate jdbcTemplate,
            UserDao userDao,
            DeviceDao deviceDao
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.userDao = userDao;
        this.deviceDao = deviceDao;

        this.serviceRequestRowMapper = (rs, rowNum) -> {
            Long customerId = rs.getLong("customerId");

            Long employeeId = rs.getLong("employeeId");
            boolean employeeIdIsNull = rs.wasNull();

            Long deviceId = rs.getLong("deviceId");

            User customer = this.userDao.findById(customerId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Customer not found: " + customerId
                    ));

            User employee = null;

            if (!employeeIdIsNull) {
                employee = this.userDao.findById(employeeId)
                        .orElseThrow(() -> new IllegalStateException(
                                "Employee not found: " + employeeId
                        ));
            }

            Device device = this.deviceDao.findById(deviceId)
                    .orElseThrow(() -> new IllegalStateException(
                            "Device not found: " + deviceId
                    ));

            Timestamp completedAtTimestamp = rs.getTimestamp("completedAt");

            return new ServiceRequest(
                    rs.getLong("id"),
                    customer,
                    employee,
                    device,
                    rs.getString("title"),
                    rs.getString("problemDescription"),
                    rs.getString("diagnosis"),
                    ServiceRequest.Status.valueOf(rs.getString("status")),
                    ServiceRequest.Priority.valueOf(rs.getString("priority")),
                    rs.getTimestamp("createdAt").toLocalDateTime(),
                    completedAtTimestamp == null
                            ? null
                            : completedAtTimestamp.toLocalDateTime(),
                    rs.getBigDecimal("price")
            );
        };
    }

    @Override
    public List<ServiceRequest> findAll() {
        String sql = "SELECT * FROM ServiceRequest";

        return jdbcTemplate.query(sql, serviceRequestRowMapper);
    }

    @Override
    public Optional<ServiceRequest> findById(Long id) {
        String sql = "SELECT * FROM ServiceRequest WHERE id = ?";

        List<ServiceRequest> requests = jdbcTemplate.query(
                sql, serviceRequestRowMapper, id
        );

        return requests.stream().findFirst();
    }

    @Override
    public ServiceRequest save(ServiceRequest serviceRequest) {
        if (serviceRequest.id() == null) {
            String sql = """
                    INSERT INTO ServiceRequest
                    (customerId, employeeId, deviceId, title,
                     problemDescription, diagnosis, status, priority,
                     createdAt, completedAt, price)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS
                );

                setStatementParameters(ps, serviceRequest);

                return ps;
            }, keyHolder);

            long newId = Objects.requireNonNull(
                    keyHolder.getKey()
            ).longValue();

            return new ServiceRequest(
                    newId,
                    serviceRequest.customer(),
                    serviceRequest.employee(),
                    serviceRequest.device(),
                    serviceRequest.title(),
                    serviceRequest.problemDescription(),
                    serviceRequest.diagnosis(),
                    serviceRequest.status(),
                    serviceRequest.priority(),
                    serviceRequest.createdAt(),
                    serviceRequest.completedAt(),
                    serviceRequest.price()
            );

        } else {
            String sql = """
                    UPDATE ServiceRequest
                    SET customerId = ?, employeeId = ?, deviceId = ?,
                        title = ?, problemDescription = ?, diagnosis = ?,
                        status = ?, priority = ?, createdAt = ?,
                        completedAt = ?, price = ?
                    WHERE id = ?
                    """;

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(sql);

                setStatementParameters(ps, serviceRequest);
                ps.setLong(12, serviceRequest.id());

                return ps;
            });

            return serviceRequest;
        }
    }

    private void setStatementParameters(
            PreparedStatement ps,
            ServiceRequest serviceRequest
    ) throws java.sql.SQLException {

        ps.setLong(1, serviceRequest.customer().id());

        if (serviceRequest.employee() == null) {
            ps.setNull(2, Types.BIGINT);
        } else {
            ps.setLong(2, serviceRequest.employee().id());
        }

        ps.setLong(3, serviceRequest.device().id());
        ps.setString(4, serviceRequest.title());
        ps.setString(5, serviceRequest.problemDescription());
        ps.setString(6, serviceRequest.diagnosis());
        ps.setString(7, serviceRequest.status().name());
        ps.setString(8, serviceRequest.priority().name());

        ps.setTimestamp(
                9,
                Timestamp.valueOf(serviceRequest.createdAt())
        );

        if (serviceRequest.completedAt() == null) {
            ps.setNull(10, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(
                    10,
                    Timestamp.valueOf(serviceRequest.completedAt())
            );
        }

        if (serviceRequest.price() == null) {
            ps.setNull(11, Types.DECIMAL);
        } else {
            ps.setBigDecimal(11, serviceRequest.price());
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM ServiceRequest WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
