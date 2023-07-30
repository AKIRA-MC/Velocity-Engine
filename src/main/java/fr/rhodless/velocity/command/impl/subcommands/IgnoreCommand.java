package fr.rhodless.velocity.command.impl.subcommands;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.protocol.impl.IgnoreListMenuPacket;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
@MainCommand(names = {"i", "ignore"}, displayName = "Ignorer", helpCommand = "help", helpElements = {
        "list",
        "add",
        "remove"
})
public class IgnoreCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", description = "Liste des joueurs ignorés")
    public void ignoreList(Player player) {
        velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new IgnoreListMenuPacket(player.getUniqueId()));
    }

    @SubCommand(names = "add", description = "Bloquer un joueur")
    public void ignoreAdd(Player player, @Param(name = "joueur") Player target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.getBlocks().isIgnored(target.getUsername())) {
            player.sendMessage(CC.error("Vous ignorez déjà ce joueur."));
            return;
        }

        Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null) {
            player.sendMessage(CC.error("Ce joueur n'est pas connecté."));
            return;
        }

        profile.getBlocks().addIgnored(target.getUsername());
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.prefix()
                .append(Component.text("Vous ignorez désormais ", NamedTextColor.WHITE))
                .append(Component.text(target.getUsername(), NamedTextColor.RED))
                .append(Component.text(".", NamedTextColor.WHITE)));
    }

    @SubCommand(names = "remove", description = "Débloquer un joueur")
    public void ignoreRemove(Player player, @Param(name = "joueur") String target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (!profile.getBlocks().isIgnored(target)) {
            player.sendMessage(CC.error("Vous ne bloquez pas ce joueur."));
            return;
        }

        profile.getBlocks().removeIgnored(target);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.prefix()
                .append(Component.text("Vous n'ignorez plus ", NamedTextColor.WHITE))
                .append(Component.text(target, NamedTextColor.RED))
                .append(Component.text(".", NamedTextColor.WHITE)));
    }
}
