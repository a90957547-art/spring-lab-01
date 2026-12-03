insert into author (name, country) values
    ('Frank Herbert', 'USA'),
    ('Mukhtar Auezov', 'Kazakhstan'),
    ('George Orwell', 'United Kingdom'),
    ('Joshua Bloch', 'USA');

insert into book (title, genre, year, author_id, available) values
    ('Dune',                 'SCIENCE_FICTION', 1965, 1, true),
    ('Dune Messiah',         'SCIENCE_FICTION', 1969, 1, false),
    ('The Path of Abai',     'NOVEL',           1942, 2, true),
    ('Nineteen Eighty-Four', 'NOVEL',           1949, 3, true),
    ('Animal Farm',          'NOVEL',           1945, 3, true),
    ('Effective Java',       'TECHNICAL',       2018, 4, true);
