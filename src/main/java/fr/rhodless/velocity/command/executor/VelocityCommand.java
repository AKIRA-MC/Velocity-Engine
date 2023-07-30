package fr.rhodless.velocity.command.executor;

import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandMeta;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.ConsoleCommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.velocity.command.CommandHandler;
import fr.rhodless.velocity.command.annotations.Command;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.util.CC;
import lombok.SneakyThrows;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
public class VelocityCommand implements SimpleCommand {
    private final CommandHandler handler;
    private final Command command;
    private final Method method;
    private final Object instance;

    public VelocityCommand(CommandHandler commandHandler, Method method, Object instance, Command command, String usage, List<String> aliases) {
        this.handler = commandHandler;
        this.command = command;
        this.method = method;
        this.instance = instance;

        this.registerCommand(command.names()[0], aliases);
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
        List<Object> parameters = new ArrayList<>();
        CommandSource commandSource = invocation.source();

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

            if (!profile.getRanks().hasPermission(command.weight())) {
                player.sendMessage(handler.getPermissionMessage());
                return;
            }
        }

        String[] args = invocation.arguments();
        String alias = invocation.alias();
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
                                if (param.baseValue().equalsIgnoreCase("")) {
                                    bool = true;
                                } else {
                                    parameters.add(handler.getTypesMap().get(method.getParameterTypes()[i]).transform(commandSource, param.baseValue()));
                                }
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

                        if (commandSource instanceof Player) {
                            commandSource.sendMessage(CC.prefix()
                                    .append(Component.text("Merci d'utiliser ", NamedTextColor.WHITE))
                                    .append(Component.text("/", NamedTextColor.GOLD))
                                    .append(Component.text(alias, NamedTextColor.YELLOW))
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

                            if (commandSource instanceof Player) {
                                commandSource.sendMessage(CC.prefix()
                                        .append(Component.text("Merci d'utiliser ", NamedTextColor.WHITE))
                                        .append(Component.text("/", NamedTextColor.GOLD))
                                        .append(Component.text(alias, NamedTextColor.YELLOW))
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
                            if (!sb.isEmpty()) {
                                sb.append(" ");
                            }

                            sb.append(args[arg]);
                        }

                        parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSource, sb.toString()));
                        break;
                    } else {
                        parameters.add(handler.getTypesMap().get(method.getParameterTypes()[index]).transform(commandSource, args[index - 1]));
                    }
                }
            }
        }
        for (Object parameter : parameters) {
            if (parameter == null) {
                return;
            }
        }

        if (command.async()) ForkJoinPool.commonPool().
                execute(() ->
                {
                    try {
                        method.invoke(instance, parameters.toArray());
                    } catch (IllegalAccessException | InvocationTargetException e) {
                        e.printStackTrace();
                    }
                });
        else method.invoke(instance, parameters.toArray());
    }

    @Override
    @SneakyThrows
    public List<String> suggest(Invocation invocation) {
        CommandSource sender = invocation.source();
        String[] args = invocation.arguments();

        if (!(sender instanceof Player player)) return null;

        Param param = null;

        int index = args.length - 1;
        if (args.length == 0 || args.length > (method.getParameterCount() - 1)) {
            return handler.getPlugin().getServer().getAllPlayers().stream().map(Player::getUsername).toList();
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

        if (!Arrays.equals(param.tabCompleteFlags(), new String[]{""})) {
            return Arrays.asList(param.tabCompleteFlags());
        }
        PType<?> pType = handler.getTypesMap().get(method.getParameterTypes()[args.length]);
        if (pType == null) {
            return new ArrayList<>();
        }

        if (param.shouldTabCompletePlayers()) {
            List<String> players = new ArrayList<>();
            for (Player allPlayer : handler.getPlugin().getServer().getAllPlayers()) {
                if (allPlayer.getUsername().toLowerCase().startsWith(args[index].toLowerCase())) {
                    players.add(allPlayer.getUsername());
                }
            }

            return players;
        }

        if (param.wildcard()) {
            StringBuilder sb = new StringBuilder();

            for (int arg = index; arg < args.length - 1; arg++) {
                if (!sb.isEmpty()) {
                    sb.append(" ");
                }

                sb.append(args[arg]);
            }

            return (pType.complete(player, sb.toString()));

        } else {
            return (pType.complete(player, args[index]));
        }
    }
}
