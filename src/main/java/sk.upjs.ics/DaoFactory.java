package sk.upjs.ics;

import com.mysql.cj.jdbc.MysqlDataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import sk.upjs.ics.users.MysqlUserDao;
import sk.upjs.ics.users.UserDao;

public enum DaoFactory {
    INSTANCE;

    private JdbcTemplate jdbcTemplate;
    private UserDao userDao;

    public JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            MysqlDataSource dataSource = new MysqlDataSource();
            dataSource.setUrl("jdbc:mysql://localhost:3307/TechFix?serverTimezone=UTC");
            dataSource.setUser("techfix");
            dataSource.setPassword("password");
            jdbcTemplate = new JdbcTemplate(dataSource);
        }
        return jdbcTemplate;
    }

    public UserDao getUserDao() {
        if (userDao == null) {
            userDao = new MysqlUserDao(getJdbcTemplate());
        }
        return userDao;
    }
}