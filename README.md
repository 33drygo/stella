![Header](https://assets.drygo.dev/uploads/modrinth/stella/og.webp)
<div align="center">

[![Available on Modrinth](https://assets.drygo.dev/uploads/stella/badges/badge-modrinth.png)](https://modrinth.com/mod/stella-was-taken)
![Available for Jitpack](https://assets.drygo.dev/uploads/stella/badges/badge-jitpack.png)

</div>

# Stella 🌠

> 🧵 **Looking for the Spigot/Paper plugin?** It's on the [`plugin` branch](https://github.com/33drygo/stella/tree/plugin).

**Stella** is a star-powered player-teams mod for Fabric servers — lightweight, fully configurable, and built to organize your players with priorities, colors, and powerful targeting.

> Built for **Minecraft 1.21.1** on Fabric. Requires **Fabric API**. Patbox's **Text Placeholder API** is optional.

---

## Features 💫

- **Teams with priorities** — when a player belongs to several teams, the highest-priority one wins as their "main" team.
- **Per-team hex colors** — give each team a `#RRGGBB` color used for nametags through the scoreboard hook.
- **Smart member targeting** — add or remove players one by one, or in bulk with `@all`, `@online`, and `@team:<id>` to move an entire team at once.
- **Scoreboard team hook** — reflect teams as vanilla scoreboard teams so nametags take the team color.
- **Auto-team on join** — drop new players into a default team automatically (OPs can be exempted).
- **Placeholder support** — 21 placeholders via Patbox's Text Placeholder API for chat, scoreboards, tab lists and more.
- **Fully configurable messages** — restyle every line the mod sends in `messages.json`.
- **Developer API** — query and manage teams from your own mods, with cancellable events.
- **Update checker** — get notified on Modrinth releases. UUID-based storage, so memberships survive name changes.

## Commands 💻

Everything lives under `/stella` (requires operator):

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

## For Developers 🧪

Drive Stella from your own mod via `StellaAPI` (static methods) and listen to the Fabric events in `TeamEvents` — `PLAYER_JOIN_TEAM` / `PLAYER_LEAVE_TEAM` (cancellable via `ActionResult.FAIL`) plus `TEAM_CREATED` / `TEAM_DELETED`. Available on JitPack (`modCompileOnly`).

## Links 🔗

- **[Modrinth page](https://modrinth.com/mod/stella-was-taken)** — Download the latest releases, check supported Minecraft versions.
- **[Wiki Documentation](https://wiki.drygo.dev/stella)** — full guides for commands, permissions, placeholders, config, and the API.

## Support ❓

Found a bug or have a feature request? Open an **Issue** on [GitHub](https://github.com/33drygo/stella/issues) so it can be tracked and resolved. For setup help, check the [wiki](https://wiki.drygo.dev/stella) first.

---

*Stella — a star-powered player teams mod.*
