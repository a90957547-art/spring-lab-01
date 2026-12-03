-- Lab 10, variant 4: Argon2 instead of BCrypt.
-- The application now stores "{id}hash" and lets a DelegatingPasswordEncoder pick the algorithm by its id.
-- 1. An Argon2id hash with its parameters is ~97 characters, plus the "{argon2}" prefix: 100 is too short.
alter table app_user alter column password_hash type varchar(255);

-- 2. The existing hashes are BCrypt: label them, so that they keep verifying after the switch.
update app_user
set password_hash = '{bcrypt}' || password_hash
where password_hash not like '{%';
