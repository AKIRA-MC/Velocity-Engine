<div align="center">

<img src=".github/assets/logo.png" alt="AKIRA" width="160" />

# AKIRA Velocity Engine

The proxy plugin in front of the AKIRA network: queues, maintenance, routing between servers, and every command that has to work wherever the player is.

[![Build](https://img.shields.io/github/actions/workflow/status/AKIRA-MC/Velocity-Engine/actions.yml?branch=main&style=flat-square&label=build)](https://github.com/AKIRA-MC/Velocity-Engine/actions)
[![Commits](https://img.shields.io/github/commit-activity/t/AKIRA-MC/Velocity-Engine?style=flat-square&label=commits)](https://github.com/AKIRA-MC/Velocity-Engine/commits/main)
[![Last commit](https://img.shields.io/github/last-commit/AKIRA-MC/Velocity-Engine?style=flat-square)](https://github.com/AKIRA-MC/Velocity-Engine/commits/main)
[![Contributors](https://img.shields.io/github/contributors/AKIRA-MC/Velocity-Engine?style=flat-square)](https://github.com/AKIRA-MC/Velocity-Engine/graphs/contributors)
[![Java](https://img.shields.io/badge/java-23-orange?style=flat-square)](https://openjdk.org/projects/jdk/23/)
[![Velocity](https://img.shields.io/badge/velocity-3.3-blue?style=flat-square)](https://papermc.io/software/velocity)
[![License](https://img.shields.io/github/license/AKIRA-MC/Velocity-Engine?style=flat-square)](LICENSE)

</div>

---

AKIRA is a French Minecraft network (UHC, Practice, Lobby…). This plugin runs on the Velocity proxy and handles what no single game server can: getting players into the right game, keeping the network closed during maintenance, and social features that follow you from server to server. Player data and cross-server messaging come from [Shared](https://github.com/AKIRA-MC/Shared).

It's published as is: real production code, written since 2023 by a small team, not a polished framework.

## What's inside

- **Queues**: game and host queues, fed by packets from the game servers and drained by a dedicated thread.
- **Maintenance**: close the network to everyone below a rank, or lock it down for security.
- **Routing**: send players between servers on request from any server, and keep the network state up to date.
- **Social**: friends, private messages, ignore list, guilds and Discord account linking.
- **Moderation**: sanctions, grants, ranks and staff broadcasts across the network.
- **Disguise**: nicknames that stay consistent on every server.
- **World generation**: pre-generates UHC worlds on a schedule during off-peak hours.
- **Commands**: the same annotation-based framework as [Bukkit Engine](https://github.com/AKIRA-MC/Bukkit-Engine), ported to Velocity.

## Building

Requires JDK 23 (preview features enabled).

```sh
./gradlew build
```

The plugin jar lands in `build/libs`. It needs the AKIRA `dependency` plugin on the proxy.

> [!NOTE]
> The plugin compiles against AKIRA's own artifacts (`shared-api`, `shared-client`, `akira-injector`), hosted on a private Maven repository. Without credentials, you'll need to install them in `mavenLocal()` yourself. `shared-*` can be built from [Shared](https://github.com/AKIRA-MC/Shared).

## Related

- [Shared](https://github.com/AKIRA-MC/Shared): profiles, ranks, punishments and cross-server messaging.
- [Bukkit Engine](https://github.com/AKIRA-MC/Bukkit-Engine): the game server side.

## Contributors

<a href="https://github.com/AKIRA-MC/Velocity-Engine/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=AKIRA-MC/Velocity-Engine" alt="Contributors" />
</a>

## Star history

<a href="https://star-history.com/#AKIRA-MC/Velocity-Engine&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=AKIRA-MC/Velocity-Engine&type=Date&theme=dark" />
    <img src="https://api.star-history.com/svg?repos=AKIRA-MC/Velocity-Engine&type=Date" alt="Star history" width="600" />
  </picture>
</a>

## License

[MIT](LICENSE).
