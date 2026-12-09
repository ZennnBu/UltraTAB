package com.ultratab.animation;

import com.ultratab.UltraTAB;
import java.util.List;
import java.util.Locale;

/** Small tick-driven animation renderer. Animation frames are configured in animations.yml. */
public final class AnimationEngine {
    private final UltraTAB plugin;
    public AnimationEngine(UltraTAB plugin) { this.plugin = plugin; }

    public String render(String input) {
        if (input == null || input.isEmpty()) return "";
        String out = input;
        for (String name : plugin.animationsConfig().getConfigurationSection("animations").getKeys(false)) {
            String token = "<anim:" + name + ">";
            if (!out.contains(token)) continue;
            List<String> frames = plugin.animationsConfig().getStringList("animations." + name + ".frames");
            if (frames.isEmpty()) continue;
            long interval = Math.max(1, plugin.animationsConfig().getLong("animations." + name + ".interval-ticks", 5));
            long frame = (plugin.getServer().getCurrentTick() / interval) % frames.size();
            out = out.replace(token, frames.get((int) frame));
        }
        return out;
    }
}
