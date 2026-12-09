alter table trucks
    add column departed_at timestamptz,
    add column delay_reason varchar(500);
