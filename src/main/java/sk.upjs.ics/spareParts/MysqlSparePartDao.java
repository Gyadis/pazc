
package sk.upjs.ics.spareParts;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MysqlSparePartDao implements SparePartDao {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<SparePart> sparePartRowMapper = (rs, rowNum) ->
            new SparePart(
                    rs.getLong("id"),
                    rs.getString("name"),
                    rs.getString("manufacturer"),
                    rs.getString("category"),
                    rs.getInt("quantity"),
                    rs.getBigDecimal("purchasePrice"),
                    rs.getBigDecimal("sellingPrice")
            );

    public MysqlSparePartDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<SparePart> findAll() {
        String sql = "SELECT * FROM SparePart";

        return jdbcTemplate.query(sql, sparePartRowMapper);
    }

    @Override
    public Optional<SparePart> findById(Long id) {
        String sql = "SELECT * FROM SparePart WHERE id = ?";

        List<SparePart> spareParts = jdbcTemplate.query(
                sql, sparePartRowMapper, id
        );

        return spareParts.stream().findFirst();
    }

    @Override
    public SparePart save(SparePart sparePart) {
        if (sparePart.id() == null) {
            String sql = """
                    INSERT INTO SparePart
                    (name, manufacturer, category, quantity,
                     purchasePrice, sellingPrice)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """;

            KeyHolder keyHolder = new GeneratedKeyHolder();

            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS
                );

                ps.setString(1, sparePart.name());
                ps.setString(2, sparePart.manufacturer());
                ps.setString(3, sparePart.category());
                ps.setInt(4, sparePart.quantity());
                ps.setBigDecimal(5, sparePart.purchasePrice());
                ps.setBigDecimal(6, sparePart.sellingPrice());

                return ps;
            }, keyHolder);

            long newId = Objects.requireNonNull(
                    keyHolder.getKey()
            ).longValue();

            return new SparePart(
                    newId,
                    sparePart.name(),
                    sparePart.manufacturer(),
                    sparePart.category(),
                    sparePart.quantity(),
                    sparePart.purchasePrice(),
                    sparePart.sellingPrice()
            );

        } else {
            String sql = """
                    UPDATE SparePart
                    SET name = ?, manufacturer = ?, category = ?,
                        quantity = ?, purchasePrice = ?, sellingPrice = ?
                    WHERE id = ?
                    """;

            jdbcTemplate.update(
                    sql,
                    sparePart.name(),
                    sparePart.manufacturer(),
                    sparePart.category(),
                    sparePart.quantity(),
                    sparePart.purchasePrice(),
                    sparePart.sellingPrice(),
                    sparePart.id()
            );

            return sparePart;
        }
    }

    @Override
    public void deleteById(Long id) {
        String sql = "DELETE FROM SparePart WHERE id = ?";

        jdbcTemplate.update(sql, id);
    }
}
