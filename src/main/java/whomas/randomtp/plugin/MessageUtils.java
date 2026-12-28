package whomas.randomtp.plugin;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;

import java.util.Locale;

public class MessageUtils {
    private static TeleportMe plugin;

    public static void init(TeleportMe mainPlugin) {
        plugin = mainPlugin;
    }
    private static NamedTextColor parseColor(String name, NamedTextColor fallback) {
        if (name == null) {
            return fallback;
        }
        NamedTextColor color = NamedTextColor.NAMES.value(name.toLowerCase(Locale.ROOT));
        if (color == null) {
            return fallback;
        }
        return color;
    }

    public static void send(CommandSender target, String message, NamedTextColor color) {
        send(target, Component.text(message, color));
    }
    public static void send(CommandSender target, Component message){
        String prefix = plugin.getConfig().getString("Prefix", "[TPME] ");
        NamedTextColor prefixColor = parseColor(plugin.getConfig().getString("PrefixColour", "GOLD"), NamedTextColor.GOLD);
        Component fullMessage = Component.text(prefix, prefixColor).append(message);
        target.sendMessage(fullMessage);
    }

    public static void send(CommandSender target, String message) {
        NamedTextColor msgColor = parseColor(plugin.getConfig().getString("MessageColour", "WHITE"), NamedTextColor.WHITE);
        send(target, message, msgColor);
    }
}

