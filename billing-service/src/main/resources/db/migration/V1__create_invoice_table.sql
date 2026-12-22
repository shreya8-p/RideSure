create table invoice (
    id            uuid primary key,
    policy_id     uuid           not null unique,
    policy_number varchar(20)    not null,
    amount        numeric(10, 2) not null,
    status        varchar(20)    not null,
    due_date      date           not null,
    created_at    timestamp      not null default now()
);