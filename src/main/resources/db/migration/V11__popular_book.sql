-- Lab 13, task 3 (variant 4): the popular-books list, rebuilt by PopularBooksRefreshJob every 10 minutes
create table popular_book (
    book_id      bigint        primary key references book (id) on delete cascade,
    title        varchar(200)  not null,
    reviews      integer       not null,
    avg_rating   numeric(3, 2) not null,
    refreshed_at timestamp with time zone not null
);
