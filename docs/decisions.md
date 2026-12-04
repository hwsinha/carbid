# Design decisions

Short notes on the choices that shaped carbid, and why I made them.

## Data and schema

**Session pooler for the database connection.** Supabase offers a direct connection, a session pooler (port 5432) and a transaction pooler (port 6543). Hibernate uses prepared statements, which transaction pooling does not support, and the direct connection is IPv6-only on many networks. The session pooler works with both.

**Tables live in a separate `app` schema.** Supabase exposes the `public` schema through its auto-generated API by default. The only way into this data should be my own authenticated API, so the tables sit in a schema that is not exposed.

**Flyway migrations, with Hibernate set to `validate`.** `ddl-auto=update` changes the database as a side effect of starting the app, cannot rename or drop things, and leaves no history. Versioned SQL files give a reproducible schema, and `validate` stops the app from starting if an entity and the schema drift apart. An applied migration is never edited; a change gets a new file.

**Money is `BigDecimal`, stored as `numeric(12,2)`.** Floating point cannot represent most decimal amounts exactly, and prices should never be off by a fraction.

**Rules that must always hold are enforced in the database too.** For example, the unique (group, user) pair on memberships prevents a double join even if two requests arrive at the same instant, because a check in Java alone can be raced.

## Concurrency

**Pessimistic row lock on the group for joining and bidding.** Both operations read something, decide, then write (count members then flip to BIDDING; compare against the lowest bid then insert). Without a lock, two simultaneous requests can both pass the check. Locking the group row makes them take turns.

**Optimistic locking (`@Version`) on groups.** A cheap safety net for any other path that updates a group, so one write cannot silently overwrite another.

**Bids are append-only, and each must be strictly lower than the last.** A lower bid is a new row, which keeps a full audit trail and means the lowest bid is always unique, so there are no ties to resolve.

**A scheduled job closes groups, one transaction per group.** The job lives in a separate bean from the scheduler, because a transactional method called from within its own class skips Spring's proxy and gets no transaction. After locking a group it re-checks the status and deadline, since the list it was working from may be stale. If the free host is asleep, the next run catches up.

## Security

**Own users table and JWTs, not a hosted auth service.** I wanted to build and understand the whole flow: password hashing with BCrypt, short-lived signed tokens, role checks on every endpoint.

**The role is never accepted from the client.** Registration always creates a buyer. Dealers are created only by an admin. The first admin is created at startup from environment variables, and only if no admin exists, so changing the variables later cannot create more.

**Identity comes from the token, not the request body.** Endpoints read the user id from the verified JWT, so a caller cannot act as someone else by changing an id in the request.

**CSRF protection is off.** The API is stateless and uses bearer tokens with no cookies, so there is no cookie for an attacker to ride on.

## API and performance

**DTOs, not entities, in responses.** Entities would expose fields like the password hash, tie the API to the table design, and cause lazy-loading errors outside a transaction.

**Relationships are `LAZY`, and list queries are tuned.** The paginated group list went from 13 queries to 3: an entity graph loads each group's car with the page, and one grouped query counts members for all groups on the page instead of one query per group.

**Global exception handler with one error shape.** Every error returns the same JSON (status, message, path, and field errors where relevant), and unexpected exceptions are logged on the server but never shown to the client.

## Delivery

**Docker with a multi-stage build.** The build stage compiles the jar; the final image has only a JRE and the jar, runs as a non-root user, and takes all configuration from environment variables at run time.

**Hosted on Render's free tier, not AWS EC2.** The free tier has no expiry and needs no card. AWS's free plan for new accounts is a time-limited trial, so the link on my resume could die just as I start applying. The trade-off is that the app sleeps when idle and the first request takes about a minute.

**No frontend.** The project is a backend, and the API is documented and explorable through OpenAPI (Swagger UI and Scalar), which doubles as the demo.

**No payments.** Money never moves in this version, so there is nothing to reconcile and no regulatory surface.

**Unit tests now, database-backed tests later.** The group-join rules have unit tests, and CI runs them on every push and pull request. Integration tests against a real PostgreSQL are planned but not done.

## Known gaps

- The `CLOSED` status exists but nothing sets it; it is reserved for a future "purchase completed" step.
- There is no endpoint to list bids on a group; the group detail shows only the current lowest price.
- There is no endpoint to list cars; they are added directly in the database for now.
