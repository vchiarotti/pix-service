CREATE TABLE pix_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    wallet_id UUID NOT NULL REFERENCES wallets(id) ON DELETE CASCADE,
    key_value VARCHAR(255) NOT NULL,
    key_type VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(key_value)
);

CREATE INDEX idx_pix_keys_wallet_id ON pix_keys(wallet_id);
CREATE INDEX idx_pix_keys_key_value ON pix_keys(key_value);



