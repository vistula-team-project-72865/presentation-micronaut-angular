-- V2: demo data (public-domain classics, no personal data)
INSERT INTO authors (name, country, birth_year) VALUES
    ('Jane Austen',        'United Kingdom', 1775),
    ('Fyodor Dostoevsky',  'Russia',         1821),
    ('Bolesław Prus',      'Poland',         1847),
    ('Mary Shelley',       'United Kingdom', 1797),
    ('Henryk Sienkiewicz', 'Poland',         1846);

INSERT INTO books (title, isbn, publication_year, genre, available_copies, author_id) VALUES
    ('Pride and Prejudice',   '978-0141439518', 1813, 'NOVEL',    3, (SELECT id FROM authors WHERE name = 'Jane Austen')),
    ('Emma',                  '978-0141439587', 1815, 'NOVEL',    1, (SELECT id FROM authors WHERE name = 'Jane Austen')),
    ('Crime and Punishment',  '978-0140449136', 1866, 'NOVEL',    2, (SELECT id FROM authors WHERE name = 'Fyodor Dostoevsky')),
    ('The Brothers Karamazov','978-0374528379', 1880, 'NOVEL',    0, (SELECT id FROM authors WHERE name = 'Fyodor Dostoevsky')),
    ('The Doll',              '978-9633976122', 1890, 'NOVEL',    2, (SELECT id FROM authors WHERE name = 'Bolesław Prus')),
    ('Pharaoh',               '978-1500629847', 1895, 'HISTORICAL', 1, (SELECT id FROM authors WHERE name = 'Bolesław Prus')),
    ('Frankenstein',          '978-0141439471', 1818, 'SCIENCE_FICTION', 4, (SELECT id FROM authors WHERE name = 'Mary Shelley')),
    ('Quo Vadis',             '978-0781800808', 1896, 'HISTORICAL', 2, (SELECT id FROM authors WHERE name = 'Henryk Sienkiewicz')),
    ('In Desert and Wilderness','978-8373271234', 1911, 'ADVENTURE', 1, (SELECT id FROM authors WHERE name = 'Henryk Sienkiewicz'));
