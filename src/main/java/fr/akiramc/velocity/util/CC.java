package fr.akiramc.velocity.util;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;

import java.util.List;

public class CC {
    public static final String AKIRA_PREFIX = "§6§lAKIRA";
    public static final String FRIEND_PREFIX = "§d§lAMIS";
    public static final String STAFF_PREFIX = "§c§lSTAFF";
    public static final String GUILDE_PREFIX = "§3§lGUILDE";

    public static Component prefix(String str, String basePrefix) {
        return parseText(basePrefix + " §f▎ §f" + str);
    }

    public static Component usage(String base, String params) {
        return parseText("§f▎ §7[§6!§7] §fMerci d'utiliser §6/§e" + base + " §7" + params);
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

    public static Component translate(Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return parseText(API.getTranslationHandler().getTranslation(profile, key, placeholders));
    }

    public static String translateText(Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getTranslation(profile, key, placeholders);
    }

    public static List<Component> translateList(Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getTranslations(profile, key, placeholders).stream()
                .map(CC::parseText).toList();
    }

    public static Component translate(String prefix, Player player, String key, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return prefix(API.getTranslationHandler().getTranslation(profile, key, placeholders), prefix);
    }

    public static Component translateOrDefault(Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return parseText(API.getTranslationHandler().getOrCreateTranslation(profile, key, defaultValue, placeholders));
    }

    public static Component translateOrDefaultText(Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getOrCreateTranslation(profile, key, defaultValue, placeholders);
    }

    public static List<Component> translateListOrDefault(Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return API.getTranslationHandler().getOrCreateTranslations(profile, key, defaultValue, placeholders)
                .stream().map(CC::parseText).toList();
    }

    public static Component translateOrDefault(String prefix, Player player, String key, String defaultValue, String... placeholders) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        return prefix(API.getTranslationHandler().getOrCreateTranslation(profile, key, defaultValue, placeholders), prefix);
    }
}
