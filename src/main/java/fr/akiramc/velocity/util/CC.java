package fr.akiramc.velocity.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class CC {
    public static final String AKIRA_PREFIX = "§6§lAKIRA";
    public static final String FRIEND_PREFIX = "§d§lAMIS";
    public static final String STAFF_PREFIX = "§c§lSTAFF";
    public static final String GUILDE_PREFIX = "§3§lGUILDE";

    public static Component prefix(String str, String basePrefix) {
        return parseText(basePrefix + " §7▎ §f" + str);
    }

    public static Component usage(String base, String params) {
        return parseText("§7┃ §7[§6!§7] §fMerci d'utiliser §6/§e" + base + " §7" + params);
    }

    public static Component parseText(String text) {
        return LegacyComponentSerializer.legacySection().deserialize(text);
    }

    public static String translateAlternateColorCodes(String textToTranslate) {
        char[] b = textToTranslate.toCharArray();

        for (int i = 0; i < b.length - 1; ++i) {
            if (b[i] == '&' && "0123456789AaBbCcDdEeFfKkLlMmNnOoRr".indexOf(b[i + 1]) > -1) {
                b[i] = 167;
                b[i + 1] = Character.toLowerCase(b[i + 1]);
            }
        }

        return new String(b);
    }
}
