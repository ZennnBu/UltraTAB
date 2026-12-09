package com.ultratab.gui;

import com.ultratab.UltraTAB;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.List;

public final class AdminGUI implements Listener {
 private static final String TITLE="§8UltraTAB • Control Panel";
 private final UltraTAB plugin;
 public AdminGUI(UltraTAB plugin){this.plugin=plugin;}
 public void open(Player p){Inventory i=Bukkit.createInventory(null,27,TITLE);i.setItem(10,item(Material.PAPER,"§eScoreboard"));i.setItem(12,item(Material.NAME_TAG,"§bTab List"));i.setItem(14,item(Material.BEACON,"§6BossBar"));i.setItem(16,item(Material.BLAZE_POWDER,"§dActionBar"));i.setItem(22,item(Material.LIME_DYE,"§aReload Configuration"));p.openInventory(i);}
 private ItemStack item(Material m,String name){ItemStack s=new ItemStack(m);ItemMeta x=s.getItemMeta();x.setDisplayName(name);x.setLore(List.of("§7Click to manage"));s.setItemMeta(x);return s;}
 @EventHandler public void click(InventoryClickEvent e){if(!TITLE.equals(e.getView().getTitle()))return;e.setCancelled(true);if(!(e.getWhoClicked() instanceof Player p)||!p.hasPermission("ultratab.gui"))return;String path=switch(e.getRawSlot()){case 10->"displays.scoreboard.enabled";case 12->"displays.tab.enabled";case 14->"displays.bossbar.enabled";case 16->"actionbar.enabled";default->null;};if(e.getRawSlot()==22){plugin.reloadAll();p.sendMessage("§aUltraTAB reloaded.");}
 else if(e.getRawSlot()==16){boolean enabled=!plugin.getConfig().getBoolean("displays.actionbar.enabled",false);plugin.setActionbarEnabled(enabled);plugin.reloadAll();p.sendMessage("§aActionBar enabled = "+enabled);}
 else if(path!=null){plugin.getConfig().set(path,!plugin.getConfig().getBoolean(path));plugin.saveConfig();plugin.refreshDisplays();p.sendMessage("§a"+path+" = "+plugin.getConfig().getBoolean(path));}p.closeInventory();}
}
