-- OPTIONAL: Run only after schema is created. Not part of teacher's SQL.
USE campus_atm_db;
INSERT INTO accounts (account_number,customer_name,pin_hash,balance) VALUES
('10000001','Test Customer One',SHA2('1234',256),5000.00),
('10000002','Test Customer Two',SHA2('5678',256),3000.00)
ON DUPLICATE KEY UPDATE account_number=account_number;
