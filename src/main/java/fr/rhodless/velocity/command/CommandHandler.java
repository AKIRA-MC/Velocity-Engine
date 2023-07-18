package fr.rhodless.velocity.command;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.rank.Rank;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.Command;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.command.executor.VelocityCommand;
import fr.rhodless.velocity.command.executor.VelocitySubCommand;
import fr.rhodless.velocity.command.parameter.PData;
import fr.rhodless.velocity.command.parameter.PType;
import fr.rhodless.velocity.command.parameter.defaults.*;
import fr.rhodless.velocity.util.CC;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/*
 * This file is part of UHC.
 *
 * Copyright © 2023, Rhodless. All rights reserved.
 *
 * Unauthorized using, copying, modifying and/or distributing of this file,
 * via any medium is strictly prohibited. This code is confidential.
 */
@Getter
public class CommandHandler {
    private final VelocityEngine plugin;
    private final HashMap<Class<?>, PType<?>> typesMap = new HashMap<>();
    private final List<String> commands = new ArrayList<>();

    private final TextComponent.Builder permissionMessage = CC.error("Vous n'avez pas la permission d'exécuter cette commande.");

    public CommandHandler(VelocityEngine plugin) {
        this.plugin = plugin;
        this.registerDefaultTypes();
    }

    /**
     * Scans all the methods in a class and checks if any is a command.
     *
     * @param object The instance of the class to scan
     */
    public void registerCommands(Object object) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(Command.class)) continue;
            registerMethod(method, object);
        }
    }

    public void registerCommandWithSubCommands(Object object) {
        if (object.getClass().getAnnotation(MainCommand.class) == null) return;
        MainCommand mainCommandAnnotation = object.getClass().getAnnotation(MainCommand.class);

        List<Method> methodList = new ArrayList<>();

        List<Method> methods = new ArrayList<>(Arrays.asList(object.getClass().getDeclaredMethods()));
        for (Method method : methods) {
            if (!method.isAnnotationPresent(SubCommand.class)) continue;
            SubCommand commandAnnotation = method.getAnnotation(SubCommand.class);

            List<PData> parameterData = new ArrayList<>();

            for (int parameterIndex = 1; parameterIndex < method.getParameterTypes().length; parameterIndex++) {
                Param paramAnnotation = null;

                for (Annotation annotation : method.getParameterAnnotations()[parameterIndex]) {
                    if (annotation instanceof Param) {
                        paramAnnotation = (Param) annotation;
                        break;
                    }
                }

                if (paramAnnotation != null) {
                    Class<?> paramClass = method.getParameterTypes()[parameterIndex];
                    if (!this.typesMap.containsKey(paramClass)) {
                        plugin.getLogger().severe("[CoreCommandHandler] Class '" + paramClass.getSimpleName() + ".class' does not have an assigned type adapter (did you register it?)");
                        return;
                    }
                    parameterData.add(new PData(paramAnnotation, paramClass));
                } else {
                    plugin.getLogger().warning("[CoreCommandHandler] Method '" + method.getName() + "' has a parameter without a @Param annotation.");
                    return;
                }
            }

            StringBuilder usage = new StringBuilder("/").append(mainCommandAnnotation.names()[0]).append(" ").append(commandAnnotation.names()[0]);
            for (PData param : parameterData) {
                usage.append(" ").append(param.isRequired() ? "<" : "[").append(param.getName()).append(param.isRequired() ? ">" : "]");
            }

            methodList.add(method);
        }

        String mainUsage = "/" + mainCommandAnnotation.names()[0] + " " + mainCommandAnnotation.helpCommand();
        if (!mainCommandAnnotation.usage().equalsIgnoreCase("none")) mainUsage = mainCommandAnnotation.usage();

        List<String> aliases = new ArrayList<>();

        for (String alias : mainCommandAnnotation.names()) {
            if (alias.equalsIgnoreCase(mainCommandAnnotation.names()[0])) continue;
            aliases.add(alias);
        }

        new VelocitySubCommand(this, object, mainCommandAnnotation, mainUsage, aliases, methodList.toArray(new Method[0]));
        this.commands.add(mainCommandAnnotation.names()[0]);
    }

    /**
     * Register a Type adapter.
     *
     * @param from the PType object to register from. (IE: new WorldType())
     * @param to   the class to return when transformed. (IE: World.class)
     */
    public void registerType(PType<?> from, Class<?> to) {
        this.typesMap.put(to, from);
    }

    /**
     * Registers a method as a command.
     *
     * @param method   The method to register
     * @param instance The instance of the class to register the method to
     */
    private void registerMethod(Method method, Object instance) {

        Command commandAnnotation = method.getAnnotation(Command.class);
        List<PData> parameterData = new ArrayList<>();

        for (int parameterIndex = 1; parameterIndex < method.getParameterTypes().length; parameterIndex++) {
            Param paramAnnotation = null;

            for (Annotation annotation : method.getParameterAnnotations()[parameterIndex]) {
                if (annotation instanceof Param) {
                    paramAnnotation = (Param) annotation;
                    break;
                }
            }

            if (paramAnnotation != null) {
                Class<?> paramClass = method.getParameterTypes()[parameterIndex];
                if (!this.typesMap.containsKey(paramClass)) {
                    plugin.getLogger().severe("[CoreCommandHandler] Class '" + paramClass.getSimpleName() + ".class' does not have an assigned type adapter (did you register it?)");
                    return;
                }
                parameterData.add(new PData(paramAnnotation, paramClass));
            } else {
                plugin.getLogger().warning("[CoreCommandHandler] Method '" + method.getName() + "' has a parameter without a @Param annotation.");
                return;
            }
        }

        String name = commandAnnotation.names()[0];
        List<String> aliases = new ArrayList<>();
        for (String alias : commandAnnotation.names()) {
            if (alias.equalsIgnoreCase(name)) continue;
            aliases.add(alias);
        }
        StringBuilder usage = new StringBuilder("/").append(name);
        for (PData param : parameterData) {
            usage.append(" ").append(param.isRequired() ? "<" : "[").append(param.getName()).append(param.isRequired() ? ">" : "]");
        }

        new VelocityCommand(this, method, instance, commandAnnotation, "§c" + usage, aliases);
        this.commands.add(commandAnnotation.names()[0]);
    }

    /**
     * Registers the default parameter types.
     */
    private void registerDefaultTypes() {
        registerType(new DoubleType(), double.class);
        registerType(new FloatType(), float.class);
        registerType(new IntegerType(), int.class);
        registerType(new StringType(), String.class);
        registerType(new PlayerType(), Player.class);
        registerType(new RankType(), Rank.class);
    }
}
