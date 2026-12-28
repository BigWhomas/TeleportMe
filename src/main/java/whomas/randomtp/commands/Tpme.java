package whomas.randomtp.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import whomas.randomtp.plugin.AntiDeath;
import whomas.randomtp.plugin.MessageUtils;
import whomas.randomtp.plugin.TeleportMe;
import whomas.randomtp.plugin.TeleportUtils;

import static org.bukkit.potion.PotionEffectType.FIRE_RESISTANCE;

public class Tpme implements CommandExecutor {
	TeleportMe configGetter;

	public Tpme(TeleportMe plugin) {
		this.configGetter = plugin;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (cmd.getName().equalsIgnoreCase("tpme") && sender instanceof Player) {
			Player p = (Player) sender;
			Location ogloc = p.getLocation();
			String pworld = ogloc.getWorld().getName();
			String overworld = configGetter.getConfig().getString("Overworld", "world");
			String nether = configGetter.getConfig().getString("Nether", "world_nether");
			String end = configGetter.getConfig().getString("TheEnd", "world_the_end");
			if (configGetter.getConfig().getBoolean("TeleportsEnabled")) {
				if (label.equalsIgnoreCase("tpme")) {
					if (args.length == 0) {
						MessageUtils.send(p,"Invalid Arguments", NamedTextColor.RED);
						MessageUtils.send(p,"Please specify a command");
						MessageUtils.send(p,Component.text("Available Actions: ", NamedTextColor.WHITE).append(Component.text("Random, Temp, GoTemp, Back, Death, Coords, Reload", NamedTextColor.YELLOW)));
					}
					if (args.length > 0) {

//########################################################################################################################################################################################################
//Random TP
//########################################################################################################################################################################################################	

						if (args[0].equalsIgnoreCase("random")) {
							if (configGetter.getConfig().getBoolean("TpmeEnabled")) {
								if (p.hasPermission("player.TPME")) {
									
									if ( (pworld.equalsIgnoreCase(nether) && configGetter.getConfig().getBoolean("NetherTP")) || (pworld.equalsIgnoreCase(end) && configGetter.getConfig().getBoolean("EndTP")) || pworld.equalsIgnoreCase(overworld)) {
										MessageUtils.send(p,"Generating safe location");
										Location oldloc = p.getLocation();
										TeleportUtils.findSafeLocation(p, randomLocation -> {
											if (!p.isOnline()) return;
											if (randomLocation == null) {
											MessageUtils.send(p, "Unable to locate a safe RTP, please try again.", NamedTextColor.RED);
											return;
										}

											int CustomDelay = configGetter.getConfig().getInt("DelayTime");
											int WaitTime = CustomDelay / 20;
											int FireRes = configGetter.getConfig().getInt("FireResDuration", 200);
											MessageUtils.send(p,"Please Wait " + WaitTime + " Seconds");
											new BukkitRunnable() {
												public void run() {
													if (!p.isOnline()) return;
													p.teleport(randomLocation);
													if (pworld.equalsIgnoreCase(nether)) {
														p.addPotionEffect(new PotionEffect(FIRE_RESISTANCE, FireRes,0));
													}
													if (configGetter.getConfig().getBoolean("TeleportDistance")) {
														MessageUtils.send(p,"Teleport Successful, You have travelled " + (int) randomLocation.distance(oldloc) + " Blocks Away From Your Previous Location.");

													}
													if (p.hasPermission("player.GoBack")) {
														AntiDeath.back.put(p.getUniqueId(), oldloc);
														MessageUtils.send(p,"Do /tpme back to return to your previous location");
													}
												}
											}.runTaskLater(configGetter, CustomDelay);
										});
									}
									else {
										MessageUtils.send(p,"This command is not available within your world", NamedTextColor.RED);
									}


								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}
							} else {

								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Set Temp TP
//########################################################################################################################################################################################################		

						if (args[0].equalsIgnoreCase("temp")) {
							if (configGetter.getConfig().getBoolean("TPTempEnabled")) {
								if (p.hasPermission("player.TMP")) {
									if (AntiDeath.temploc.containsKey(p.getUniqueId())) {
										if (configGetter.getConfig().getBoolean("TmpSaved")) {
											MessageUtils.send(p,"Your one time teleport has been created.");
										}
									} else {
										MessageUtils.send(p,"Oops, this should not have happened, oh dear.", NamedTextColor.DARK_RED);
									}
								} else {
									MessageUtils.send(p,"You don't have permission to use this",  NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//TP to Temp
//########################################################################################################################################################################################################	

						if (args[0].equalsIgnoreCase("gotemp")) {
							if (configGetter.getConfig().getBoolean("TPTempEnabled")) {
								if (p.hasPermission("player.TPTemp")) {
									if (AntiDeath.temploc.containsKey(p.getUniqueId())) {
										if (configGetter.getConfig().getBoolean("TPTemp")) {
											MessageUtils.send(p,"Your one time teleport has been used.");
										}
										if (p.hasPermission("player.GoBack")) {
											AntiDeath.back.put(p.getUniqueId(), ogloc);
										}
										p.teleport(AntiDeath.temploc.get(p.getUniqueId()));
										AntiDeath.temploc.remove(p.getUniqueId());
									} else {
										MessageUtils.send(p,"You have no temporary location to teleport to.", NamedTextColor.RED);
									}
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//TP Death
//########################################################################################################################################################################################################	

						if (args[0].equalsIgnoreCase("death")) {
							if (configGetter.getConfig().getBoolean("TpdeathEnabled")) {
								if (p.hasPermission("player.TpDeath")) {
									if (AntiDeath.death.containsKey(p.getUniqueId())) {
										p.teleport(AntiDeath.death.get(p.getUniqueId()));
										AntiDeath.death.remove(p.getUniqueId());
										if (configGetter.getConfig().getBoolean("DisplayDeathloc")) {
											MessageUtils.send(p,"Returned to death location.");
										}
										return true;
									} else {
										if (configGetter.getConfig().getBoolean("DisplayDeathloc")) {
											MessageUtils.send(p,"You have no previous death locations.", NamedTextColor.RED);
										}
									}
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}
							} else {
								MessageUtils.send(p,"This command is currently disabled",  NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Return To Previous Location
//########################################################################################################################################################################################################
						if (args[0].equalsIgnoreCase("back")) {
							if (configGetter.getConfig().getBoolean("GobackEnabled")) {
								if (p.hasPermission("player.GoBack")) {
									if (AntiDeath.back.containsKey(p.getUniqueId())) {
										p.teleport(AntiDeath.back.get(p.getUniqueId()));
										AntiDeath.back.remove(p.getUniqueId());
										if (configGetter.getConfig().getBoolean("DisplaySuccess")) {
											MessageUtils.send(p,"Teleport Successful, You have travelled back to your previous location.");
										}
										return true;
									} else {
										if (configGetter.getConfig().getBoolean("DisplaySuccess")) {
											MessageUtils.send(p,"You have no previous teleport locations.", NamedTextColor.RED);
										}
									}
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}
							} else {
								MessageUtils.send(p,"This command is currently disabled",  NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Display Co-ords
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("coords")) {
							if (configGetter.getConfig().getBoolean("CoordsEnabled")) {
								if (p.hasPermission("player.Coords")) {
									World ogworl = p.getWorld();
									int x = ogloc.getBlockX();
									int y = ogloc.getBlockY();
									int z = ogloc.getBlockZ();
									Biome biome = ogworl.getBiome(x,y,z);
									String biomeName = biome.getKey().getKey().replace('_',' ');
									if (configGetter.getConfig().getBoolean("DisplayCoords")) {
										MessageUtils.send(p,Component.text("X: " + x + " " + "Y: " + y + " " + "Z: " + z, NamedTextColor.WHITE).append(Component.text(" Biome: " + biomeName,NamedTextColor.GREEN)));
									} else {

										MessageUtils.send(p,"Oops, this should not have happened, oh dear.", NamedTextColor.DARK_RED);
									}
								} else {
									MessageUtils.send(p,"You don't have permission to use this",  NamedTextColor.RED);
								}
							} else {

								MessageUtils.send(p,"This command is currently disabled",   NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Reload Main Config
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("reload")) {
							if (configGetter.getConfig().getBoolean("CFGReloadEnabled")) {
								if (p.hasPermission("player.ConfigReload")) {
									configGetter.reloadConfig();
									MessageUtils.send(p,"Main Config reloaded");
								} else {
									MessageUtils.send(p,"You don't have permission to use this",  NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled",    NamedTextColor.RED);
							}

						}

					}
				} else {
					MessageUtils.send(p,"This should never appear! Please raise a ticket on the GitHub ASAP!", NamedTextColor.DARK_RED);
				}
			} else {
				MessageUtils.send(p,"Teleport commands are currently disabled", NamedTextColor.RED);
			}

		}
		return true;
	}

}
