package whomas.randomtp.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import whomas.randomtp.configs.WarpConfig;
import whomas.randomtp.plugin.MessageUtils;
import whomas.randomtp.plugin.TeleportMe;

import java.util.Objects;
import java.util.Set;

public class Warp implements CommandExecutor {
	TeleportMe configGetter;

	public Warp(TeleportMe plugin) {
		this.configGetter = plugin;
	}

	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (!(sender instanceof Player))
			return true;
		{
			Player p = (Player) sender;
			if (configGetter.getConfig().getBoolean("WarpsEnabled")) {
				if (label.equalsIgnoreCase("warp")) {
					if (args.length == 0) {
						MessageUtils.send(p,"Invalid Arguments", NamedTextColor.RED);
						MessageUtils.send(p,"Please specify an action");
						MessageUtils.send(p, Component.text("Available Actions: ", NamedTextColor.WHITE).append(Component.text("Set, List, Go, Delete, Reload", NamedTextColor.YELLOW)));
					}

//########################################################################################################################################################################################################
//Set Warp
//########################################################################################################################################################################################################			

					if (args.length > 0) {
						if (args[0].equalsIgnoreCase("set")) {
							if (configGetter.getConfig().getBoolean("SetWarpEnabled")) {
								if (p.hasPermission("player.SetWarp")) {
									if (args.length == 2) {
										String warpname = args[1].toLowerCase();
										WarpConfig.get().set("Warps" + "." + warpname, p.getLocation());
										WarpConfig.save();
										if (configGetter.getConfig().getBoolean("DisplayWarpSet")) {
											MessageUtils.send(p,"A Warp Has Been Created Called: " + warpname);
										}

									} else {
										MessageUtils.send(p,"Please enter a name for the warp", NamedTextColor.RED);
									}
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//List Warps
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("list")) {
							if (WarpConfig.get().contains("Warps")) {
								if (p.hasPermission("player.ListWarps")) {
									Set<String> playerHouses = Objects.requireNonNull(WarpConfig.get().getConfigurationSection("Warps"))
											.getKeys(false);

									MessageUtils.send(p,"Warps Found: " + playerHouses);
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}
							}

							else {
								MessageUtils.send(p,"No Warps Were Found", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Go Warp
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("go")) {
							if (configGetter.getConfig().getBoolean("GoWarpEnabled")) {
								if (p.hasPermission("player.GoWarp")) {
									if (args.length == 2) {
										String warpname = args[1].toLowerCase();
										Location location = (Location) WarpConfig.get().get("Warps" + "." + warpname);
										if (location == null) {
											if (configGetter.getConfig().getBoolean("NoWarp")) {
												MessageUtils.send(p,"This warp does not exist", NamedTextColor.RED);
											}

											return true;
										}

										p.teleport(location);
										if (configGetter.getConfig().getBoolean("GoWarp")) {
											MessageUtils.send(p,"Successfully sent to: " + warpname);
										}

									} else {
										MessageUtils.send(p,"Please enter the name of the warp", NamedTextColor.RED);
									}
									return true;
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Delete Warps
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("delete")) {
							if (configGetter.getConfig().getBoolean("DelWarpEnabled")) {
								if (p.hasPermission("player.DelWarp")) {
									if (args.length == 2) {
										String warpname = args[1].toLowerCase();
										Location location = (Location) WarpConfig.get().get("Warps" + "." + warpname);
										if (location == null) {
											if (configGetter.getConfig().getBoolean("NoWarp")) {
												MessageUtils.send(p,"No warp of that name found", NamedTextColor.RED);
											}

											return true;
										}

										WarpConfig.get().set("Warps" + "." + warpname, null);
										WarpConfig.save();
										if (configGetter.getConfig().getBoolean("DelWarp")) {
											MessageUtils.send(p,"Warp successfully removed");
										}

									} else {
										MessageUtils.send(p,"Please enter the name of the warp", NamedTextColor.RED);
									}
									return true;
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Reload Warp Config
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("reload")) {
							if (configGetter.getConfig().getBoolean("CFGReloadEnabled")) {
								if (p.hasPermission("player.ConfigReload")) {
									WarpConfig.reload();
									MessageUtils.send(p,"Warp Config reloaded");
								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}

							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}
						} 

					}

				} else {
					MessageUtils.send(p,"This should never appear! Please raise a ticket on the GitHub ASAP!", NamedTextColor.DARK_RED);
				}
			} else {
				MessageUtils.send(p,"Warp commands are currently disabled", NamedTextColor.RED);
			}

		}

		return true;
	}
}