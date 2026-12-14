DROP DATABASE IF EXISTS TechFix;
CREATE DATABASE TechFix;
USE TechFix;

-- zakaznici, zamestnanci a administrator
CREATE TABLE User
(
    id          INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    firstName   VARCHAR(30) NOT NULL,
    lastName    VARCHAR(30) NOT NULL,
    phone       VARCHAR(20) NOT NULL,
    email       VARCHAR(60) UNIQUE,
    passwordHash VARCHAR(255) NULL,
    role        VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'EMPLOYEE', 'ADMIN'))
);

-- zariadenia zakaznikov
CREATE TABLE Device
(
    id              INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    userId          INT NOT NULL,
    deviceType      VARCHAR(30) NOT NULL,
    manufacturer    VARCHAR(30) NOT NULL,
    model           VARCHAR(50) NOT NULL,
    serialNumber    VARCHAR(50),
    description     TEXT,
    FOREIGN KEY (userId) REFERENCES User(id)
);

-- servisne poziadavky
CREATE TABLE ServiceRequest
(
    id                  INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    customerId          INT NOT NULL,
    employeeId          INT,
    deviceId            INT NOT NULL,
    title               VARCHAR(100) NOT NULL,
    problemDescription  TEXT NOT NULL,
    diagnosis           TEXT,
    status              VARCHAR(25) NOT NULL
                        CHECK (status IN ('RECEIVED', 'DIAGNOSIS', 'WAITING_FOR_PARTS',
                                          'IN_PROGRESS', 'COMPLETED', 'READY_FOR_PICKUP',
                                          'DELIVERED', 'CANCELLED')),
    priority            VARCHAR(15) NOT NULL
                        CHECK (priority IN ('LOW', 'NORMAL', 'HIGH', 'URGENT')),
    createdAt           DATETIME NOT NULL,
    completedAt         DATETIME,
    price          DECIMAL(8,2) CHECK (price >= 0),
    FOREIGN KEY (customerId) REFERENCES User(id),
    FOREIGN KEY (employeeId) REFERENCES User(id),
    FOREIGN KEY (deviceId) REFERENCES Device(id)
);

-- sklad nahradnych dielov
CREATE TABLE SparePart
(
    id              INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name            VARCHAR(80) NOT NULL,
    manufacturer    VARCHAR(50),
    category        VARCHAR(40),
    quantity        INT NOT NULL CHECK (quantity >= 0),
    purchasePrice   DECIMAL(8,2) NOT NULL CHECK (purchasePrice >= 0),
    sellingPrice    DECIMAL(8,2) NOT NULL CHECK (sellingPrice >= 0)
);

-- prepojenie servisnych poziadaviek a nahradnych dielov
CREATE TABLE RequestPart
(
    id              INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    requestId       INT NOT NULL,
    sparePartId     INT NOT NULL,
    quantity        INT NOT NULL CHECK (quantity > 0),
    unitPrice       DECIMAL(8,2) NOT NULL CHECK (unitPrice >= 0),
    FOREIGN KEY (requestId) REFERENCES ServiceRequest(id),
    FOREIGN KEY (sparePartId) REFERENCES SparePart(id)
);

-- platby za servisne poziadavky
CREATE TABLE Payment
(
    id              INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    requestId       INT NOT NULL,
    amount          DECIMAL(8,2) NOT NULL CHECK (amount > 0),
    paymentMethod   VARCHAR(15) NOT NULL
                    CHECK (paymentMethod IN ('CASH', 'CARD', 'TRANSFER')),
    paymentDate     DATETIME NOT NULL,
    FOREIGN KEY (requestId) REFERENCES ServiceRequest(id)
);


-- ========================== TEST INSERTS ==========================

INSERT INTO User (id, firstName, lastName, phone, email, role) VALUES
                                                                   (1, 'Jan', 'Novak', '+421901111222', 'jan.novak@email.sk', 'CUSTOMER'),
                                                                   (2, 'Maria', 'Kovacova', '+421902333444', 'maria.kovacova@email.sk', 'CUSTOMER'),
                                                                   (3, 'Peter', 'Horvath', '+421903555666', 'peter.tech@techfix.sk', 'EMPLOYEE'),
                                                                   (4, 'Admin', 'System', '+421900000000', 'admin@techfix.sk', 'ADMIN');

INSERT INTO Device (id, userId, deviceType, manufacturer, model, serialNumber, description) VALUES
                                                                                                (1, 1, 'LAPTOP', 'Lenovo', 'ThinkPad T480', 'SN-LEN-98765', 'Black laptop, slightly scratched lid'),
                                                                                                (2, 1, 'SMARTPHONE', 'Apple', 'iPhone 13', 'SN-APL-12345', 'Blue, cracked back glass'),
                                                                                                (3, 2, 'DESKTOP', 'Custom', 'Gaming PC RTX3060', 'SN-PC-55443', 'Overheats overtime');

INSERT INTO SparePart (id, name, manufacturer, category, quantity, purchasePrice, sellingPrice) VALUES
                                                                                                    (1, 'Battery L17M3P71', 'Lenovo', 'Battery', 5, 35, 60),
                                                                                                    (2, 'OLED Display iPhone 13', 'Apple OEM', 'Display', 3, 90, 140),
                                                                                                    (3, 'Thermal paste Arctic MX-4', 'Arctic', 'Cooling', 15, 5, 12),
                                                                                                    (4, 'NVMe SSD 1TB', 'Samsung', 'Storage', 8, 55, 85);

INSERT INTO ServiceRequest (id, customerId, employeeId, deviceId, title, problemDescription, diagnosis, status, priority, createdAt, completedAt, price) VALUES
    (1, 1, 3, 1, 'Battery change', 'Laptop only lasted 10 min. without charging', 'Battery only has 18% of its capacity. Needs replacement', 'COMPLETED', 'NORMAL', '2026-12-01 09:30:00', '2026-12-02 14:15:00', 80);

INSERT INTO ServiceRequest (id, customerId, employeeId, deviceId, title, problemDescription, diagnosis, status, priority, createdAt, completedAt, price) VALUES
    (2, 2, 3, 3, 'Cleaning and paste change', 'PC turns off while running games', 'Cooler clogged with dust, dry thermal paste', 'IN_PROGRESS', 'HIGH', '2026-12-10 11:00:00', NULL, 35);

INSERT INTO ServiceRequest (id, customerId, employeeId, deviceId, title, problemDescription, diagnosis, status, priority, createdAt, completedAt, price) VALUES
    (3, 1, NULL, 2, 'Display change', 'Touchscreen does not work after the fall', NULL, 'RECEIVED', 'URGENT', '2026-12-11 15:20:00', NULL, 0);

INSERT INTO RequestPart (id, requestId, sparePartId, quantity, unitPrice) VALUES
                                                                              (1, 1, 1, 1, 60),
                                                                              (2, 2, 3, 1, 12);

INSERT INTO Payment (id, requestId, amount, paymentMethod, paymentDate) VALUES
    (1, 1, 80, 'CARD', '2026-12-02 15:00:00');