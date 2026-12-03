create table review (
    id         bigserial primary key,
    book_id    bigint       not null references book (id) on delete cascade,
    reader     varchar(60)  not null,
    rating     smallint     not null check (rating between 1 and 5),
    comment    varchar(1000),
    created_at timestamp with time zone not null default now(),
    -- one review per reader per book (see ReviewService)
    constraint uq_review_book_reader unique (book_id, reader)
);

create index ix_review_book on review (book_id);
