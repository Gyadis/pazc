
package sk.upjs.ics;

import com.mysql.cj.jdbc.MysqlDataSource;
import org.springframework.jdbc.core.JdbcTemplate;

import sk.upjs.ics.users.MysqlUserDao;
import sk.upjs.ics.users.UserDao;

import sk.upjs.ics.devices.MysqlDeviceDao;
import sk.upjs.ics.devices.DeviceDao;

import sk.upjs.ics.serviceRequests.MysqlServiceRequestDao;
import sk.upjs.ics.serviceRequests.ServiceRequestDao;

import sk.upjs.ics.spareParts.MysqlSparePartDao;
import sk.upjs.ics.spareParts.SparePartDao;

import sk.upjs.ics.requestParts.MysqlRequestPartDao;
import sk.upjs.ics.requestParts.RequestPartDao;

import sk.upjs.ics.payments.MysqlPaymentDao;
import sk.upjs.ics.payments.PaymentDao;

public enum DaoFactory {
    INSTANCE;

    private JdbcTemplate jdbcTemplate;

    private UserDao userDao;
    private DeviceDao deviceDao;
    private ServiceRequestDao serviceRequestDao;
    private SparePartDao sparePartDao;
    private RequestPartDao requestPartDao;
    private PaymentDao paymentDao;

    public JdbcTemplate getJdbcTemplate() {
        if (jdbcTemplate == null) {
            MysqlDataSource dataSource = new MysqlDataSource();

            dataSource.setUrl(
                    "jdbc:mysql://localhost:3307/TechFix?serverTimezone=UTC"
            );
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

    public DeviceDao getDeviceDao() {
        if (deviceDao == null) {
            deviceDao = new MysqlDeviceDao(
                    getJdbcTemplate(),
                    getUserDao()
            );
        }

        return deviceDao;
    }

    public ServiceRequestDao getServiceRequestDao() {
        if (serviceRequestDao == null) {
            serviceRequestDao = new MysqlServiceRequestDao(
                    getJdbcTemplate(),
                    getUserDao(),
                    getDeviceDao()
            );
        }

        return serviceRequestDao;
    }

    public SparePartDao getSparePartDao() {
        if (sparePartDao == null) {
            sparePartDao = new MysqlSparePartDao(getJdbcTemplate());
        }

        return sparePartDao;
    }

    public RequestPartDao getRequestPartDao() {
        if (requestPartDao == null) {
            requestPartDao = new MysqlRequestPartDao(
                    getJdbcTemplate(),
                    getServiceRequestDao(),
                    getSparePartDao()
            );
        }

        return requestPartDao;
    }

    public PaymentDao getPaymentDao() {
        if (paymentDao == null) {
            paymentDao = new MysqlPaymentDao(
                    getJdbcTemplate(),
                    getServiceRequestDao()
            );
        }

        return paymentDao;
    }
}
