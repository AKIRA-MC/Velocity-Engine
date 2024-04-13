package fr.akiramc.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@MainCommand(displayName = "Hosts", names = "hosts", helpCommand = "help", weight = RankWeight.RESP)
public class HostsCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "add", weight = RankWeight.RESP)
    public void addHosts(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.setHosts(profile.getHosts() + amount);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté §a" + amount + "§f hosts à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "set", weight = RankWeight.RESP)
    public void setHosts(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.setHosts(amount);
        if (profile.getHosts() < 0) {
            profile.setHosts(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini §a" + amount + "§f hosts à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "remove", weight = RankWeight.RESP)
    public void removeHosts(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.setHosts(profile.getHosts() - amount);
        if (profile.getHosts() < 0) {
            profile.setHosts(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré §a" + amount + "§f hosts à §a" + target.getUsername() + "§a."));
    }
}
