package whomas.randomtp.commands;

import java.util.*;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import whomas.randomtp.configs.WarpConfig;

public class WarpTabComplete implements TabCompleter {

	@Override
	public  List<String> onTabComplete( CommandSender sender,  Command command, String alias,  String[] args) {
		if(args.length == 1) {
			List<String> parameters = new ArrayList<>();
			String[] tabcomplete = {"set", "go", "list", "delete", "reload"};
			Collections.addAll(parameters, tabcomplete);
		return parameters;
		}

		if(args.length == 2 && (args[0].equalsIgnoreCase("go") || (args[0].equalsIgnoreCase("delete") && sender.hasPermission("player.DelWarp")))) {
			if(!(sender instanceof Player)){
				return Collections.emptyList();
			}


			if (!WarpConfig.get().contains("Warps")) {
				return Collections.emptyList();
			}

			List<String> parameters = new ArrayList<>();
			Set<String> serverWarps = Objects.requireNonNull(WarpConfig.get().getConfigurationSection("Warps")).getKeys(false);
			parameters.addAll(serverWarps);
			return parameters;
		}

		return Collections.emptyList();
	}
		
}
