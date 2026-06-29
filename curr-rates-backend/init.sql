CREATE TABLE IF NOT EXISTS rates (
    id SERIAL PRIMARY KEY,
    table_name VARCHAR(10),
    currency_name VARCHAR(255),
    currency_code VARCHAR(10),
    no VARCHAR(50),
    effective_date DATE,
    mid DECIMAL(15, 6),
    bid DECIMAL(15, 6),
    ask DECIMAL(15, 6),
    UNIQUE (currency_code, effective_date)
);

CREATE TABLE IF NOT EXISTS cached_ranges (
    id SERIAL PRIMARY KEY,
    currency_code VARCHAR(10),
    start_date DATE,
    end_date DATE
);
