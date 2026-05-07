INSERT INTO portal_users (id, email, password_hash, name, role, created_at, updated_at)
VALUES (
    gen_random_uuid(),
    'admin',
    '$2y$10$7wKcgvCtj73ZeQLphpuW8.Xd/WJMe2/ka8.eUv32G4Pnn/EyEy7KW',
    'System Admin',
    'ADMIN',
    now(),
    now()
);
