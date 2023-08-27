package fr.akiramc.velocity.command.impl.commands.ip;

import com.velocitypowered.api.command.CommandSource;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class IpsCommand {

    private final VelocityEngine velocityEngine;

    @Command(names = "clearip", weight = RankWeight.ADMIN)
    public void clearIp(CommandSource source, @Param(name = "joueur") String player) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(player);

        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (velocityEngine.getClientAPI().getServerHandler().isPlayerOnline(profile.getUniqueId())) {
            source.sendMessage(CC.error("Ce joueur est connecté."));
            return;
        }

        profile.setCurrentIP("$undefined");
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
    }

}
