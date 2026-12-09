# UltraTAB

All-in-one Paper server display and original built-in group/permission manager.

Target: Paper 1.21.11, Java 25, Gradle.

Build with `gradle clean build` or GitHub Actions. Download the JAR from the UltraTAB Build workflow artifact.

Initial implementation includes YAML-backed groups, parent inheritance with cycle prevention, wildcard and negative group permission nodes, Bukkit permission attachments, tab header/footer, player-list prefix/suffix, sidebar scoreboard, optional bossbar/actionbar, chat formatting, and join/quit messages.

Additional planned modules are staged for implementation; config switches are placeholders until each module is completed and tested.
