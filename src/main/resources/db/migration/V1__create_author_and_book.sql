create table author (
    id      bigserial primary key,
    name    varchar(120) not null,
    country varchar(60)
);

create table book (
    id        bigserial primary key,
    title     varchar(200) not null,
    genre     varchar(30)  not null,
    year      integer      not null,
    author_id bigint references author (id),
    available boolean      not null default true
);

create index ix_book_author on book (author_id);
