![Display Shelves](assets/displayshelves-title-round.png)

[![Modrinth Downloads](https://img.shields.io/modrinth/dt/display-shelves?style=flat&logo=modrinth&color=00AF5C)](https://modrinth.com/mod/display-shelves)
[![CurseForge Downloads](https://img.shields.io/curseforge/dt/1867778?style=flat&logo=curseforge&color=F16436)](https://www.curseforge.com/minecraft/mc-mods/display-shelves)
[![GitHub Repo stars](https://img.shields.io/github/stars/Roundaround/mc-display-shelves?style=flat&logo=github)](https://github.com/Roundaround/mc-display-shelves)

[![Support me on Ko-fi](https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/compact/donate/kofi-singular-alt_vector.svg)](https://ko-fi.com/roundaround)

Sneak and use an item on a shelf to put just one of it on display instead of the whole stack. Use honeycomb on a shelf to seal it, like waxing a sign: nothing can be put on or taken off a sealed shelf, by hand or by hopper, until you scrape the wax off with an axe.

## Installing

Grab a build from [Modrinth](https://modrinth.com/mod/display-shelves) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/display-shelves). Fabric builds need [Fabric API](https://modrinth.com/mod/fabric-api). On a multiplayer server, only the server needs it; clients can join with or without it.

## Building from source

```sh
./gradlew build
```

Dev runs are per loader: `:fabric:runClient`, `:neoforge:runClient`, `:forge:runClient`, and the `runServer` equivalents. Game tests run with `./gradlew :fabric:runClientGameTests` and `:fabric:runServerGameTests`.

The build is an [Allay](https://github.com/Roundaround/allay) consumer and bundles [Trove](https://github.com/Roundaround/trove).

Shared code lives in `common/` and is added to each loader subproject via `srcDir`.

## Contributing

Issues and pull requests are welcome at [the issue tracker](https://github.com/Roundaround/mc-display-shelves/issues).

- Branch from `main`, which tracks the newest supported Minecraft version. Older lines live on their own version-named branches.
- Keep loader-agnostic code in `common/`; only genuinely loader-specific glue belongs in a loader subproject.
- Run `./gradlew build` plus the Fabric game tests before opening a PR, and add a changelog entry under `changelogs/` named for the version you're targeting.

## License

[MIT](LICENSE)
