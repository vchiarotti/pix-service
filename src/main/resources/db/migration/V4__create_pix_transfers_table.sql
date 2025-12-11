CREATE TABLE pix_transfers (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    end_to_end_id VARCHAR(255) NOT NULL UNIQUE,
    from_wallet_id UUID NOT NULL REFERENCES wallets(id),
    to_wallet_id UUID NOT NULL REFERENCES wallets(id),
    amount DECIMAL(19, 2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_pix_transfers_end_to_end_id ON pix_transfers(end_to_end_id);
CREATE INDEX idx_pix_transfers_from_wallet_id ON pix_transfers(from_wallet_id);
CREATE INDEX idx_pix_transfers_to_wallet_id ON pix_transfers(to_wallet_id);
CREATE INDEX idx_pix_transfers_status ON pix_transfers(status);



