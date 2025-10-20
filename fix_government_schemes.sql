-- Fix government schemes by creating admin user first and updating references
INSERT INTO users (name, email, password, mobile_number, role, is_active, is_approved) 
VALUES ('Admin User', 'admin@cdafss.com', 'admin123', '9999999999', 'ADMIN', true, true);

-- Update government schemes to reference the admin user
UPDATE government_schemes SET created_by = (SELECT id FROM users WHERE email = 'admin@cdafss.com') WHERE created_by = 1;

