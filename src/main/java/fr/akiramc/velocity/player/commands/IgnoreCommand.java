package fr.akiramc.velocity.player.commands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.impl.IgnoreListMenuPacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@MainCommand(names = {"i", "ignore"}, displayName = "Ignorer", helpCommand = "help")
public class IgnoreCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", description = "Liste des joueurs ignorés", priority = 1)
    public void ignoreList(Player player) {
        velocityEngine.getClientAPI().getProtocolHandler().sendPacket(new IgnoreListMenuPacket(player.getUniqueId()));
    }

    @SubCommand(names = "add", description = "Bloquer un joueur", priority = 2)
    public void ignoreAdd(Player player, @Param(name = "joueur") Player target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (profile.getBlocks().isIgnored(target.getUsername())) {
            player.sendMessage(CC.prefix("§cVous ignorez déjà ce joueur.", CC.AKIRA_PREFIX));
            return;
        }

        Profile targetProfile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null) {
            player.sendMessage(CC.prefix("§cLe joueur §4" + target.getUsername() + " §cn'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        profile.getBlocks().addIgnored(target.getUsername());
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.prefix("§fVous ignorez désormais §c" + target.getUsername() + "§f.", CC.AKIRA_PREFIX));
    }

    @SubCommand(names = "remove", description = "Débloquer un joueur", priority = 3)
    public void ignoreRemove(Player player, @Param(name = "joueur") String target) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        if (!profile.getBlocks().isIgnored(target)) {
            player.sendMessage(CC.prefix("§cVous n'ignorez pas ce joueur.", CC.AKIRA_PREFIX));
            return;
        }

        profile.getBlocks().removeIgnored(target);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        player.sendMessage(CC.prefix("§fVous n'ignorez plus le joueur §a" + target + "§f.", CC.AKIRA_PREFIX));
    }
}
