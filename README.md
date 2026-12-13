# Artemis Market

Dynamic supply-and-demand item market, economy engine, and web dashboard for **Artemis SMP** (Paper 1.21+ / Folia, Java 21).

Based on [Nascraft](https://github.com/Earth1283/Nascraft) by bounser.

## Features

- **Dynamic Market**: Live supply-and-demand pricing, limit orders, portfolios, price alerts, and sell wands.
- **Economy Engine**: Treasury management, market shocks, and citizen dividends (UBI) configured in `economy.yml`.
- **Web Dashboard**: Built-in live market dashboard (`website.enabled: true` in `config.yml`).
- **Integrations**: Vault (compatible with ArtemisEconomy), PlaceholderAPI (`%artemismarket_*%`), DiscordSRV / JDA, AdvancedGUI, and Redis + MySQL cross-server sync.

## Commands & Permissions

| Command | Alias | Permission | What it does |
|---|---|---|---|
| `/artemismarket` | `/am` | `artemismarket.admin` | Admin commands (`reload`, `edit`, `stop`, `resume`, `info`, `save`, `logs`, `forgivedebt`, `migrate`) |
| `/market` | `/shop` | `artemismarket.market` | Open the market GUI or trade items |
| `/portfolio` | `/p` | `artemismarket.portfolio` | View your portfolio |
| `/economy` | `/eco` | `artemismarket.economy` | View the server economy overview (`artemismarket.economy.admin` for admin subcommands) |
| `/webcode` | — | `artemismarket.web` | Get a one-time login code for the web dashboard |
| `/sellhand` | `/nsellhand` | `artemismarket.sellhand` | Sell the item in your hand |
| `/sellall` | `/nsellall` | `artemismarket.sellall` | Sell all matching items |
| `/sellmenu` | `/sell` | `artemismarket.sellmenu` | Open the sell inventory menu |

## Build

From `artemis-market/`, run with JDK 21:

```sh
./gradlew build
```

The shaded plugin JAR is written to `build/libs/ArtemisMarket-1.9.2.jar`.
