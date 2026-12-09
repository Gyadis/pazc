
package sk.upjs.ics.payments;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.serviceRequests.ServiceRequestDao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MysqlPaymentDao implements PaymentDao {

    private final JdbcTemplate jdbcTemplate;
    private final ServiceRequestDao serviceRequestDao;
    private final RowMapper<Payment> paymentRowMapper;

    public MysqlPaymentDao(
            JdbcTemplate jdbcTemplate,
            ServiceRequestDao serviceRequestDao
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.serviceRequestDao = serviceRequestDao;

        this.paymentRowMapper = (rs, rowNum) -> {
            Long requestId = rs.getLong("requestId");

            ServiceRequest serviceRequest =
                    this.serviceRequestDao.findById(requestId)
                            .orElseThrow(() -> new IllegalStateException(
                                    "Service request not found: " + requestId
                            ));

            return new Payment(
                    rs.getLong("id"),
                    serviceRequest,
                    rs.getBigDecimal("amount"),
                    Payment.PaymentMethod.valueOf(
                            rs.getString("paymentMethod")
                    ),
                    rs.getTimestamp("paymentDate").toLocalDateTime()
            );
        };
    }

    @Override
    public List<Payment> findAll() {
        String sql = "SELECT * FROM Payment";

        return jdbcTemplate.query(sql, paymentRowMapper);
    }

    @Override
    public Optional<Payment> findById(Long id) {
        String sql = "SELECT * FROM Payment WHERE id = ?";

        List<Payment> payments = jdbcTemplate.query(
                sql, paymentRowMapper, id
        );

        return payments.stream().findFirst();
    }

    @Override
    public Payment save(Payment payment) {
        if (payment.id() == null) {
            String sql = """
                    INSERT INTO Payment
                    (requestId, amount, paymentMethod, paymentDate)
                    VALUES (?, ?, ?, ?)
                    """;

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS
                );

                ps.setLong(1, payment.serviceRequest().id());
                ps.setBigDecimal(2, payment.amount());
                ps.setString(3, payment.paymentMethod().name());
                ps.setTimestamp(
                        4,
                        Timestamp.valueOf(payment.paymentDate())
                );

                return ps;
            }, keyHolder);

            long newId = Objects.requireNonNull(
                    keyHolder.getKey()
            ).longValue();

            return new Payment(
                    newId,
                    payment.serviceRequest(),
                    payment.amount(),
                    payment.paymentMethod(),
                    payment.paymentDate()
            );

        } else {
            String sql = """
                    UPDATE Payment
                    SET requestId = ?, amount = ?,
                        paymentMethod = ?, paymentDate = ?
                    WHERE id = ?
                    """;

            jdbcTemplate.update(
                    sql,
                    payment.serviceRequest().id(),
                    payment.amount(),
                    payment.paymentMethod().name(),
                    Timestamp.valueOf(payment.paymentDate()),
                    payment.id()
            );

            return payment;
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM Payment WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
