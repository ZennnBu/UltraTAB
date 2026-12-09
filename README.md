# UltraTAB

All-in-one Paper server display and original built-in group/permission manager.

**Target:** Paper 1.21.11 · Java 25 · Gradle

## Implemented source modules

- YAML group and user storage, multiple group parents, inheritance cycle checks, priorities, prefixes/suffixes, wildcard/negative nodes in UltraTAB's own permission checks, and Bukkit permission attachments.
- Per-user permission nodes and group assignment commands.
- TAB header/footer, rank prefix/suffix and configurable rank icons (custom glyphs need a compatible resource pack).
- Animated text frames and built-in player/server placeholders.
- Sidebar scoreboard, BossBar, ActionBar, join/quit/death messages, join titles and chat formatting.
- Admin GUI at `/ultratab gui` with core display toggles and reload.
- `/ultratab debug` server metrics.
- `/ultratab leaderboard kills`, `/ultratab leaderboard deaths`, `/ultratab leaderboard mob-kills`.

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
- `/ultratab gui|reload|debug|leaderboard <type>`

## Important limitations / unfinished work

Some config templates are preparation only. Full image URL download and image-to-font resource-pack generation, Discord webhook delivery, advanced nametag teams and objective rendering, network-wide displays, full leaderboard holograms/GUI, full live config editor, and comprehensive animation/GUI editors are not complete yet.

Minecraft cannot display an arbitrary image URL directly in TAB or scoreboard text. Images require conversion into resource-pack font glyphs and client resource-pack acceptance.

UltraTAB's permission engine is an original implementation, not LuckPerms source code. Its own wildcard checks are implemented, but Bukkit permission attachments do not guarantee wildcard compatibility with every third-party plugin.

## Build

Use JDK 25 and run `gradle clean build`, or manually start the UltraTAB Build GitHub Actions workflow. The JAR is uploaded as the `UltraTAB` artifact.