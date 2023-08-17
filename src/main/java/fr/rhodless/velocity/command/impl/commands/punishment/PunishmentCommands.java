package fr.rhodless.velocity.command.impl.commands.punishment;

import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.CommandHandler;
import fr.rhodless.velocity.command.impl.commands.punishment.list.BanCommand;
import fr.rhodless.velocity.command.impl.commands.punishment.list.KickCommand;
import fr.rhodless.velocity.command.impl.commands.punishment.list.MuteCommand;
import fr.rhodless.velocity.command.impl.commands.punishment.list.WarnCommand;

public class PunishmentCommands {
    public PunishmentCommands(VelocityEngine velocityEngine) {
        CommandHandler commandHandler = velocityEngine.getCommandHandler();

        commandHandler.registerCommands(new BanCommand(velocityEngine));
        commandHandler.registerCommands(new MuteCommand(velocityEngine));
        commandHandler.registerCommands(new KickCommand(velocityEngine));
        commandHandler.registerCommands(new WarnCommand(velocityEngine));
    }
}
