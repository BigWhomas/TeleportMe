package whomas.randomtp.plugin;

import java.util.HashMap;
import java.util.UUID;

import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class AntiDeath implements Listener {
	public static HashMap<UUID, Location> back = new HashMap<>();
	public static HashMap<UUID, Location> death = new HashMap<>();
	public static HashMap<UUID, Location> temploc = new HashMap<>();
	public static HashMap<UUID, UUID> tpaloc = new HashMap<>();
	TeleportMe configGetter;
	public AntiDeath(TeleportMe plugin) {
		plugin.getServer().getPluginManager().registerEvents(this, plugin);
		this.configGetter = plugin;
	}

	@EventHandler
	public void onTPME(PlayerCommandPreprocessEvent event) {
		Player player = event.getPlayer();
		if(event.getMessage().equalsIgnoreCase("/tpme random")) {
			if(configGetter.getConfig().getBoolean("TpmeEnabled")) {
				if (player.hasPermission("player.TPME")) {
					back.remove(player.getUniqueId());
					if (event.getPlayer().getVelocity().getY() < 0) {
						back.put(player.getUniqueId(), player.getLocation());
					}
				}
			}
		}
	}
	
	@EventHandler
	public void onDeath(PlayerDeathEvent event) {
		if(configGetter.getConfig().getBoolean("TpdeathEnabled")) {
			Player player = event.getEntity();
			death.put(player.getUniqueId(), player.getLocation());
		}
			
	}
	
	@EventHandler
	public void onRespawn(PlayerRespawnEvent event) {
		Player player = event.getPlayer();
		if(configGetter.getConfig().getBoolean("TpdeathEnabled")) {
			if (player.hasPermission("player.TpDeath")) {
				if(configGetter.getConfig().getBoolean("AnnounceDeathloc")) {
					MessageUtils.send(player,"Your death location has been saved, do /tpme death to return to it.");
					}
				}
		
			}
		
		}
	@EventHandler
	public void onCommand(PlayerCommandPreprocessEvent event) {
		Player player = event.getPlayer();
		if(configGetter.getConfig().getBoolean("TPTempEnabled") && event.getMessage().equalsIgnoreCase("/tpme temp") && player.hasPermission("player.TMP")) {
			temploc.put(player.getUniqueId(), player.getLocation());
			back.remove(player.getUniqueId());
		}
	}
	
	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		if (!configGetter.getConfig().isSet("Version")) {
			if (player.hasPermission("player.UpdateWarning")) {
				if (configGetter.getConfig().getBoolean("ConfigUpdate")) {
					MessageUtils.send(player,"Please delete the main config and restart as your config can not be verified", NamedTextColor.DARK_RED);
				}
			}
		} else {
			if (configGetter.getConfig().getInt("Version") < 210) {
				if (player.hasPermission("player.UpdateWarning")) {
					if (configGetter.getConfig().getBoolean("ConfigUpdate")) {
						MessageUtils.send(player,"Please delete the main config and restart as you may be using an older version which could cause errors", NamedTextColor.DARK_RED);
					}
				}
			} else {
				if (player.hasPermission("player.UpdateWarning")) {
					if (configGetter.getConfig().getBoolean("ConfigUpdate")) {
						MessageUtils.send(player,"TeleportMe & its config are up to date, to disable this message set ConfigUpdate to false in the config");
					}
				}
			}
		}

	}

}

