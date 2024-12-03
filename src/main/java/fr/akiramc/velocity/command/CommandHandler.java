package fr.akiramc.velocity.command;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import fr.akiramc.shared.mode.Mode;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.command.executor.VelocityCommand;
import fr.akiramc.velocity.command.executor.VelocitySubCommand;
import fr.akiramc.velocity.command.parameter.PData;
import fr.akiramc.velocity.command.parameter.PType;
import fr.akiramc.velocity.command.parameter.defaults.*;
import fr.akiramc.velocity.util.CC;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.*;

@Getter
public class CommandHandler {
    private final VelocityEngine velocityEngine;
    private final HashMap<Class<?>, PType<?>> typesMap = new HashMap<>();
    private final Map<String, Integer> commands = new HashMap<>();

    private final Component permissionMessage = CC.prefix("§cTu n'as pas la permission requise.", CC.AKIRA_PREFIX);

    public CommandHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
        this.registerDefaultTypes();
        this.unregisterCommands();
    }

    private void unregisterCommands() {
        ProxyServer server = velocityEngine.getServer();

        server.getCommandManager().unregister("server");
        server.getCommandManager().unregister("velocity");
        server.getCommandManager().unregister("glist");
        server.getCommandManager().unregister("shutdown");
    }

    /**
     * Scans all the methods in a class and checks if any is a command.
     *
     * @param object The instance of the class to scan
     */
    public void registerCommands(Object object) {
        for (Method method : object.getClass().getDeclaredMethods()) {
            if (!method.isAnnotationPresent(Command.class)) {
                continue;
            }

            registerMethod(method, object);
        }
    }

    public void registerCommandWithSubCommands(Object object) {
        if (object.getClass().getAnnotation(MainCommand.class) == null) {
            return;
        }

        MainCommand mainCommandAnnotation = object.getClass().getAnnotation(MainCommand.class);

        List<Method> methodList = new ArrayList<>();

        List<Method> methods = new ArrayList<>(Arrays.asList(object.getClass().getDeclaredMethods()));
        for (Method method : methods) {
            if (!method.isAnnotationPresent(SubCommand.class)) {
                continue;
            }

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
                        return;
                    }
                } else {
                    return;
                }
            }

            methodList.add(method);
        }

        List<String> aliases = new ArrayList<>();

        for (String alias : mainCommandAnnotation.names()) {
            if (alias.equalsIgnoreCase(mainCommandAnnotation.names()[0])) {
                continue;
            }
            aliases.add(alias);
        }

        new VelocitySubCommand(velocityEngine, this, object, mainCommandAnnotation, aliases, methodList.toArray(new Method[0]));
        this.commands.put(mainCommandAnnotation.names()[0], mainCommandAnnotation.weight());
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
                    return;
                }
                parameterData.add(new PData(paramAnnotation, paramClass));
            } else {
                return;
            }
        }

        String name = commandAnnotation.names()[0];
        List<String> aliases = new ArrayList<>();
        for (String alias : commandAnnotation.names()) {
            if (alias.equalsIgnoreCase(name)) {
                continue;
            }

            aliases.add(alias);
        }
        StringBuilder usage = new StringBuilder("/").append(name);
        for (PData param : parameterData) {
            usage.append(" ").append(param.isRequired() ? "<" : "[").append(param.getName()).append(param.isRequired() ? ">" : "]");
        }

        new VelocityCommand(this, method, instance, commandAnnotation, "§c" + usage, aliases);
        this.commands.put(commandAnnotation.names()[0], commandAnnotation.weight());
    }

    /**
     * Registers the default parameter types.
     */
    private void registerDefaultTypes() {
        registerType(new DoubleType(velocityEngine), double.class);
        registerType(new FloatType(velocityEngine), float.class);
        registerType(new IntegerType(velocityEngine), int.class);
        registerType(new BooleanType(velocityEngine), boolean.class);
        registerType(new StringType(velocityEngine), String.class);
        registerType(new PlayerType(velocityEngine), Player.class);
        registerType(new RankType(velocityEngine), Rank.class);
        registerType(new ModeType(velocityEngine), Mode.class);
    }
}
