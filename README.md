# HaskCash

Premium currency system (Cash) for Spigot 1.8.8 servers.

## Features

- Separate currency from Vault coins
- MySQL with automatic SQLite fallback
- Public API for other plugins
- PlaceholderAPI support: `%haskcash_balance%`
- Auto-backup every 10 minutes (keeps 50 backups)

## Commands

| Command | Description |
|---------|-------------|
| `/cash` | Check balance |
| `/cash give <player> <amount>` | Add cash (admin) |
| `/cash take <player> <amount>` | Remove cash (admin) |
| `/cash add` | Alias for give |
| `/cash remove` / `rm` / `tirar` | Aliases for take |
| `/cash top` | Cash ranking |

## API

```java
import com.hask.cash.api.HaskCashAPI;

double balance = HaskCashAPI.getCash(player);
HaskCashAPI.addCash(player, 100.0);
HaskCashAPI.removeCash(player, 50.0);
boolean has = HaskCashAPI.hasCash(player, 200.0);
```

## Placeholder

`%haskcash_balance%` — player's cash balance.

## Config

`plugins/HaskCash/config.yml`

```yaml
mysql:
  enabled: true
  host: localhost
  port: 3306
  database: minecraft
  user: root
  password: ''
```

If MySQL fails, automatically falls back to SQLite at `plugins/HaskCash/haskcash.db`.
