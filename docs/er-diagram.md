# carbid database design

![ER diagram](er-diagram.png)

## Notes
- Every table lives in the `app` schema and is created by Flyway migration `V1__init_schema.sql`.
- Money columns are `numeric(12,2)`; timestamps are `timestamptz`.
- `role` and `status` are stored as text, with check constraints for the allowed values.
- `group_members` has a unique (group_id, user_id) pair, so nobody joins a group twice.
- `bids` rows are never updated; a lower bid is a new row.
- `buy_groups.version` enables optimistic locking; `winning_bid_id` is set only when a group is `LOCKED`.
- Extra indexes: bids by (group_id, price) for the lowest bid, group_members by user_id, buy_groups by (status, deadline).