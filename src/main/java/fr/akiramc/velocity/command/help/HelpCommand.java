package fr.akiramc.velocity.command.help;

import com.google.common.base.Strings;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
public class HelpCommand {
    public static final int ELEMENTS_PER_PAGE = 6;

    private final MainCommand mainCommand;
    private final Map<SubCommand, Method> subCommands;

    public int getTotalPages() {
        return (int) Math.ceil((double) subCommands.size() / ELEMENTS_PER_PAGE);
    }

    public void display(Player player, String command, int page) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        List<SubCommand> validCommands = this.subCommands.keySet().stream()
                .filter(subCommand -> profile.getRanks().hasPermission(subCommand.weight()))
                .sorted((o1, o2) -> {
                    if (o1.priority() == o2.priority()) {
                        return 0;
                    }
                    return o1.priority() - o2.priority();
                }).toList();
        int size = validCommands.size();
        List<SubCommand> subCommands = new ArrayList<>(validCommands).subList((page - 1) * ELEMENTS_PER_PAGE,
                Math.min(page * ELEMENTS_PER_PAGE, size));

        player.sendMessage(Component.text(getLineWithText(mainCommand.displayName())));

        for (SubCommand subCommand : subCommands) {
            Method method = this.subCommands.get(subCommand);

            String message = " §8» §6/§e" + command + " " + subCommand.names()[0] + "§7" + getParameters(method);
            if (!subCommand.description().isEmpty()) {
                message += " §8- §f" + subCommand.description();
            }
            player.sendMessage(Component.text(message));
        }

        Component component = Component.text("§8§l┃ §7Page §a" + page + "§8/§a" + getTotalPages() + " §8- ");

        TextComponent.Builder previous = Component.text();
        if (page == 1) {
            previous.append(Component.text("§8[§8§l«§7§l«§8] "));
        } else {
            previous.append(Component.text("§8[§6§l«§e§l«§8] "));
            previous.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, Component.text(
                    "§f§l» §eCliquez-ici pour accéder à la page " + (page - 1))));
            previous.clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page - 1)));
        }

        TextComponent.Builder next = Component.text();
        if (page == getTotalPages()) {
            next.append(Component.text("§8[§7§l»§8§l»§8]"));
        } else {
            next.append(Component.text("§8[§e§l»§6§l»§8]"));
            next.hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, Component.text(
                    "§f§l» §eCliquez-ici pour accéder à la page " + (page + 1))));
            next.clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/" + command + " help " + (page + 1)));
        }

        player.sendMessage(Component.empty());
        player.sendMessage(component.append(previous).append(next));
        player.sendMessage(Component.text(getEmptyLine()));
    }

    public String getParameters(Method method) {
        StringBuilder stringBuilder = new StringBuilder();
        for (Parameter parameter : method.getParameters()) {
            if (!parameter.isAnnotationPresent(Param.class)) {
                continue;
            }

            Param param = parameter.getAnnotation(Param.class);
            if (param.baseValue().isEmpty()) {
                stringBuilder.append(" <").append(param.name()).append(">");
            } else {
                stringBuilder.append(" [").append(param.name()).append("]");
            }
        }
        return stringBuilder.toString();
    }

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
