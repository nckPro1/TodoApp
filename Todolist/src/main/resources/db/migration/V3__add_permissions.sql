-- V3__add_permissions.sql

CREATE TABLE permissions (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             name VARCHAR(100) NOT NULL UNIQUE,
                             description VARCHAR(255)
);

CREATE TABLE role_permissions (
                                  role_id BIGINT NOT NULL,
                                  permission_id BIGINT NOT NULL,
                                  PRIMARY KEY (role_id, permission_id),
                                  FOREIGN KEY (role_id) REFERENCES roles(id) ON DELETE CASCADE,
                                  FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE
);

CREATE INDEX idx_role_permissions_role_id ON role_permissions(role_id);
CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);

-- Seed permissions
INSERT INTO permissions (name, description) VALUES
                                                ('MANAGE_COMPANY_USERS', 'Admin quản lý staff/marketer'),
                                                ('MANAGE_CUSTOMER_USERS', 'Admin quản lý customer (basic/pro)'),
                                                ('VIEW_CUSTOMERS', 'Staff xem danh sách customer'),
                                                ('MANAGE_SUBSCRIPTIONS', 'Staff quản lý gói Pro cho customer'),
                                                ('MANAGE_MARKETING', 'Marketer quản lý quảng cáo'),
                                                ('ACCESS_USER_BASIC', 'Customer Basic sử dụng tính năng cơ bản'),
                                                ('ACCESS_USER_PRO', 'Customer Pro sử dụng tính năng nâng cao');

-- Gán cho ADMIN
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         JOIN permissions p
              ON p.name IN ('MANAGE_COMPANY_USERS','MANAGE_CUSTOMER_USERS')
WHERE r.name = 'ADMIN';

-- Gán cho STAFF
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         JOIN permissions p
              ON p.name IN ('VIEW_CUSTOMERS','MANAGE_SUBSCRIPTIONS')
WHERE r.name = 'STAFF';

-- Gán cho MARKETER
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         JOIN permissions p
              ON p.name = 'MANAGE_MARKETING'
WHERE r.name = 'MARKETER';

-- Gán cho USER_BASIC
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         JOIN permissions p
              ON p.name = 'ACCESS_USER_BASIC'
WHERE r.name = 'USER_BASIC';

-- Gán cho USER_PRO
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r
         JOIN permissions p
              ON p.name = 'ACCESS_USER_PRO'
WHERE r.name = 'USER_PRO';
