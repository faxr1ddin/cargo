ALTER TABLE client_transactions DROP CONSTRAINT chk_client_transaction_amount;

ALTER TABLE client_transactions ADD CONSTRAINT chk_client_transaction_amount
    CHECK ((type = 'TOP_UP' AND amount > 0) OR (type = 'CHARGE' AND amount < 0));