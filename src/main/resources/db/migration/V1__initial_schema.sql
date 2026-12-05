CREATE TABLE IF NOT EXISTS roles
(
    id          BINARY(16)   NOT NULL PRIMARY KEY,
    name        VARCHAR(50)  NOT NULL UNIQUE,
    description VARCHAR(255) NULL,
    created_at  TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by  BINARY(16)   NOT NULL,
    updated_at  TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by  BINARY(16)   NULL,
    deleted_at  TIMESTAMP(3) NULL,
    deleted_by  BINARY(16)   NULL
);

CREATE TABLE IF NOT EXISTS users
(
    id         BINARY(16)   NOT NULL PRIMARY KEY,
    role_id    BINARY(16)   NOT NULL,
    username   VARCHAR(100) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    first_name VARCHAR(100) NULL,
    last_name  VARCHAR(100) NULL,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by BINARY(16)   NOT NULL,
    updated_at TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by BINARY(16)   NULL,
    deleted_at TIMESTAMP(3) NULL,
    deleted_by BINARY(16)   NULL,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles (id)
);

CREATE TABLE IF NOT EXISTS refresh_tokens
(
    id         BINARY(16)   NOT NULL PRIMARY KEY,
    user_id    BINARY(16)   NOT NULL,
    token      VARCHAR(255) NOT NULL UNIQUE,
    expires_at TIMESTAMP(3) NOT NULL,
    revoked    BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by BINARY(16)   NOT NULL,
    updated_at TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by BINARY(16)   NULL,
    deleted_at TIMESTAMP(3) NULL,
    deleted_by BINARY(16)   NULL,
    CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS categories
(
    id          BINARY(16)   NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at  TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by  BINARY(16)   NOT NULL,
    updated_at  TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by  BINARY(16)   NULL,
    deleted_at  TIMESTAMP(3) NULL,
    deleted_by  BINARY(16)   NULL
);

CREATE TABLE IF NOT EXISTS brands
(
    id          BINARY(16)   NOT NULL PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    created_at  TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by  BINARY(16)   NOT NULL,
    updated_at  TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by  BINARY(16)   NULL,
    deleted_at  TIMESTAMP(3) NULL,
    deleted_by  BINARY(16)   NULL
);

CREATE TABLE IF NOT EXISTS suppliers
(
    id           BINARY(16)   NOT NULL PRIMARY KEY,
    name         VARCHAR(150) NOT NULL,
    contact_name VARCHAR(100),
    email        VARCHAR(100),
    phone        VARCHAR(30),
    address      VARCHAR(255),
    created_at   TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by   BINARY(16)   NOT NULL,
    updated_at   TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by   BINARY(16)   NULL,
    deleted_at   TIMESTAMP(3) NULL,
    deleted_by   BINARY(16)   NULL
);

CREATE TABLE IF NOT EXISTS warehouses
(
    id         BINARY(16)   NOT NULL PRIMARY KEY,
    code       VARCHAR(30)  NOT NULL UNIQUE,
    name       VARCHAR(100) NOT NULL,
    address    VARCHAR(255) NULL,
    is_active  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by BINARY(16)   NOT NULL,
    updated_at TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by BINARY(16)   NULL,
    deleted_at TIMESTAMP(3) NULL,
    deleted_by BINARY(16)   NULL
);

CREATE TABLE IF NOT EXISTS products
(
    id          BINARY(16)     NOT NULL PRIMARY KEY,
    category_id BINARY(16)     NULL,
    brand_id    BINARY(16)     NULL,
    sku         VARCHAR(50)    NOT NULL UNIQUE,
    name        VARCHAR(255)   NOT NULL,
    description TEXT,
    price       DECIMAL(10, 2) NOT NULL,
    stock       INT            NOT NULL DEFAULT 0,
    min_stock   INT            NOT NULL DEFAULT 5,
    created_at  TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by  BINARY(16)     NOT NULL,
    updated_at  TIMESTAMP(3)   NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by  BINARY(16)     NULL,
    deleted_at  TIMESTAMP(3)   NULL,
    deleted_by  BINARY(16)     NULL,
    CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
    CONSTRAINT fk_products_brand FOREIGN KEY (brand_id) REFERENCES brands (id)
);

CREATE TABLE IF NOT EXISTS inventory_movements
(
    id               BINARY(16)   NOT NULL PRIMARY KEY,
    supplier_id      BINARY(16)   NULL,
    warehouse_id     BINARY(16)   NOT NULL,
    user_id          BINARY(16)   NOT NULL,
    movement_type    VARCHAR(20)  NOT NULL,
    document_number  VARCHAR(100) NULL,
    movement_date    TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    reason           VARCHAR(255) NULL,
    notes            TEXT         NULL,
    created_at       TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by       BINARY(16)   NOT NULL,
    updated_at       TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by       BINARY(16)   NULL,
    deleted_at       TIMESTAMP(3) NULL,
    deleted_by       BINARY(16)   NULL,
    CONSTRAINT fk_movements_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers (id),
    CONSTRAINT fk_movements_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (id),
    CONSTRAINT fk_movements_user FOREIGN KEY (user_id) REFERENCES users (id)
);

CREATE TABLE IF NOT EXISTS stock_movements
(
    id                    BINARY(16)     NOT NULL PRIMARY KEY,
    inventory_movement_id BINARY(16)     NOT NULL,
    product_id            BINARY(16)     NOT NULL,
    warehouse_id          BINARY(16)     NOT NULL,
    quantity              INT            NOT NULL,
    previous_stock        INT            NOT NULL,
    new_stock             INT            NOT NULL,
    unit_price            DECIMAL(10, 2) NULL,
    created_at            TIMESTAMP(3)   NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by            BINARY(16)     NOT NULL,
    updated_at            TIMESTAMP(3)   NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by            BINARY(16)     NULL,
    deleted_at            TIMESTAMP(3)   NULL,
    deleted_by            BINARY(16)     NULL,
    CONSTRAINT fk_stock_movements_inventory_movement FOREIGN KEY (inventory_movement_id) REFERENCES inventory_movements (id),
    CONSTRAINT fk_stock_movements_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_stock_movements_warehouse FOREIGN KEY (warehouse_id) REFERENCES warehouses (id)
);

CREATE TABLE IF NOT EXISTS alerts
(
    id                 BINARY(16)   NOT NULL PRIMARY KEY,
    product_id         BINARY(16)   NOT NULL,
    stock_recorded     INT          NOT NULL,
    min_stock_snapshot INT          NOT NULL,
    status             VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    created_at         TIMESTAMP(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    created_by         BINARY(16)   NOT NULL,
    updated_at         TIMESTAMP(3) NULL ON UPDATE CURRENT_TIMESTAMP(3),
    updated_by         BINARY(16)   NULL,
    deleted_at         TIMESTAMP(3) NULL,
    deleted_by         BINARY(16)   NULL,
    CONSTRAINT fk_alerts_product FOREIGN KEY (product_id) REFERENCES products (id)
);

CREATE INDEX idx_roles_name ON roles (name);
CREATE INDEX idx_roles_deleted_at ON roles (deleted_at);
CREATE INDEX idx_users_role ON users (role_id);
CREATE INDEX idx_users_username ON users (username);
CREATE INDEX idx_users_deleted_at ON users (deleted_at);
CREATE INDEX idx_refresh_tokens_token ON refresh_tokens (token);
CREATE INDEX idx_refresh_tokens_user ON refresh_tokens (user_id);
CREATE INDEX idx_refresh_tokens_deleted_at ON refresh_tokens (deleted_at);
CREATE INDEX idx_categories_deleted_at ON categories (deleted_at);
CREATE INDEX idx_brands_name ON brands (name);
CREATE INDEX idx_brands_deleted_at ON brands (deleted_at);
CREATE INDEX idx_suppliers_deleted_at ON suppliers (deleted_at);
CREATE INDEX idx_warehouses_code ON warehouses (code);
CREATE INDEX idx_warehouses_deleted_at ON warehouses (deleted_at);
CREATE INDEX idx_products_category ON products (category_id);
CREATE INDEX idx_products_brand ON products (brand_id);
CREATE INDEX idx_products_deleted_at ON products (deleted_at);
CREATE INDEX idx_products_stock ON products (stock);
CREATE INDEX idx_movements_supplier ON inventory_movements (supplier_id);
CREATE INDEX idx_movements_warehouse ON inventory_movements (warehouse_id);
CREATE INDEX idx_movements_user ON inventory_movements (user_id);
CREATE INDEX idx_movements_type ON inventory_movements (movement_type);
CREATE INDEX idx_movements_date ON inventory_movements (movement_date);
CREATE INDEX idx_movements_created_at ON inventory_movements (created_at);
CREATE INDEX idx_movements_deleted_at ON inventory_movements (deleted_at);
CREATE INDEX idx_stock_movements_inventory_movement ON stock_movements (inventory_movement_id);
CREATE INDEX idx_stock_movements_product ON stock_movements (product_id);
CREATE INDEX idx_stock_movements_warehouse ON stock_movements (warehouse_id);
CREATE INDEX idx_stock_movements_deleted_at ON stock_movements (deleted_at);
CREATE INDEX idx_alerts_product_id ON alerts (product_id);
CREATE INDEX idx_alerts_status ON alerts (status);
CREATE INDEX idx_alerts_deleted_at ON alerts (deleted_at);
