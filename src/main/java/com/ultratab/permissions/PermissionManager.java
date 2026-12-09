package com.ultratab.permissions;

import com.ultratab.UltraTAB;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionAttachment;
import org.bukkit.configuration.file.YamlConfiguration;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** Original YAML-backed permission and group inheritance engine. */
public final class PermissionManager {
    private final UltraTAB plugin;
    private final File groupFile, userFile;
    private YamlConfiguration groups, users;
    private final Map<UUID, PermissionAttachment> attachments = new ConcurrentHashMap<>();

    public PermissionManager(UltraTAB plugin) {
        this.plugin = plugin;
        groupFile = new File(plugin.getDataFolder(), "groups.yml");
        userFile = new File(plugin.getDataFolder(), "users.yml");
    }

    public void load() {
        groups = YamlConfiguration.loadConfiguration(groupFile);
        users = YamlConfiguration.loadConfiguration(userFile);
        if (!groups.contains("groups.default")) {
            groups.set("groups.default.priority", 0);
            groups.set("groups.default.prefix", "&7");
            groups.set("groups.default.suffix", "");
            groups.set("groups.default.parents", List.of());
            groups.set("groups.default.permissions", new ArrayList<>());
        }
        save();
        for (Player player : Bukkit.getOnlinePlayers()) apply(player);
    }

    public void save() {
        try { groups.save(groupFile); users.save(userFile); }
        catch (IOException ex) { plugin.getLogger().severe("Permission data save failed: " + ex.getMessage()); }
    }

