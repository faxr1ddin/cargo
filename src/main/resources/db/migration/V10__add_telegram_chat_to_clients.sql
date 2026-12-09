alter table clients
    add column telegram_chat_id bigint;

create unique index uq_clients_telegram_chat_id on clients (telegram_chat_id) where telegram_chat_id is not null;