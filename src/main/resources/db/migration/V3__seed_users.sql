-- Demo accounts. Passwords: admin / admin123, user / user123 (BCrypt hashes)

INSERT INTO app_user (username, password_hash, role) VALUES
    ('admin', '$2b$10$fdLQkCTuu/81HjPuklHsxu.Mvjhzbl96pOLisTDOKj.zSfOGxHK3e', 'ADMIN'),
    ('user',  '$2b$10$OBB5lhQ9.Q8bweeqWvjd4uDQLExsLaRYo.eHAozdf1zArQoZoASa2', 'USER');

-- the demo user already follows Toulouse
INSERT INTO favorite_team (user_id, team_id)
SELECT u.id, 13 FROM app_user u WHERE u.username = 'user';
