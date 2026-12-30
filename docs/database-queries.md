# StayConnect Database Queries

MySQL queries for the `stayconnect_uat` database.

**Standard:** every table name starts with `stay_`.

Every table has `active_ind`: 1 = active (the default), 0 = inactive. The delete API sets it to 0 instead of removing the row, and the list APIs return only active rows.

| Table | Entity | Purpose |
|---|---|---|
| `stay_hotel_types` | `HotelType.java` | Hotel type master |
| `stay_hotels` | `Hotel.java` | Hotel master |
| `stay_customers` | `Customer.java` | Customers |

## 1. Create the database

```sql
CREATE DATABASE IF NOT EXISTS stayconnect_uat;
USE stayconnect_uat;
```

## 2. Create the tables

Create them in this order, because `stay_hotels` refers to `stay_hotel_types`.

### stay_hotel_types

```sql
CREATE TABLE stay_hotel_types (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    type_name   VARCHAR(255) NOT NULL,
    active_ind  TINYINT      NOT NULL DEFAULT 1,
    created_at  DATETIME(6)  NOT NULL,
    updated_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_stay_hotel_types_type_name (type_name)
);
```

### stay_hotels

```sql
CREATE TABLE stay_hotels (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    hotel_name     VARCHAR(255) NOT NULL,
    hotel_type_id  BIGINT       NOT NULL,
    active_ind     TINYINT      NOT NULL DEFAULT 1,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_stay_hotels_hotel_type
        FOREIGN KEY (hotel_type_id) REFERENCES stay_hotel_types (id)
);
```

### stay_customers

```sql
CREATE TABLE stay_customers (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    first_name     VARCHAR(255) NOT NULL,
    last_name      VARCHAR(255) NOT NULL,
    email          VARCHAR(255) NOT NULL,
    dob            DATE,
    phone          VARCHAR(255),
    address        VARCHAR(255),
    hotel_id       BIGINT,
    username       VARCHAR(255),
    active_ind     TINYINT      NOT NULL DEFAULT 1,
    created_at     DATETIME(6)  NOT NULL,
    updated_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_stay_customers_username (username)
);
```

If the table was already created with the unique email key, drop it:

```sql
ALTER TABLE stay_customers DROP INDEX uk_stay_customers_email;
```

`hotel_id` holds a `stay_hotels.id` value, but there is no foreign key, so MySQL does not check that the hotel exists.

If the tables were already created without `active_ind`, add it (existing rows become active):

```sql
ALTER TABLE stay_hotel_types ADD COLUMN active_ind TINYINT NOT NULL DEFAULT 1;
ALTER TABLE stay_hotels      ADD COLUMN active_ind TINYINT NOT NULL DEFAULT 1;
ALTER TABLE stay_customers   ADD COLUMN active_ind TINYINT NOT NULL DEFAULT 1;
```

If `stay_customers` was already created without `dob`, add it:

```sql
ALTER TABLE stay_customers ADD COLUMN dob DATE AFTER email;
```

If `stay_customers` was already created without `username`, add it:

```sql
ALTER TABLE stay_customers
    ADD COLUMN username VARCHAR(255) AFTER hotel_id,
    ADD UNIQUE KEY uk_stay_customers_username (username);
```

`username` is the login that owns the record. It is filled in when a customer saves the details form, and stays empty for customers without a login.

## 3. Check the tables

```sql
SHOW TABLES LIKE 'stay\_%';
DESCRIBE stay_hotel_types;
DESCRIBE stay_hotels;
DESCRIBE stay_customers;
```

## 4. Insert data

The app fills in `created_at` and `updated_at` itself. Set them yourself when inserting by hand, and store emails in lower case.

```sql
INSERT INTO stay_hotel_types (type_name, created_at, updated_at)
VALUES
    ('Resort',   UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    ('Business', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)),
    ('Boutique', UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));

INSERT INTO stay_hotels (hotel_name, hotel_type_id, created_at, updated_at)
SELECT 'Sea View', id, UTC_TIMESTAMP(6), UTC_TIMESTAMP(6)
FROM stay_hotel_types
WHERE type_name = 'Resort';

INSERT INTO stay_customers
    (first_name, last_name, email, dob, phone, address, hotel_id, created_at, updated_at)
VALUES
    ('Asha', 'Rao', 'asha@example.com', '1995-04-20', '+91 9876543210', 'Pune', LAST_INSERT_ID(),
     UTC_TIMESTAMP(6), UTC_TIMESTAMP(6));
```

The hotel types are required before adding hotels; the hotel and customer are samples. Run the hotel and customer inserts together: `LAST_INSERT_ID()` links the customer to the hotel just added.

## 5. Read the data

```sql
SELECT * FROM stay_hotel_types ORDER BY id;
SELECT * FROM stay_hotels ORDER BY id;
SELECT * FROM stay_customers ORDER BY id;

-- Customers with their hotel
SELECT c.id, c.first_name, c.last_name, c.email, h.hotel_name, t.type_name AS hotel_type
FROM stay_customers c
LEFT JOIN stay_hotels h ON h.id = c.hotel_id
LEFT JOIN stay_hotel_types t ON t.id = h.hotel_type_id
ORDER BY c.id;
```
