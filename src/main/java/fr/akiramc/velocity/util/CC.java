package fr.akiramc.velocity.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

public class CC {
    public static TextComponent.Builder prefix() {
        return prefix(NamedTextColor.DARK_GRAY);
    }

    public static TextComponent.Builder prefix(NamedTextColor color) {
        return Component.text().append(Component.text("┃ ", color, TextDecoration.BOLD));
    }

    public static TextComponent.Builder error(String text) {
        return Component.text().append(Component.text("┃ ", NamedTextColor.DARK_RED, TextDecoration.BOLD))
                .append(Component.text(text, NamedTextColor.RED));
    }

    public static Component fromLegacy(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize(text);
    }

    public static Component fromLegacyPrefix(String text) {
        return LegacyComponentSerializer.legacyAmpersand().deserialize("§8§l┃ §r" + text);
    }

    public static TextComponent.Builder modPrefix() {
        return Component.text().append(Component.text("┃ ", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text("Mod", NamedTextColor.YELLOW, TextDecoration.BOLD))
                .append(Component.text(" » ", NamedTextColor.GRAY));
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
