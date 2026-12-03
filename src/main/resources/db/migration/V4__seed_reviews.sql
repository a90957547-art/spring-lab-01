insert into review (book_id, reader, rating, comment, created_at) values
    (1, 'user',  5, 'A classic of the genre.',            now() - interval '3 days'),
    (1, 'admin', 4, 'Long, but worth it.',                now() - interval '2 days'),
    (3, 'user',  5, 'The best novel about the steppe.',   now() - interval '1 day'),
    (4, 'admin', 5, 'Still relevant.',                    now() - interval '5 days'),
    (6, 'user',  4, 'Every Java developer should read it.', now() - interval '4 days');
