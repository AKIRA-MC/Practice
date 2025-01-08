package fr.akiramc.practice.tablist.utils;

import lombok.experimental.UtilityClass;
import org.bukkit.ChatColor;

@UtilityClass
public class StringUtils {
    public String[] split(String text) {
        if (text.length() <= 16) {
            return new String[]{text, ""};
        }

        String prefix = text.substring(0, 16);
        String suffix;

        if (prefix.charAt(15) == ChatColor.COLOR_CHAR || prefix.charAt(15) == '&') {
            prefix = prefix.substring(0, 15);
            suffix = text.substring(15);
        } else if (prefix.charAt(14) == ChatColor.COLOR_CHAR || prefix.charAt(14) == '&') {
            prefix = prefix.substring(0, 14);
            suffix = text.substring(14);
        } else {
            var lastColor = ChatColor.getLastColors(prefix);
            suffix = lastColor + text.substring(16);
        }

        if (suffix.length() > 16) {
            suffix = suffix.substring(0, 16);
        }

        return new String[]{prefix, suffix};
    }

    public net.md_5.bungee.api.ChatColor getLastColors(String input) {
        String prefixColor = ChatColor.getLastColors(color(input));

        if (prefixColor.isEmpty()) {
            return null;
        }

        net.md_5.bungee.api.ChatColor color;
        ChatColor bukkitColor = ChatColor.getByChar(prefixColor.substring(prefixColor.length() - 1).charAt(0));
        if (bukkitColor == null) {
            return null;
        }
        color = bukkitColor.asBungee();
        return color;
    }

    public String color(String text) {
        if (text == null) {
            return "";
        }

        text = ChatColor.translateAlternateColorCodes('&', text);
        return text;
    }
}