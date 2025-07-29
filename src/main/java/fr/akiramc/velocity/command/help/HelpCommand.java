package fr.akiramc.velocity.command.help;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import fr.akiramc.velocity.util.ChatColor;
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

    public int getTotalPages(Profile profile) {
        List<SubCommand> validCommands = this.subCommands.keySet().stream()
                .filter(subCommand -> profile.getRanks().hasPermission(subCommand.weight()))
                .filter(subCommand -> !subCommand.description().isEmpty())
                .toList();

        return (int) Math.ceil((double) validCommands.size() / ELEMENTS_PER_PAGE);
    }

    public void display(Player player, String command, int page) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        int maxPage = getTotalPages(profile);
        if (page < 1 || page > maxPage) {
            page = 1;
        }

        List<SubCommand> validCommands = this.subCommands.keySet().stream()
                .filter(subCommand -> profile.getRanks().hasPermission(subCommand.weight()))
                .filter(subCommand -> !subCommand.description().isEmpty())
                .sorted((o1, o2) -> {
                    if (o1.priority() == o2.priority()) {
                        return 0;
                    }
                    return o1.priority() - o2.priority();
                })
                .toList();
        int size = validCommands.size();
        List<SubCommand> subCommands = new ArrayList<>(validCommands).subList((page - 1) * ELEMENTS_PER_PAGE,
                Math.min(page * ELEMENTS_PER_PAGE, size));

        String displayName = mainCommand.displayName();
        player.sendMessage(CC.translate(player, "help_header", mainCommand.lightColor().toString(), mainCommand.normalColor().toString(),
                mainCommand.darkColor().toString(), displayName));

        for (SubCommand subCommand : subCommands) {
            if (subCommand.description().isEmpty()) {
                continue;
            }

            Method method = this.subCommands.get(subCommand);
            String description = mainCommand.keyDescription() ? CC.translateText(player, subCommand.description()) : subCommand.description();

            ChatColor paramColor = mainCommand.lightColor() == ChatColor.YELLOW ? ChatColor.AQUA : ChatColor.YELLOW;
            String message = mainCommand.normalColor() + "/§f" + command + " " + mainCommand.lightColor() + subCommand.names()[0] + paramColor + getParameters(method);
            player.sendMessage(CC.translate(player, "help_format", message, description));
        }

        player.sendMessage(Component.empty());

        if (getTotalPages(profile) > 1) {
            String footer = CC.translateText(player, "help_footer_1", mainCommand.lightColor().toString(), String.valueOf(page), String.valueOf(maxPage));

            TextComponent.Builder component = Component.text().append(Component.text(footer));

            if (page == 1) {
                component.append(Component.text(" §8[§8§l«§7§l«§8]"));
            } else {
                HoverEvent<Component> previous = HoverEvent.showText(Component.text("§fPage " + mainCommand.normalColor() + (page - 1)));
                ClickEvent clickEvent = ClickEvent.runCommand("/" + command + " help " + (page - 1));

                TextComponent.Builder clickBuilder = Component.text();
                clickBuilder.append(Component.text(" §8[" + mainCommand.normalColor() + "§l«" + mainCommand.lightColor() + "§l«§8]"))
                        .hoverEvent(previous).clickEvent(clickEvent);
                component.append(clickBuilder);
            }

            if (page == getTotalPages(profile)) {
                component.append(Component.text(" §8[§8§l»§7§l»§8]"));
            } else {
                HoverEvent<Component> next = HoverEvent.showText(Component.text("§fPage " + mainCommand.normalColor() + (page + 1)));
                ClickEvent clickEvent = ClickEvent.runCommand("/" + command + " help " + (page + 1));

                TextComponent.Builder clickBuilder = Component.text();
                clickBuilder.append(Component.text(" §8[" + mainCommand.normalColor() + "§l»" + mainCommand.lightColor() + "§l»§8]"))
                        .hoverEvent(next).clickEvent(clickEvent);
                component.append(clickBuilder);
            }

            player.sendMessage(component.build());
            String footer2 = CC.translateText(player, "help_footer_2", mainCommand.lightColor().toString(), mainCommand.normalColor().toString(), command);
            player.sendMessage(CC.parseText(footer2));
        } else {
            String footer2 = CC.translateText(player, "help_footer_empty", mainCommand.lightColor().toString(), mainCommand.normalColor().toString());
            player.sendMessage(CC.parseText(footer2));
        }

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
}
