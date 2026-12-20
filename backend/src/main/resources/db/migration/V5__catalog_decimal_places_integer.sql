ALTER TABLE units_of_measurement
    ALTER COLUMN decimal_places TYPE INTEGER
    USING decimal_places::INTEGER;
