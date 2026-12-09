# Database – PostgreSQL schema, relations and queries

The schema is **not** created by hand: the backend runs the Flyway migrations on startup.

| Migration | What it does |
|---|---|
| [`V1__create_authors_and_books.sql`](../backend/src/main/resources/db/migration/V1__create_authors_and_books.sql) | `authors`, `books`, foreign key `books.author_id → authors.id` (`ON DELETE RESTRICT`), `UNIQUE(isbn)`, `CHECK` constraints, indexes |
| [`V2__seed_demo_data.sql`](../backend/src/main/resources/db/migration/V2__seed_demo_data.sql) | 5 authors, 9 public-domain books |
| [`V3__create_loans.sql`](../backend/src/main/resources/db/migration/V3__create_loans.sql) | `loans` table (`books 1 ──< loans`), partial index for active loans – a later schema change |

```text
authors (1) ───< books (N) ───< loans (N)
   id  ◄──────── author_id
                    id  ◄───────── book_id
```

![Database schema](../../doc/database-schema.png)

[`queries.sql`](queries.sql) contains the SQL used by the API, written out so it can be run in `psql`
or the Supabase SQL editor: JOINs, `LEFT JOIN … GROUP BY`, aggregates with `FILTER`, optional filters,
a transaction, constraint violations and `EXPLAIN` for the partial index.
