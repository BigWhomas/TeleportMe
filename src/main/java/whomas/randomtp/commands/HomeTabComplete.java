package whomas.randomtp.commands;

import java.util.*;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import whomas.randomtp.configs.CustomConfig;

public class HomeTabComplete implements TabCompleter {

	@Override
	public  List<String> onTabComplete( CommandSender sender,  Command command, String alias,  String[] args) {

		if(args.length == 1) {
			List<String> parameters = new ArrayList<>();
			String[] tabcomplete = {"set", "go", "list", "delete", "reload"};
			Collections.addAll(parameters, tabcomplete);
		return parameters;
		}

		if(args.length == 2 && (args[0].equalsIgnoreCase("go") || args[0].equalsIgnoreCase("delete"))) {
			if(!(sender instanceof Player)){
				return Collections.emptyList();
			}

			Player p = (Player) sender;
			String uuid = p.getUniqueId().toString();

			if (!CustomConfig.get().contains(uuid)) {
				return Collections.emptyList();
			}

			List<String> parameters = new ArrayList<>();
			Set<String> playerHouses = Objects.requireNonNull(CustomConfig.get().getConfigurationSection(uuid)).getKeys(false);
			parameters.addAll(playerHouses);
			return parameters;
		}
		return Collections.emptyList();
	}
		
}
