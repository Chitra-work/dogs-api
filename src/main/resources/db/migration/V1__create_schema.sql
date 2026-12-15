CREATE TABLE supplier(id UUID PRIMARY KEY, name VARCHAR(255) NOT NULL, deleted_at TIMESTAMP);

CREATE TABLE dog_status(id UUID PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE, deleted_at TIMESTAMP);

CREATE TABLE leaving_reason(id UUID PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE, deleted_at TIMESTAMP);

CREATE TABLE kennelling_characteristic(id UUID PRIMARY KEY, description VARCHAR(255) NOT NULL UNIQUE, deleted_at TIMESTAMP);

CREATE TABLE dog (
        id UUID PRIMARY KEY,
        name VARCHAR(255) NOT NULL,
        breed VARCHAR(255) NOT NULL,
        supplier_id UUID NOT NULL REFERENCES supplier (id),
        badge_id VARCHAR(50) NOT NULL UNIQUE,
        gender VARCHAR(20) NOT NULL,
        birth_date DATE NOT NULL,
        date_acquired DATE NOT NULL,
        status_id UUID NOT NULL REFERENCES dog_status (id),
        leaving_date DATE,
        leaving_reason_id UUID REFERENCES leaving_reason (id),
        kennelling_characteristic UUID REFERENCES kennelling_characteristic (id),
        deleted_at TIMESTAMP
        );