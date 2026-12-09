
package sk.upjs.ics.requestParts;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import sk.upjs.ics.serviceRequests.ServiceRequest;
import sk.upjs.ics.serviceRequests.ServiceRequestDao;
import sk.upjs.ics.spareParts.SparePart;
import sk.upjs.ics.spareParts.SparePartDao;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MysqlRequestPartDao implements RequestPartDao {

    private final JdbcTemplate jdbcTemplate;
    private final ServiceRequestDao serviceRequestDao;
    private final SparePartDao sparePartDao;
    private final RowMapper<RequestPart> requestPartRowMapper;

    public MysqlRequestPartDao(
            JdbcTemplate jdbcTemplate,
            ServiceRequestDao serviceRequestDao,
            SparePartDao sparePartDao
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.serviceRequestDao = serviceRequestDao;
        this.sparePartDao = sparePartDao;

        this.requestPartRowMapper = (rs, rowNum) -> {
            Long requestId = rs.getLong("requestId");
            Long sparePartId = rs.getLong("sparePartId");

            ServiceRequest serviceRequest =
                    this.serviceRequestDao.findById(requestId)
                            .orElseThrow(() -> new IllegalStateException(
                                    "Service request not found: " + requestId
                            ));

            SparePart sparePart =
                    this.sparePartDao.findById(sparePartId)
                            .orElseThrow(() -> new IllegalStateException(
                                    "Spare part not found: " + sparePartId
                            ));

            return new RequestPart(
                    rs.getLong("id"),
                    serviceRequest,
                    sparePart,
                    rs.getInt("quantity"),
                    rs.getBigDecimal("unitPrice")
            );
        };
    }

    @Override
    public List<RequestPart> findAll() {
        String sql = "SELECT * FROM RequestPart";

        return jdbcTemplate.query(sql, requestPartRowMapper);
    }

    @Override
    public Optional<RequestPart> findById(Long id) {
        String sql = "SELECT * FROM RequestPart WHERE id = ?";

        List<RequestPart> requestParts = jdbcTemplate.query(
                sql, requestPartRowMapper, id
        );

        return requestParts.stream().findFirst();
    }

    @Override
    public RequestPart save(RequestPart requestPart) {
        if (requestPart.id() == null) {
            String sql = """
                    INSERT INTO RequestPart
                    (requestId, sparePartId, quantity, unitPrice)
                    VALUES (?, ?, ?, ?)
                    """;

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS
                );

                ps.setLong(1, requestPart.serviceRequest().id());
                ps.setLong(2, requestPart.sparePart().id());
                ps.setInt(3, requestPart.quantity());
                ps.setBigDecimal(4, requestPart.unitPrice());

                return ps;
            }, keyHolder);

            long newId = Objects.requireNonNull(
                    keyHolder.getKey()
            ).longValue();

            return new RequestPart(
                    newId,
                    requestPart.serviceRequest(),
                    requestPart.sparePart(),
                    requestPart.quantity(),
                    requestPart.unitPrice()
            );

        } else {
            String sql = """
                    UPDATE RequestPart
                    SET requestId = ?, sparePartId = ?,
                        quantity = ?, unitPrice = ?
                    WHERE id = ?
                    """;

            jdbcTemplate.update(
                    sql,
                    requestPart.serviceRequest().id(),
                    requestPart.sparePart().id(),
                    requestPart.quantity(),
                    requestPart.unitPrice(),
                    requestPart.id()
            );

            return requestPart;
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM RequestPart WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
