package whomas.randomtp.commands;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import whomas.randomtp.configs.CustomConfig;
import whomas.randomtp.plugin.MessageUtils;
import whomas.randomtp.plugin.TeleportMe;

import java.util.Objects;
import java.util.Set;

public class Home implements CommandExecutor {
	TeleportMe configGetter;

	public Home(TeleportMe plugin) {
		this.configGetter = plugin;
	}

	
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
		if (!(sender instanceof Player))
			return true;
		{
			Player p = (Player) sender;
			String uuid = p.getUniqueId().toString();
			boolean huuid = CustomConfig.get().contains(uuid);
			Integer housenum = configGetter.getConfig().getInt("HouseAmount");
			if (configGetter.getConfig().getBoolean("HomesEnabled")) {
				if (label.equalsIgnoreCase("home")) {
					if (args.length == 0) {
						MessageUtils.send(p,"Invalid Arguments", NamedTextColor.RED);
						MessageUtils.send(p,"Please specify an action");
						MessageUtils.send(p, Component.text("Available Actions: ", NamedTextColor.WHITE).append(Component.text("Set, List, Go, Delete, Reload", NamedTextColor.YELLOW)));
					}

//########################################################################################################################################################################################################
//Set Homes
//########################################################################################################################################################################################################			

					if (args.length > 0) {
						if (args[0].equalsIgnoreCase("set")) {
							if (configGetter.getConfig().getBoolean("SetHomeEnabled")) {
								if (p.hasPermission("player.SetHome")) {
									if (args.length == 2) {
										if (huuid) {
											Set<String> playerHouses = Objects.requireNonNull(CustomConfig.get().getConfigurationSection(uuid))
													.getKeys(false);
											if (playerHouses.size() < housenum) {
												String homename = args[1].toLowerCase();
												CustomConfig.get().set(p.getUniqueId() + "." + homename,
														p.getLocation());
												CustomConfig.save();
												if (configGetter.getConfig().getBoolean("DisplayHomeSet")) {
													MessageUtils.send(p,"A Home Has Been Created Called: " + homename);
												}
											} else {
												MessageUtils.send(p,"You already have the max number of homes", NamedTextColor.RED);
											}
										}
										if (!huuid) {
											String homename = args[1].toLowerCase();
											CustomConfig.get().set(p.getUniqueId() + "." + homename, p.getLocation());
											CustomConfig.save();
											if (configGetter.getConfig().getBoolean("DisplayHomeSet")) {
												MessageUtils.send(p,"A Home Has Been Created Called: " + homename);
											}
										}

									} else {
										MessageUtils.send(p,"Please enter a valid name for your house", NamedTextColor.RED);

									}

								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}
							} else {
								MessageUtils.send(p,"This command is currently disabled", NamedTextColor.RED);
							}

						}

//########################################################################################################################################################################################################
//List Homes
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("list")) {
							if (CustomConfig.get().contains(uuid)) {
								Set<String> playerHouses = Objects.requireNonNull(CustomConfig.get().getConfigurationSection(uuid))
										.getKeys(false);
								if (p.hasPermission("player.ListHomes")) {

									MessageUtils.send(p,"Homes Found: " + playerHouses);

								} else {
									MessageUtils.send(p,"You don't have permission to use this", NamedTextColor.RED);
								}
							} else {
								MessageUtils.send(p,"You Have No Current Homes", NamedTextColor.RED);
							}
						}

//########################################################################################################################################################################################################
//Go Home
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("go")) {
							if (configGetter.getConfig().getBoolean("GoHomeEnabled")) {
								if (p.hasPermission("player.GoHome")) {
									if (args.length == 2) {
										String homename = args[1].toLowerCase();
										Location location = (Location) CustomConfig.get()
												.get(p.getUniqueId() + "." + homename);
										if (location == null) {
											if (configGetter.getConfig().getBoolean("NoHome")) {
												MessageUtils.send(p,"You currently have no home location set under that name", NamedTextColor.RED);
											}

											return true;
										}

										p.teleport(location);
										if (configGetter.getConfig().getBoolean("GoHome")) {
											MessageUtils.send(p,"Successfully sent home");
										}

									} else {
										MessageUtils.send(p,"Please enter the name of the home", NamedTextColor.RED);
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
//Delete Home
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("delete")) {
							if (configGetter.getConfig().getBoolean("DelHomeEnabled")) {
								if (p.hasPermission("player.DelHome")) {
									if (args.length == 2) {
										String homename = args[1].toLowerCase();
										Location location = (Location) CustomConfig.get()
												.get(p.getUniqueId() + "." + homename);
										if (location == null) {
											if (configGetter.getConfig().getBoolean("NoHome")) {
												MessageUtils.send(p,"No home of that name found", NamedTextColor.RED);
											}

											return true;
										}

										CustomConfig.get().set(uuid + "." + homename, null);
										CustomConfig.save();
										if (configGetter.getConfig().getBoolean("DelHome")) {
											MessageUtils.send(p,"Home successfully removed");
										}

									} else {
										MessageUtils.send(p,"Please enter the name of the home", NamedTextColor.RED);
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
//Reload Homes Config
//########################################################################################################################################################################################################

						if (args[0].equalsIgnoreCase("reload")) {
							if (configGetter.getConfig().getBoolean("CFGReloadEnabled")) {
								if (p.hasPermission("player.ConfigReload")) {
									CustomConfig.reload();
									MessageUtils.send(p,"Home Config reloaded");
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
				MessageUtils.send(p,"Home commands are currently disabled", NamedTextColor.RED);
			}

		}

		return true;
	}
}