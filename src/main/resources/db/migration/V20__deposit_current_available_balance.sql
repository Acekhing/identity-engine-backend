ALTER TABLE deposits
    ADD COLUMN current_balance NUMERIC(14, 4) NULL,
    ADD COLUMN available_balance NUMERIC(14, 4) NULL;
