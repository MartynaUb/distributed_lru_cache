# Distributed LRU Cache

A distributed key-value cache. Each cache instance keeps the most recently used items in memory (LRU eviction) and writes every item through to a database. A gateway exposes a REST API and routes each key to one instance over gRPC.

```
             HTTP                          gRPC
client ──────────────► gateway ──────────────────────► instance 1 ──► database
                       (hash(key) % N)   ├───────────► instance 2 ──► database
                                         └───────────► instance N ──► database
```
## How it works

### Instance

- **LRU cache**: a `HashMap` for O(1) lookup plus a doubly linked list ordered from most to least recently used. `get` and `put` move a key to the front. When the cache is full, the least recently used item (the tail) is evicted. All operations are `synchronized`, so the cache is thread-safe.
- **Write-through**: `put` and `delete` update the database first, then the cache.
- **Read-through**: `get` checks the cache first. On a miss it loads the item from the database and puts it into the cache. An evicted item can still be read; it's just slower.
- **Storage**: selected with `cache.storage`:
  - `jpa` (default): Spring Data JPA
  - `jdbc`: plain `JdbcTemplate` SQL

  Both use an in-memory H2 database out of the box, in the `item` table (`item_key`, `item_value`).

### Gateway

- Picks an instance with `floorMod(key.hashCode(), instanceCount)`, so the same key always goes to the same instance.
- Instances are listed in `cache.instance.addresses`. Every gateway must list them in the same order to route keys the same way.
- `GET /cache/size` asks every instance and returns the total.
