![Header](https://assets.drygo.dev/uploads/modrinth/stella/og.webp)

[![Source Code in GitHub](https://assets.drygo.dev/uploads/stella/badges/badge-github.png)](https://github.com/33drygo/stella)
[![Available for Jitpack](https://assets.drygo.dev/uploads/stella/badges/badge-jitpack.png)](https://wiki.drygo.dev/stella/en/api/stella-api)
[![Syncs with LuckPerms](https://assets.drygo.dev/uploads/stella/badges/badge-luckperms.png)](https://wiki.drygo.dev/stella/en/configuration-files/config-yml)
[![Supports PlaceholderAPI](https://assets.drygo.dev/uploads/stella/badges/badge-placeholderapi.png)](https://wiki.drygo.dev/stella/en/plugin/placeholders)

# Stella 🌠

**Stella** is a star-powered player-teams system for Minecraft servers — available as a **Spigot/Paper plugin** and a **Fabric mod**. Lightweight, fully configurable, and built to organize your players with priorities, colors, and powerful targeting.

> **Spigot/Paper:** Minecraft 1.20.x – 1.21.x (and forks like Purpur). LuckPerms & PlaceholderAPI are optional.
> **Fabric:** Minecraft 1.21.1, requires Fabric API. Patbox's Text Placeholder API is optional.

Pick the **Plugin** or **Fabric** download for your server — both share the same commands, features, and developer API.

---

## Features 💫

- **Teams with priorities** — when a player belongs to several teams, the highest-priority one wins as their "main" team.
- **Per-team hex colors** — give each team a `#RRGGBB` color that drives the nametag color (via the scoreboard hook).
- **Smart member targeting** — add or remove players one by one, or in bulk with `@all`, `@online`, and `@team:<id>` to move an entire team at once.
- **Scoreboard team hook** — reflect teams as vanilla scoreboard teams so nametags take the team color.
- **Auto-team on join** — drop new players into a default team automatically (with a bypass on Spigot/Paper, OP-exempt on Fabric).
- **LuckPerms integration** — mirror team membership as permission groups automatically. *(Spigot/Paper only.)*
- **Placeholder support** — 21 placeholders for chat, scoreboards, tab lists and more. *(PlaceholderAPI on Spigot/Paper, Patbox's Text Placeholder API on Fabric.)*
- **Fully configurable messages** — restyle every line Stella sends (`messages.yml` on Spigot/Paper, `messages.json` on Fabric).
- **Developer API** — query and manage teams from your own plugins or mods, with cancellable events.
- **Update checker** — get notified on Modrinth releases.
- **UUID-based storage** — so memberships survive name changes. Stella does **not** work on offline-mode (cracked) servers!

## Commands 💻

Everything lives under `/stella`:

```
/stella create <id> [priority]              Create a team
/stella delete <team>                       Delete a team — <team> may be @all
/stella join <team> [target]                Add member(s) — <team> @all · target @all, @online, @team:<id>
/stella leave <team> [target]               Remove member(s)
/stella setname | setcolor | setpriority    Customize a team
/stella info team|player <name>             Inspect a team or player
/stella list                                List all teams
/stella reload                              Reload config & messages
```

Permissions use LuckPerms/permission nodes on Spigot/Paper, and the operator level on Fabric.

## For Developers 🧪

`StellaAPI` (static methods) is identical on both platforms. Events differ by platform:

- **Spigot/Paper** — listen to cancellable `PlayerJoinTeamEvent` / `PlayerLeaveTeamEvent` plus `TeamCreateEvent` / `TeamDeleteEvent`.
- **Fabric** — register on `TeamEvents.PLAYER_JOIN_TEAM` / `PLAYER_LEAVE_TEAM` (cancel via `ActionResult.FAIL`) plus `TEAM_CREATED` / `TEAM_DELETED`.

Available on JitPack.

## Links 🔗

- **[Wiki Documentation](https://wiki.drygo.dev/stella)** — full guides for commands, permissions, placeholders, config, and the API (with per-platform pages).
- **[GitHub Repository](https://github.com/33drygo/stella)** — source code and dev builds.

## Support ❓

Found a bug or have a feature request? Open an **Issue** on [GitHub](https://github.com/33drygo/stella/issues) so it can be tracked and resolved. For setup help, check the [wiki](https://wiki.drygo.dev/stella) first.

---

*Stella — a star-powered player teams system for Spigot/Paper and Fabric.*
