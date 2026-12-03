create
extension if not exists pgcrypto;

insert into roles (code)
values ('SUPER_ADMIN'),
       ('MANAGER'),
       ('CASHIER'),
       ('CLIENT');

insert into users (username, password_hash, full_name, role)
VALUES ('admin', crypt('admin123!', gen_salt('bf', 10)), 'System Administrator', 'SUPER_ADMIN');

insert into countries(name, iso_code)
VALUES ('Uzbekistan', 'UZ'),
       ('Russia', 'RU');

insert into warehouses(name, country_id, address)
values ('Tashkent Warehouse', (select id from countries where iso_code = 'UZ'), 'Tashkent, Sayram 33B'),
       ('Moscow Warehouse', (select id from countries where iso_code = 'RU'), 'Moscow, Uchlola 1');

insert into routes(from_warehouse_id, to_warehouse_id, currency)
select f.id, t.id, 'USD'
from warehouses f,
     warehouses t
where f.name = 'Tashkent Warehouse'
  and t.name = 'Moscow Warehouse';

insert into tariffs (route_id, price_per_kg, min_billable_weight, volumetric_divisor)
select id, 3.50, 0.50, 5000
from routes;