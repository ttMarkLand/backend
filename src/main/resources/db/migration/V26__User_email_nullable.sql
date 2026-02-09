ALTER TABLE users MODIFY email VARCHAR(100) NULL;
ALTER TABLE users ADD UNIQUE KEY uk_provider_user (provider, provider_user_id);
