package fr.rhodless.velocity.command.executor;

import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.ConsoleCommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.CommandHandler;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.command.help.HelpCommand;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.util.CC;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.ForkJoinPool;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class VelocitySubCommand implements SimpleCommand {
    private final HelpCommand helpCommand;
    private final CommandHandler handler;
    private final MainCommand mainCommand;
    private final Method[] methods;
    private final Object instance;


    public VelocitySubCommand(CommandHandler handler, Object instance, MainCommand command, String usage, List<String> aliases, Method... methods) {
        this.handler = handler;
        this.mainCommand = command;
        this.methods = methods;
        this.instance = instance;

        Map<SubCommand, Method> subCommands = new HashMap<>();
        for (Method method : methods) {
            SubCommand subCommand = method.getAnnotation(SubCommand.class);
            if (subCommand == null) continue;

            String description = subCommand.description();

            if (!description.equalsIgnoreCase("")) {
                subCommands.put(subCommand, method);
            }
        }

        this.registerCommand(command.names()[0], aliases);
        this.helpCommand = new HelpCommand(command, subCommands);
    }

    private void registerCommand(String name, List<String> aliases) {
        CommandManager commandManager = handler.getPlugin().getServer().getCommandManager();

        CommandMeta commandMeta = commandManager.metaBuilder(name)
                .aliases(aliases.toArray(new String[0]))
                .plugin(handler.getPlugin())
                .build();

        commandManager.register(commandMeta, this);
    }

    @Override
    @SneakyThrows
    public void execute(Invocation invocation) {
        String[] strings = invocation.arguments();
        CommandSource commandSource = invocation.source();
        String alias = invocation.alias();

        if (strings.length == 0 || strings[0] == null || strings[0].equals("")) {
            strings = new String[]{mainCommand.helpCommand()};
        }

        if (commandSource instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            Rank rank = profile.getRanks().getActiveGrant().getRank();

            if (!rank.isAdministrator()) {
                if (mainCommand.onlyMod() && !rank.isMod()) {
                    player.sendMessage(handler.getPermissionMessage());
                    return;
                }

                if (mainCommand.onlyAdmin()) {
                    player.sendMessage(handler.getPermissionMessage());
                    return;
                }

                if (mainCommand.weight() > rank.getWeight()) {
                    player.sendMessage(handler.getPermissionMessage());
                    return;
                }
            }
        }

        if (strings[0].equals(mainCommand.helpCommand())) {
            if (!(commandSource instanceof Player)) {
                commandSource.sendMessage(CC.error("This command can only be executed as a player."));
                return;
            }

            int page = 1;
            if (strings.length > 1) {
                try {
                    page = Integer.parseInt(strings[1]);
                } catch (NumberFormatException e) {
                    commandSource.sendMessage(CC.error("La page doit être un nombre."));
                    return;
                }
            }

            helpCommand.display((Player) commandSource, alias, page);
            return;
        }

        ArrayList<String> abc = new ArrayList<>(Arrays.asList(strings));
        String commandName = strings[0];
        abc.remove(0);
        String[] args = abc.toArray(new String[0]);
        Method method = null;
        for (Method m : methods) {
            if (Arrays.stream(m.getDeclaredAnnotation(SubCommand.class).names()).anyMatch(commandName::equalsIgnoreCase)) {
                method = m;
                break;
            }
        }
        if (method == null) {
            if (commandSource instanceof Player) {
                commandSource.sendMessage(CC.error("Il semblerait que cette sous-commande n'existe pas."));
            }
            return;
        }
        SubCommand subCommand = method.getDeclaredAnnotation(SubCommand.class);

        List<Object> parameters = new ArrayList<>();

        if (method.getParameterTypes()[0].equals(ConsoleCommandSource.class)) {
            if (!(commandSource instanceof ConsoleCommandSource)) {
                commandSource.sendMessage(CC.error("This command can only be executed with the console."));
                return;
            }
        }

        if (method.getParameterTypes()[0].equals(Player.class)) {
            if (!(commandSource instanceof Player)) {
                commandSource.sendMessage(CC.error("This command can only be executed as a player."));
                return;
            }

            parameters.add(commandSource);
        } else parameters.add(commandSource);

        if (commandSource instanceof Player player) {
            Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
            Rank rank = profile.getRanks().getActiveGrant().getRank();

            if (!rank.isAdministrator()) {
                if (subCommand.onlyMod() && !rank.isMod()) {
                    commandSource.sendMessage(handler.getPermissionMessage());
                    return;
                }

                if (subCommand.onlyAdmin()) {
                    commandSource.sendMessage(handler.getPermissionMessage());
                    return;
                }

                if (subCommand.weight() > rank.getWeight()) {
                    commandSource.sendMessage(handler.getPermissionMessage());
                    return;
                }
            }
        }


        if (method.getParameterTypes().length > 1) {
            for (int index = 1; index < method.getParameterTypes().length; index++) {
                Param param = null;

                for (Annotation annotation : method.getParameterAnnotations()[index]) {
                    if (annotation instanceof Param) {
                        param = (Param) annotation;
                        break;
                    }
                }

                if (param == null) {
                    return;
                }

                if (args.length == 0) {
                    boolean bool = false;
                    int i = 0;
                    for (Annotation[] annotationArray : method.getParameterAnnotations()) {
                        for (Annotation annotation : annotationArray) {
                            if (annotation instanceof Param) {
                                param = (Param) annotation;
                                if (param.baseValue().equalsIgnoreCase("")) bool = true;
                                else
                                    parameters.add(handler.getTypesMap().get(method.getParameterTypes()[i]).transform(commandSource, param.baseValue()));
                            }
                        }
                        i++;
                    }

                    if (bool) {
                        StringBuilder usage = new StringBuilder();
                        for (Annotation[] annotations : method.getParameterAnnotations()) {
                            for (Annotation annotation : annotations) {
                                if (annotation instanceof Param) {
                                    param = (Param) annotation;
                                    usage.append(!param.baseValue().equals("") ? '[' + param.name() + ']' : '<' + param.name() + '>').append(" ");
                                }
                            }
                        }

                        String name = subCommand.names()[0];
                        if (commandSource instanceof Player) {
                            commandSource.sendMessage(CC.prefix()
                                    .append(Component.text("Merci d'utiliser ", NamedTextColor.WHITE))
                                    .append(Component.text("/", NamedTextColor.GOLD))
                                    .append(Component.text(alias + " " + name, NamedTextColor.YELLOW))
                                    .append(Component.text(" " + usage, NamedTextColor.GRAY)));
                        }
                        return;
                    }
                } else {
                    if (args.length <= index - 1 || args[index - 1] == null || args[index - 1].equals("")) {
                        if (param.baseValue().equalsIgnoreCase("")) {
                            StringBuilder usage = new StringBuilder();
                            for (Annotation[] annotations : method.getParameterAnnotations()) {
                                for (Annotation annotation : annotations) {
                                    if (annotation instanceof Param) {
                                        param = (Param) annotation;
                                        usage.append(!param.baseValue().equals("") ? '[' + param.name() + ']' : '<' + param.name() + '>').append(" ");
                                    }
                                }
                            }

                            String name = subCommand.names()[0];
                            if (commandSource instanceof Player) {
                                commandSource.sendMessage(CC.prefix()
                                        .append(Component.text("Merci d'utiliser ", NamedTextColor.WHITE))
                                        .append(Component.text("/", NamedTextColor.GOLD))
                                        .append(Component.text(alias + " " + name, NamedTextColor.YELLOW))
                                        .append(Component.text(" " + usage, NamedTextColor.GRAY)));
                            }
                            return;
                        }
                        if (param.wildcard()) {
                            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSource, param.baseValue()));
                            break;
                        } else {
                            parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSource, param.baseValue()));
                        }
                    } else if (param.wildcard()) {
                        StringBuilder sb = new StringBuilder();

                        for (int arg = index - 1; arg < args.length; arg++) {
                            sb.append(args[arg]).append(" ");
                        }

                        parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSource, sb.toString()));
                        break;
                    } else
                        parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSource, args[index - 1]));
                }
            }
        }

        for (Object parameter : parameters) {
            if (parameter == null) {
                return;
            }
        }

        if (subCommand.async()) {
            Method finalMethod = method;
            ForkJoinPool.commonPool().execute(() -> {
                try {
                    finalMethod.invoke(instance, parameters.toArray());
                } catch (IllegalAccessException | InvocationTargetException e) {
                    e.printStackTrace();
                }
            });
        } else {
            try {
                method.invoke(instance, parameters.toArray());
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    @Override
    @SneakyThrows
    public List<String> suggest(Invocation invocation) {
        String[] strings = invocation.arguments();
        CommandSource sender = invocation.source();

        if (!(sender instanceof Player player)) return null;

        if (strings.length == 0 || strings[0] == null || strings[0].isEmpty()) {
            List<String> toReturn = new ArrayList<>();
            for (Method m : methods) {
                toReturn.add(m.getDeclaredAnnotation(SubCommand.class).names()[0]);
            }

            return toReturn;
        }

        Param param = null;

        ArrayList<String> abc = new ArrayList<>(Arrays.asList(strings));
        String commandName = strings[0];
        abc.remove(0);
        String[] args = abc.toArray(new String[0]);
        Method method = null;
        for (Method m : methods) {
            if (Arrays.stream(m.getDeclaredAnnotation(SubCommand.class).names()).anyMatch(commandName::equalsIgnoreCase)) {
                method = m;
                break;
            }
        }
        if (method == null) {
            List<String> toReturn = new ArrayList<>();
            for (Method m : methods) {
                for (String str : m.getDeclaredAnnotation(SubCommand.class).names()) {
                    if (str.toLowerCase().startsWith(commandName.toLowerCase())) {
                        toReturn.add(str);
                    }
                }
            }

            if (args.length == 1) {
                List<String> onlinePlayers = new ArrayList<>();
                for (Player onlinePlayer : VelocityEngine.getInstance().getServer().getAllPlayers()) {
                    if (args[0].isEmpty() || onlinePlayer.getUsername().toLowerCase().startsWith(args[0].toLowerCase())) {
                        onlinePlayers.add(onlinePlayer.getUsername());
                    }
                }

                return onlinePlayers;
            }
            return toReturn;
        }

        int index = args.length - 1;
        if (args.length == 0 || args.length > (method.getParameterCount() - 1)) {
            return new ArrayList<>();
        }
        for (Annotation annotation : method.getParameters()[args.length].getAnnotations()) {
            if (annotation instanceof Param) {
                param = (Param) annotation;
                break;
            }
        }

        if (param == null) {
            return new ArrayList<>();
        }

        if (param.shouldTabCompletePlayers()) {
            List<String> onlinePlayers = new ArrayList<>();
            for (Player onlinePlayer : VelocityEngine.getInstance().getServer().getAllPlayers()) {
                if (args[0].isEmpty() || onlinePlayer.getUsername().toLowerCase().startsWith(args[0].toLowerCase())) {
                    onlinePlayers.add(onlinePlayer.getUsername());
                }
            }

            return onlinePlayers;
        }

        if (!Arrays.equals(param.tabCompleteFlags(), new String[]{""})) {
            return (Arrays.asList(param.tabCompleteFlags()));
        }

        PType<?> pType = handler.getTypesMap().get(method.getParameterTypes()[args.length]);
        if (pType == null) return (new ArrayList<>());

        if (param.wildcard()) {

            StringBuilder sb = new StringBuilder();

            for (int arg = index; arg < args.length - 1; arg++) {
                sb.append(args[arg]).append(" ");
            }

            return (pType.complete(player, sb.toString()));

        } else {
            return (pType.complete(player, args[index]));
        }
    }
}
