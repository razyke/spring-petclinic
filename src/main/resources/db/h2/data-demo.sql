-- Bulk synthetic owners for performance profiling. Loaded only under the "demo-data" profile.
-- Ids continue after the 10 owners inserted by data.sql, and each last name encodes its own
-- id (smith11, smith12, ...) so any id can be requested without looking it up first.
INSERT INTO owners (id, first_name, last_name, address, city, telephone)
SELECT X + 10, 'Demo', CONCAT('smith', X + 10), CONCAT(X, ' Demo Street'), 'Springfield', '6085550000'
FROM SYSTEM_RANGE(1, 100000);

-- Keep the identity sequence past the seeded ids so POST /api/owners still works.
ALTER TABLE owners ALTER COLUMN id RESTART WITH 100011;
