# UltraTAB

All-in-one Paper server display and original built-in group/permission manager.

**Target:** Paper 1.21.11 · Java 25 · Gradle

## Current implementation

- Built-in YAML group/permission engine with parent inheritance, wildcard and negative nodes, and Bukkit permission attachments.
- TAB header/footer and player-list prefix/suffix.
- Animated text frames, placeholders, sidebar scoreboard, BossBar and ActionBar.
- Chat format, join/quit messages, death messages and join titles.
- `/ultratab gui` control panel for core display toggles and configuration reload.
- Analytics service and built-in player/server statistics placeholders.
- Vanilla-statistics leaderboard service for kills, deaths and mob kills.
- Separate configuration templates for images, resource packs, themes, Discord webhook settings, chat, actionbar, objectives, nametags and leaderboards.

## Important status notes

Some configuration files are preparation only; they do not mean the related full feature is complete. Automatic image-to-font/resource-pack generation, Discord webhook delivery, advanced nametag teams/objective rendering, network-wide displays, full leaderboard GUI/holograms, and comprehensive editor screens remain unfinished.

Minecraft cannot display an arbitrary image URL directly in TAB or scoreboard text. Image rendering requires generating a resource pack with font glyphs and players accepting that pack.

## Build

Run `gradle clean build` with JDK 25, or manually start the UltraTAB Build GitHub Actions workflow. The JAR is uploaded as the `UltraTAB` artifact.