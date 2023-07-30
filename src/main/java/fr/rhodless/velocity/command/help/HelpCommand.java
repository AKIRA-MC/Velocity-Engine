package fr.rhodless.velocity.command.help;

import com.google.common.base.Strings;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.command.executor.HelpData;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class HelpCommand {
    public static final int ELEMENTS_PER_PAGE = 5;

    private final MainCommand mainCommand;
    private final List<HelpData> helpData;

    public int getTotalPages() {
        return (int) Math.ceil((double) helpData.size() / ELEMENTS_PER_PAGE);
    }

    public void display(Player player, String command, int page) {
        List<HelpData> subCommands = new ArrayList<>(this.helpData).subList((page - 1) * ELEMENTS_PER_PAGE, Math.min(page * ELEMENTS_PER_PAGE, this.helpData.size()));

        player.sendMessage(CC.fromLegacy(" "));
        player.sendMessage(CC.fromLegacy(" §6§l┃§e §lAide§7 » §f" + mainCommand.displayName()));
        player.sendMessage(CC.fromLegacy(" "));

        for (HelpData helpData : subCommands) {
            Method method = helpData.getMethod();
            SubCommand subCommand = helpData.getSubCommand();

            TextComponent.Builder component = Component.text().append(CC.fromLegacy(" §f▪ §6/§e" + command + " " + subCommand.names()[0] + "§7" + getParameters(method)));
            if (!subCommand.description().equals("")) {
                component.append(CC.fromLegacy(" §8- §f" + subCommand.description()));
            }

            player.sendMessage(component);
        }

        player.sendMessage(CC.fromLegacy(" "));

        if (this.getTotalPages() > 1) {
            TextComponent.Builder middle = Component.text().append(CC.fromLegacy("§fPage §a" + page + "§7/§a" + getTotalPages()));
            TextComponent.Builder click = Component.text().append(CC.fromLegacy("§8 (§e« §7Clique§8)"));

            TextComponent.Builder previous = Component.text();
            if (page != 1) {
                previous.append(CC.fromLegacy("§6§l«§e§l«§f  "));
                previous.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.fromLegacy("§e» §fAccéder à la page §e" + (page - 1))));
                previous.clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page - 1)));
            }

            TextComponent.Builder next = Component.text();
            if (page != getTotalPages()) {
                next.append(CC.fromLegacy("  §e§l»§6§l»§8"));
                next.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.fromLegacy("§e» §fAccéder à la page §e" + (page + 1))));
                next.clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page + 1)));
            }

            player.sendMessage(CC.fromLegacy("   ").append(previous.build()).append(middle.build()).append(next.build()).append(click.build()));
            player.sendMessage(Component.empty());
        } else {
            player.sendMessage(CC.fromLegacy("   §7Il n'y a pas d'autres pages à afficher."));
            player.sendMessage(CC.fromLegacy(" "));
        }
    }

    public String getParameters(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        for (Parameter parameter : method.getParameters()) {
            if (!parameter.isAnnotationPresent(Param.class)) {
                continue;
            }

            Param param = parameter.getAnnotation(Param.class);
            if (param.baseValue().equals("")) {
                stringBuilder.append(" <").append(param.name()).append(">");
            } else {
                stringBuilder.append(" [").append(param.name()).append("]");
            }
        }
        return stringBuilder.toString();
    }

    // legacy lines
    public static String getEmptyLine() {
        String start = Strings.repeat("-", 43 / 2);
        String end = Strings.repeat("-", 43 / 2);

        StringBuilder startBuilder = new StringBuilder("§f§m");
        for (int i = 0; i < start.length(); i++) {
            startBuilder.append(start.charAt(i));
            if (i == start.length() / 3) {
                startBuilder.append("§6§m");
            } else if (i == start.length() / 3 * 2) {
                startBuilder.append("§8§m");
            }
        }

        StringBuilder endBuilder = new StringBuilder("§8§m");
        for (int i = 0; i < end.length(); i++) {
            endBuilder.append(end.charAt(i));
            if (i == end.length() / 3) {
                endBuilder.append("§6§m");
            } else if (i == end.length() / 3 * 2) {
                endBuilder.append("§f§m");
            }
        }

        return startBuilder.toString() + endBuilder;
    }

    public static String getLineWithText(String text) {
        StringBuilder start = new StringBuilder("-+");
        StringBuilder end = new StringBuilder("+-");

        int textLength = text.length();

        for (int i = 0; i < 18 - (textLength / 2); i++) {
            start.append("-");
            end.insert(0, "-");
        }

        if (textLength % 2 == 0) {
            end.insert(0, "-");
        }

        StringBuilder startBuilder = new StringBuilder("§f§m");
        for (int i = 0; i < start.length(); i++) {
            startBuilder.append(start.charAt(i));
            if (i == start.length() / 3) {
                startBuilder.append("§6§m");
            } else if (i == start.length() / 3 * 2) {
                startBuilder.append("§8§m");
            }
        }

        StringBuilder endBuilder = new StringBuilder("§8§m");
        for (int i = 0; i < end.length(); i++) {
            endBuilder.append(end.charAt(i));
            if (i == end.length() / 3) {
                endBuilder.append("§6§m");
            } else if (i == end.length() / 3 * 2) {
                endBuilder.append("§f§m");
            }
        }

        return startBuilder + "§8( §e" + text + " §8)" + endBuilder;
    }
}
