ALTER TABLE password_reset_token
    ALTER COLUMN token_hash SET DATA TYPE VARCHAR(64);
