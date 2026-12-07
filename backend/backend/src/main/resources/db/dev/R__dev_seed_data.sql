INSERT INTO companies (code, name) VALUES
    ('AMT',  'Arogya Mitra TPA Services Private Limited'),
    ('DEMO', 'Demo TPA Private Limited')
ON CONFLICT DO NOTHING;

INSERT INTO branches (company_id, code, name)
SELECT id, 'BEG', 'Begumpet' FROM companies WHERE code = 'AMT'
ON CONFLICT DO NOTHING;

INSERT INTO branches (company_id, code, name)
SELECT id, 'MAIN', 'Main Office' FROM companies WHERE code = 'DEMO'
ON CONFLICT DO NOTHING;

INSERT INTO users (company_id, username, password_hash, full_name, role)
SELECT c.id, v.username, '$2a$10$KAW5svpLggJxW8QNTgQCQ.a60GxK6.HOkw84vR4mi.5V7WFpsH8qa', v.full_name, v.role
FROM companies c
JOIN (VALUES
    ('AMT',  'admin.amt',  'AMT Administrator',  'ADMINISTRATOR'),
    ('AMT',  'desk1.amt',  'AMT Desk Executive', 'DESK_EXECUTIVE'),
    ('DEMO', 'admin.demo', 'Demo Administrator', 'ADMINISTRATOR')
) AS v (company_code, username, full_name, role) ON v.company_code = c.code
ON CONFLICT DO NOTHING;

INSERT INTO user_branches (user_id, branch_id)
SELECT u.id, b.id
FROM users u
JOIN branches b ON b.company_id = u.company_id
ON CONFLICT DO NOTHING;