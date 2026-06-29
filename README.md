# HaskCash

Sistema de moeda premium (Cash) para servidores Spigot 1.8.8.

## Funcionalidades

- Moeda separada do Vault (coins)
- MySQL com fallback automático para SQLite
- API pública para outros plugins
- PlaceholderAPI: `%haskcash_balance%`
- Backup automático a cada 10 minutos (mantém 50 backups)

## Comandos

| Comando | Descrição |
|---------|-----------|
| `/cash` | Ver saldo |
| `/cash give <player> <valor>` | Adicionar cash (admin) |
| `/cash take <player> <valor>` | Remover cash (admin) |
| `/cash add` | Alias de give |
| `/cash remove` / `rm` / `tirar` | Aliases de take |
| `/cash top` | Ranking de cash |

## API

```java
import com.hask.cash.api.HaskCashAPI;

double saldo = HaskCashAPI.getCash(player);
HaskCashAPI.addCash(player, 100.0);
HaskCashAPI.removeCash(player, 50.0);
boolean tem = HaskCashAPI.hasCash(player, 200.0);
```

## Placeholder

`%haskcash_balance%` — saldo do jogador.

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

Se o MySQL falhar, usa SQLite automaticamente em `plugins/HaskCash/haskcash.db`.
