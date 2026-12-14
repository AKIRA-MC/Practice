<div align="center">

<img src=".github/assets/logo.png" alt="AKIRA" width="160" />

# AKIRA Practice

The PvP practice server of the AKIRA network: ranked and unranked duels, parties, FFA, per-kit Elo, seasons, leaderboards and match replays.

<a href="https://github.com/AKIRA-MC/Practice/commits/main"><img src="https://img.shields.io/github/commit-activity/t/AKIRA-MC/Practice?style=for-the-badge&label=commits&color=E8213F&labelColor=18181B" alt="Commits" /></a>
<a href="https://github.com/AKIRA-MC/Practice/graphs/contributors"><img src="https://img.shields.io/github/contributors/AKIRA-MC/Practice?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Contributors" /></a>
<a href="https://github.com/AKIRA-MC/Practice/stargazers"><img src="https://img.shields.io/github/stars/AKIRA-MC/Practice?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Stars" /></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-4A63FF?style=for-the-badge&labelColor=18181B" alt="MIT" /></a>
<br/>
<img src="https://img.shields.io/badge/Java_23-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 23" />
<img src="https://img.shields.io/badge/Spigot_1.8.8-F7CF0D?style=for-the-badge" alt="Spigot 1.8.8" />
<a href="https://github.com/AKIRA-MC"><img src="https://img.shields.io/badge/part_of-AKIRA-E8213F?style=for-the-badge&logo=github&logoColor=white&labelColor=18181B" alt="Part of AKIRA" /></a>

</div>

---

Part of [AKIRA](https://github.com/AKIRA-MC). Built on [Bukkit Engine](https://github.com/AKIRA-MC/Bukkit-Engine) for commands, menus and holograms, and on [Shared](https://github.com/AKIRA-MC/Shared) for profiles and stats.

## Modules

| Module | What it is |
| --- | --- |
| `api` | `Practice` and the contracts for kits, arenas, matches, duels, parties, leaderboards and seasons. |
| `engine` | The practice server itself. |

## What's inside

- **Matches**: ranked and unranked queues, duels, party fights and FFA. Before some matches, each team leader bans a kit.
- **Kits**: classic kits (Debuff, Soup, Archer, Gapple, BorderUHC, Sumo…), a kit editor, and advanced kits with powers (Anchor, Boxer, Magma, Monk, Ninja, Scout, Snail, Viper).
- **Elo**: rating per kit and global, recalculated after each ranked match.
- **Seasons**: each season has its own kit pool and its own rankings.
- **Leaderboards**: in menus and as holograms in the lobby.
- **Replays**: every match records blocks, hits, projectiles, swings and inventories to MongoDB, viewable from the match overview.
- **Arenas**: pasted from schematics and duplicated in the background, so the queue never waits for a free arena.

## Building

Requires JDK 23 (preview features enabled).

```sh
./gradlew build
```

Shaded jars land in `api/build/libs` and `engine/build/libs`.

> [!NOTE]
> The plugin compiles against AKIRA's own artifacts (`shared-*`, `bukkit-*`, `akira-injector`, a patched 1.8.8 Spigot with custom knockback) and ImanitySpigot, hosted on a Maven repository that is offline now. To build, install them in `mavenLocal()` yourself. `shared-*` and `bukkit-*` can be built from [Shared](https://github.com/AKIRA-MC/Shared) and [Bukkit Engine](https://github.com/AKIRA-MC/Bukkit-Engine).

## Contributors

<a href="https://github.com/AKIRA-MC/Practice/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=AKIRA-MC/Practice" alt="Contributors" />
</a>

## Star history

<a href="https://star-history.com/#AKIRA-MC/Practice&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=AKIRA-MC/Practice&type=Date&theme=dark" />
    <img src="https://api.star-history.com/svg?repos=AKIRA-MC/Practice&type=Date" alt="Star history" width="600" />
  </picture>
</a>

## License

[MIT](LICENSE).
