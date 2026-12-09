<div align="center">

<img src=".github/assets/logo.png" alt="AKIRA" width="160" />

# AKIRA Velocity Engine

The proxy plugin that sat in front of the AKIRA network: queues, maintenance, routing between servers, and every command that had to work wherever the player was.

<a href="https://github.com/AKIRA-MC/Velocity-Engine/commits/main"><img src="https://img.shields.io/github/commit-activity/t/AKIRA-MC/Velocity-Engine?style=for-the-badge&label=commits&color=E8213F&labelColor=18181B" alt="Commits" /></a>
<a href="https://github.com/AKIRA-MC/Velocity-Engine/graphs/contributors"><img src="https://img.shields.io/github/contributors/AKIRA-MC/Velocity-Engine?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Contributors" /></a>
<a href="https://github.com/AKIRA-MC/Velocity-Engine/stargazers"><img src="https://img.shields.io/github/stars/AKIRA-MC/Velocity-Engine?style=for-the-badge&color=E8213F&labelColor=18181B" alt="Stars" /></a>
<a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-4A63FF?style=for-the-badge&labelColor=18181B" alt="MIT" /></a>
<br/>
<img src="https://img.shields.io/badge/Java_23-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 23" />
<img src="https://img.shields.io/badge/Velocity_3.3-1BB0E5?style=for-the-badge" alt="Velocity 3.3" />
<a href="https://github.com/AKIRA-MC"><img src="https://img.shields.io/badge/part_of-AKIRA-E8213F?style=for-the-badge&logo=github&logoColor=white&labelColor=18181B" alt="Part of AKIRA" /></a>

</div>

---

Part of [AKIRA](https://github.com/AKIRA-MC). This plugin ran on the Velocity proxy and handled what no single game server could: getting players into the right game, keeping the network closed during maintenance, and social features that followed players from server to server. Player data and cross-server messaging come from [Shared](https://github.com/AKIRA-MC/Shared).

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
> The plugin compiles against AKIRA's own artifacts (`shared-api`, `shared-client`, `akira-injector`), hosted on a private Maven repository that is offline now. To build, install them in `mavenLocal()` yourself. `shared-*` can be built from [Shared](https://github.com/AKIRA-MC/Shared).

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
