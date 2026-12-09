# UltraTAB

All-in-one Paper server display and original built-in group/permission manager.

**Target:** Paper 1.21.11 · Java 25 · Gradle

## Implemented source modules

- YAML group and user storage, multiple group parents, inheritance cycle checks, priorities, prefixes/suffixes, wildcard/negative nodes in UltraTAB's own permission checks, and Bukkit permission attachments.
- Per-user permission nodes and group assignment commands.
- TAB header/footer profiles per world/group, rank prefix/suffix and configurable rank icons (custom glyphs need a compatible resource pack).
- Animated text frames and built-in player/server placeholders. Group prefix/suffix text can include animation tokens such as `<anim:rainbow>`.
- Sidebar scoreboard, configurable multi-profile BossBars (permission/world filters), ActionBar profiles, join/quit/death messages, scheduled join title sequences and chat formatting.
- Admin GUI at `/ultratab gui` with core display toggles and reload.
- `/ultratab debug` server metrics and `/ultratab validate` configuration diagnostics.
- `/ultratab leaderboard kills`, `/ultratab leaderboard deaths`, `/ultratab leaderboard mob-kills`.
- `/spawn` and `/setspawn`; per-player chat color and glowing-style formatting.

## Commands

- `/tb groupcreate <name>`
- `/tb group list`
- `/tb group <name> prefix set <priority> <text>`
- `/tb group <name> suffix set <priority> <text>`
- `/tb group <name> priority set <number>`
- `/tb group <name> permit give|remove|list [node]`
- `/tb group <name> pt set|remove|list [parent]`
- `/tb user <player> pt set|remove|list [group]`
- `/tb user <player> permit give|remove|list [node]`
- `/tb chat color <color> [glowing] <player>`
- `/ultratab gui|reload|debug|validate|leaderboard <type>`
- `/spawn` (all players), `/setspawn` (permission: `ultratab.setspawn`)

## TAB header/footer profiles\n\nEdit `profiles` in `tablist.yml`. Each profile may filter by `worlds` and `groups`, then define its own `header` and `footer` lists. The first matching profile is used.\n\n## BossBar profiles

Edit `plugins/UltraTAB/bossbar.yml`. Each entry under `bars` can have `enabled`, `title`, `color`, `style`, `progress`, `permission`, and `worlds`. Multiple enabled profiles may display together.

## Title sequences

Edit `titles.join.sequence` in `titles.yml`. Each list entry supports `title`, `subtitle`, `fade-in`, `stay`, `fade-out`, and `delay-ticks`. If the sequence is empty, the single configured join title is used.

## Important limitations / unfinished work

Full image URL download and image-to-font resource-pack generation, Discord webhook delivery, advanced nametag teams and objective rendering, network-wide displays, full leaderboard holograms/GUI, full live config editor, and comprehensive animation/GUI editors are not complete yet.

Minecraft cannot display an arbitrary image URL directly in TAB or scoreboard text. Images require conversion into resource-pack font glyphs and client resource-pack acceptance.

UltraTAB's permission engine is an original implementation, not LuckPerms source code. Its own wildcard checks are implemented, but Bukkit permission attachments do not guarantee wildcard compatibility with every third-party plugin.

## Build

Use JDK 25 and run `gradle clean build`, or manually start the UltraTAB Build GitHub Actions workflow. The JAR is uploaded as the `UltraTAB` artifact.
