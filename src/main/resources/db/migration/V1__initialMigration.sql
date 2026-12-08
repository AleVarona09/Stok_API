CREATE TABLE categories (
                            id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            name        VARCHAR(100) NOT NULL,
                            description VARCHAR(500),
                            CONSTRAINT uk_categories_name UNIQUE (name)
);

CREATE TABLE products (
                          id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                          sku         VARCHAR(50)   NOT NULL,
                          name        VARCHAR(150)  NOT NULL,
                          description VARCHAR(500),
                          price       NUMERIC(12,2) NOT NULL,
                          stock       INTEGER       NOT NULL DEFAULT 0,
                          min_stock   INTEGER       NOT NULL DEFAULT 0,
                          category_id BIGINT        NOT NULL,
                          version     BIGINT        NOT NULL DEFAULT 0,
                          CONSTRAINT uk_products_sku UNIQUE (sku),
                          CONSTRAINT fk_products_category FOREIGN KEY (category_id) REFERENCES categories (id),
                          CONSTRAINT ck_products_price CHECK (price >= 0),
                          CONSTRAINT ck_products_stock CHECK (stock >= 0),
                          CONSTRAINT ck_products_min_stock CHECK (min_stock >= 0)
);

-- Postgres no indexa las FK automáticamente
CREATE INDEX ix_products_category_id ON products (category_id);

CREATE TABLE users (
                       id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       email         VARCHAR(254) NOT NULL,
                       password_hash VARCHAR(255) NOT NULL,
                       role          VARCHAR(30)  NOT NULL,
                       enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
                       CONSTRAINT ck_users_role CHECK (role IN ('ADMIN', 'USER'))
);

-- Unicidad insensible a mayúsculas: Ale@x.com y ale@x.com son el mismo email
CREATE UNIQUE INDEX uk_users_email ON users (lower(email));