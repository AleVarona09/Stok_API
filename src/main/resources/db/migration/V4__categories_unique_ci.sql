ALTER TABLE categories DROP CONSTRAINT uk_categories_name;
CREATE UNIQUE INDEX uk_categories_name ON categories (lower(name));