# CarBid

[![CI](https://github.com/hwsinha/carbid/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/hwsinha/carbid/actions/workflows/ci.yml)

Backend for a group car-buying platform where buyers form groups for the same car in their city and dealers compete through reverse auctions. The lowest bid wins.

**Live API Docs:** [Scalar](https://carbid-jhga.onrender.com/scalar)

*Note: The free Render instance sleeps when idle, so the first request may take about a minute.*

## How it works

1. Buyers create or join a group for a car in their city.
2. Once the minimum member count is reached, the group enters BIDDING.
3. Dealers place progressively lower bids.
4. When bidding ends, the lowest bid wins. Groups without bids expire.

## Tech Stack

Java 25 · Spring Boot 4 · Spring Security · JWT · Spring Data JPA · PostgreSQL · Flyway · JUnit 5 · Mockito · OpenAPI · Scalar · Docker · GitHub Actions · Render

## Key Design Decisions

- **Concurrency:** Pessimistic row locking for group operations, with optimistic locking through entity versioning.
- **Append-only bids:** Preserves complete bidding history and auditability.
- **Security:** Short-lived JWTs and role-based authorization. Roles are never accepted from client input.
- **Query optimization:** Reduced a paginated endpoint from 13 queries to 3 using entity graphs and a grouped count query.

More details in [Design Decisions](docs/decisions.md).

## Documentation

- [Database Design](docs/er-diagram.md)
- [Group Lifecycle](docs/lifecycle.md)
- [Design Decisions](docs/decisions.md)

## Run Locally

```bash
cp .env.example .env
```

Configure the environment variables, then run:

```bash
docker build -t carbid-backend ./backend
docker run --env-file .env -p 8080:8080 carbid-backend
```

## Status

**Implemented:** Authentication, authorization, groups, bidding, scheduler, Flyway migrations, Docker, deployment, API documentation, unit tests and CI.

**Planned:** Database-backed integration tests, car catalogue endpoint.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE) for details.

---

**Developed by [Harshwardhan Sinha](https://github.com/hwsinha)**