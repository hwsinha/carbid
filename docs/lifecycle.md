# Group lifecycle

A group is a set of buyers who want the same car in the same city. It moves through a small set of states, and every move is enforced in the service layer.

```mermaid
stateDiagram-v2
    [*] --> OPEN: buyer creates group
    OPEN --> BIDDING: member count reaches the minimum
    OPEN --> EXPIRED: join deadline passes first
    BIDDING --> LOCKED: bidding ends and the lowest bid wins
    BIDDING --> EXPIRED: bidding ends with no bids
    LOCKED --> [*]
    EXPIRED --> [*]
```

## What is allowed in each state

| State | Buyers can join | Dealers can bid | Notes |
|---|---|---|---|
| OPEN | yes, until the join deadline | no | The creator counts as the first member. |
| BIDDING | no | yes, until the bidding deadline | Bidding opens for 48 hours as soon as the minimum is reached. |
| LOCKED | no | no | Final. The winning bid is stored on the group. |
| EXPIRED | no | no | Final. Either too few buyers joined in time, or nobody bid. |
| CLOSED | no | no | Reserved for a future "purchase completed" step. No code sets it today. |

## How the transitions happen

- **OPEN to BIDDING** happens inside the join request. The group row is locked while the request counts members, so two simultaneous joins cannot both miss the threshold.
- **OPEN to EXPIRED, BIDDING to LOCKED, and BIDDING to EXPIRED** are done by a scheduled job that runs every 60 seconds. For each group that is due, it locks the row, re-checks the status and the deadline, and only then changes the state, so a late join or bid cannot be overwritten by stale information.

## Bid rules

- A bid must be strictly lower than the current lowest bid in the group, so ties cannot happen and the winner is always unique.
- The dealer must be in the same city as the group.
- Bids are never edited. A lower bid is a new row, which keeps a full history.
- The group row is locked while a bid is checked, so two dealers bidding at the same moment take turns.

## Running on a free host

If the app is asleep when a deadline passes, nothing changes until it wakes up. The next scheduler run then finds every group whose deadline has passed and closes it. Bids and joins are also checked against the deadline directly, so nothing can slip through in the meantime.
