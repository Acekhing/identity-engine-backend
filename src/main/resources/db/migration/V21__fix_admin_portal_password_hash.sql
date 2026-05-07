-- Seed used a PHP-style $2y$ bcrypt string that Spring BCryptPasswordEncoder does not verify for password "admin".
-- Replace with a hash produced by Spring Security (algorithm id $2a$).
UPDATE portal_users
SET password_hash = '$2a$10$cXHFiTaTHNyt.SdfwzvPGuFJPY81rULbItYUn4Kd33WRhd7b32GhO',
    updated_at    = now()
WHERE email = 'admin';
