package fr.akiramc.velocity.command.impl.commands.moderation;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.Optional;

@RequiredArgsConstructor
public class ModerationCommands {

    private final VelocityEngine velocityEngine;

    @Command(names = "lookup", weight = RankWeight.MOD)
    public void lookup(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas connecté sur un serveur"));
            return;
        }

        sender.sendMessage(CC.prefix()
                .append(Component.text(target.getUsername(), NamedTextColor.YELLOW))
                .append(Component.text(" est connecté sur ", NamedTextColor.WHITE))
                .append(Component.text(target.getCurrentServer().get().getServerInfo().getName(), NamedTextColor.YELLOW))
        );
    }

    @Command(names = {"playerteleport", "ptp"}, weight = RankWeight.MOD)
    public void playerTeleport(CommandSource source, @Param(name = "joueur") Player target) {
        Player sender = (Player) source;

        if (sender.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Vous n'êtes pas connecté sur un serveur"));
            return;
        }

        if (target.getCurrentServer().isEmpty()) {
            sender.sendMessage(CC.error("Ce joueur n'est pas connecté sur un serveur"));
            return;
        }

        if (target.getCurrentServer().get().equals(sender.getCurrentServer().get())) {
            sender.sendMessage(CC.error("Vous êtes déjà sur le même serveur que " + target.getUsername()));
            return;
        }

        sender.createConnectionRequest(target.getCurrentServer().get().getServer()).fireAndForget();
        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez été téléporté sur le serveur de ", NamedTextColor.WHITE))
                .append(Component.text(target.getUsername(), NamedTextColor.YELLOW))
        );
    }

}
