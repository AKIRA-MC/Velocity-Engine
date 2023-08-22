package fr.akiramc.velocity.command.impl.commands.punishment;

import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.CommandHandler;
import fr.akiramc.velocity.command.impl.commands.punishment.list.BanCommand;
import fr.akiramc.velocity.command.impl.commands.punishment.list.KickCommand;
import fr.akiramc.velocity.command.impl.commands.punishment.list.MuteCommand;
import fr.akiramc.velocity.command.impl.commands.punishment.list.WarnCommand;

public class PunishmentCommands {
    public PunishmentCommands(VelocityEngine velocityEngine) {
        CommandHandler commandHandler = velocityEngine.getCommandHandler();

        commandHandler.registerCommands(new BanCommand(velocityEngine));
        commandHandler.registerCommands(new MuteCommand(velocityEngine));
        commandHandler.registerCommands(new KickCommand(velocityEngine));
        commandHandler.registerCommands(new WarnCommand(velocityEngine));
    }
}