    public boolean hasGroup(String name) {
        return name != null && groups.contains("groups." + name.toLowerCase(Locale.ROOT));
    }
    public Set<String> groupNames() {
        var section = groups.getConfigurationSection("groups");
        return section == null ? Set.of() : section.getKeys(false);
    }
    public boolean createGroup(String name) {
        if (name == null || !name.matches("[A-Za-z0-9_-]{1,32}")) return false;
        String group = name.toLowerCase(Locale.ROOT);
        if (hasGroup(group)) return false;
        groups.set("groups." + group + ".priority", 0);
        groups.set("groups." + group + ".prefix", "");
        groups.set("groups." + group + ".suffix", "");
        groups.set("groups." + group + ".parents", List.of("default"));
        groups.set("groups." + group + ".permissions", new ArrayList<>());
        save();
        return true;
    }
    public boolean removeGroup(String name) {
        String group = name.toLowerCase(Locale.ROOT);
        if (group.equals("default") || !hasGroup(group)) return false;
        groups.set("groups." + group, null);
        for (String other : groupNames()) {
            List<String> parents = groups.getStringList("groups." + other + ".parents");
            parents.removeIf(group::equalsIgnoreCase);
            groups.set("groups." + other + ".parents", parents);
        }
        for (String id : users.getKeys(false)) {
            List<String> parents = users.getStringList(id + ".parents");
            parents.removeIf(group::equalsIgnoreCase);
            if (parents.isEmpty()) parents.add("default");
            users.set(id + ".parents", parents);
        }
        save(); reapplyAll();
        return true;
    }
    public List<String> parents(String group) {
        return groups.getStringList("groups." + group.toLowerCase(Locale.ROOT) + ".parents");
    }
    private boolean reaches(String from, String target, Set<String> seen) {
        if (!seen.add(from)) return false;
        if (from.equals(target)) return true;
        for (String parent : parents(from)) if (reaches(parent.toLowerCase(Locale.ROOT), target, seen)) return true;
        return false;
    }
    public boolean setParent(String child, String parent) {
        child = child.toLowerCase(Locale.ROOT); parent = parent.toLowerCase(Locale.ROOT);
        if (!hasGroup(child) || !hasGroup(parent) || child.equals(parent) || reaches(parent, child, new HashSet<>())) return false;
        List<String> list = parents(child);
        if (!list.contains(parent)) list.add(parent);
        groups.set("groups." + child + ".parents", list);
        save(); reapplyAll(); return true;
    }
    public boolean removeParent(String child, String parent) {
        child = child.toLowerCase(Locale.ROOT);
        List<String> list = parents(child);
        boolean changed = list.removeIf(parent::equalsIgnoreCase);
        if (list.isEmpty() && !child.equals("default")) list.add("default");
        groups.set("groups." + child + ".parents", list);
        save(); reapplyAll(); return changed;
    }
    public List<String> userParents(UUID id) {
        List<String> list = users.getStringList(id + ".parents");
        return list.isEmpty() ? List.of("default") : list;
    }
    public boolean setUserParent(UUID id, String group) {
        if (!hasGroup(group)) return false;
        List<String> list = new ArrayList<>(userParents(id));
        if (!list.contains(group.toLowerCase(Locale.ROOT))) list.add(group.toLowerCase(Locale.ROOT));
        list.remove("default");
        users.set(id + ".parents", list);
        save(); reapply(id); return true;
    }
    public boolean removeUserParent(UUID id, String group) {
        List<String> list = new ArrayList<>(userParents(id));
        boolean changed = list.removeIf(group::equalsIgnoreCase);
        if (list.isEmpty()) list.add("default");
        users.set(id + ".parents", list);
        save(); reapply(id); return changed;
    }
    public List<String> userPermissions(UUID id) { return users.getStringList(id + ".permissions"); }
    public void setUserPermission(UUID id, String node, boolean allowed) {
        String clean = node.toLowerCase(Locale.ROOT);
        List<String> list = new ArrayList<>(userPermissions(id));
        list.removeIf(value -> value.replaceFirst("^-", "").equalsIgnoreCase(clean));
        list.add(allowed ? clean : "-" + clean);
        users.set(id + ".permissions", list);
        save(); reapply(id);
    }
    public String getPrimaryGroup(UUID id) {
        return userParents(id).stream().filter(this::hasGroup)
            .max(Comparator.comparingInt(g -> groups.getInt("groups." + g + ".priority"))).orElse("default");
    }
    private void collectMeta(String group, String key, Map<String, Integer> candidates, Set<String> seen) {
        group = group.toLowerCase(Locale.ROOT);
        if (!seen.add(group) || !hasGroup(group)) return;
        String value = groups.getString("groups." + group + "." + key, "");
        if (!value.isEmpty()) {
            int priority = groups.getInt("groups." + group + "." + key + "-priority",
                    groups.getInt("groups." + group + ".priority", 0));
            candidates.put(group, priority);
        }
        for (String parent : parents(group)) collectMeta(parent, key, candidates, seen);
    }
    private String meta(UUID id, String key) {
        Map<String, Integer> candidates = new HashMap<>();
        for (String group : userParents(id)) collectMeta(group, key, candidates, new HashSet<>());
        return candidates.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(entry -> groups.getString("groups." + entry.getKey() + "." + key, "")).orElse("");
    }
    public String getPrefix(UUID id) { return meta(id, "prefix"); }
    public String getSuffix(UUID id) { return meta(id, "suffix"); }
    public String getPrefixForGroup(String group) {
        return groups.getString("groups." + group.toLowerCase(Locale.ROOT) + ".prefix", "");
    }
    public String getSuffixForGroup(String group) {
        return groups.getString("groups." + group.toLowerCase(Locale.ROOT) + ".suffix", "");
    }
    public void setMeta(String group, String key, String value) {
        setMeta(group, key, value, getPriority(group));
    }
    public void setMeta(String group, String key, String value, int priority) {
        String path = "groups." + group.toLowerCase(Locale.ROOT) + ".";
        groups.set(path + key, value);
        groups.set(path + key + "-priority", priority);
        save(); reapplyAll();
    }
    public int getPriority(String group) { return groups.getInt("groups." + group.toLowerCase(Locale.ROOT) + ".priority", 0); }
    public void setPriority(String group, int priority) {
        groups.set("groups." + group.toLowerCase(Locale.ROOT) + ".priority", priority);
        save(); reapplyAll();
    }
    public List<String> permissions(String group) {
        return groups.getStringList("groups." + group.toLowerCase(Locale.ROOT) + ".permissions");
    }
    public void permission(String group, String node, boolean add) {
        String path = "groups." + group.toLowerCase(Locale.ROOT) + ".permissions";
        List<String> list = new ArrayList<>(groups.getStringList(path));
        list.removeIf(value -> value.replaceFirst("^-", "").equalsIgnoreCase(node.replaceFirst("^-", "")));
        if (add) list.add(node.toLowerCase(Locale.ROOT));
        groups.set(path, list); save(); reapplyAll();
    }
    private void collect(String group, Map<String, Boolean> out, Set<String> seen) {
        group = group.toLowerCase(Locale.ROOT);
        if (!seen.add(group) || !hasGroup(group)) return;
        for (String parent : parents(group)) collect(parent, out, seen);
        for (String raw : permissions(group)) {
            boolean allow = !raw.startsWith("-");
            String node = (allow ? raw : raw.substring(1)).toLowerCase(Locale.ROOT);
            out.put(node, allow);
        }
    }
    public boolean hasPermission(UUID id, String node) {
        Map<String, Boolean> map = new HashMap<>();
        for (String group : userParents(id)) collect(group, map, new HashSet<>());
        for (String raw : userPermissions(id)) {
            boolean allow = !raw.startsWith("-");
            map.put((allow ? raw : raw.substring(1)).toLowerCase(Locale.ROOT), allow);
        }
        String current = node.toLowerCase(Locale.ROOT);
        if (map.containsKey(current)) return map.get(current);
        while (current.contains(".")) {
            current = current.substring(0, current.lastIndexOf('.'));
            if (map.containsKey(current + ".*")) return map.get(current + ".*");
        }
        return map.getOrDefault("*", false);
    }
    public void apply(Player player) {
        PermissionAttachment old = attachments.remove(player.getUniqueId());
        if (old != null) player.removeAttachment(old);
        PermissionAttachment attachment = player.addAttachment(plugin);
        attachments.put(player.getUniqueId(), attachment);
        Map<String, Boolean> merged = new LinkedHashMap<>();
        for (String group : userParents(player.getUniqueId())) collect(group, merged, new HashSet<>());
        for (String raw : userPermissions(player.getUniqueId())) {
            boolean allow = !raw.startsWith("-");
            merged.put((allow ? raw : raw.substring(1)).toLowerCase(Locale.ROOT), allow);
        }
        merged.forEach(attachment::setPermission);
        player.recalculatePermissions();
    }
    public void unapply(Player player) {
        PermissionAttachment attachment = attachments.remove(player.getUniqueId());
        if (attachment != null) player.removeAttachment(attachment);
    }
    private void reapply(UUID id) { Player player = Bukkit.getPlayer(id); if (player != null) apply(player); }
    private void reapplyAll() { for (Player player : Bukkit.getOnlinePlayers()) apply(player); }
}
