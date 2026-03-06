CREATE TABLE category
(
    id   UUID         NOT NULL,
    name VARCHAR(255) NOT NULL,
    CONSTRAINT pk_category PRIMARY KEY (id),
    CONSTRAINT uq_category_name UNIQUE (name)
);

CREATE TABLE product
(
    id          UUID           NOT NULL,
    name        VARCHAR(255)   NOT NULL,
    category_id UUID           NOT NULL,
    price       NUMERIC(19, 4) NOT NULL CHECK (price >= 0),
    CONSTRAINT pk_product PRIMARY KEY (id),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category (id)
);

CREATE TABLE product_attribute
(
    product_id UUID         NOT NULL,
    name       VARCHAR(255) NOT NULL,
    value      VARCHAR(255) NOT NULL,
    CONSTRAINT pk_product_attribute PRIMARY KEY (product_id, name),
    CONSTRAINT fk_product_attribute_product FOREIGN KEY (product_id) REFERENCES product (id) ON DELETE CASCADE
);
