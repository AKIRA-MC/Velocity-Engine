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
@MainCommand(displayName = "Coins", names = "coins", helpCommand = "help", weight = RankWeight.RESP)
public class CoinsCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "add", weight = RankWeight.RESP)
    public void addCoins(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.setCoins(profile.getCoins() + amount);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté §a" + amount + "§f coins à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "set", weight = RankWeight.RESP)
    public void setCoins(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.setCoins(amount);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini §a" + amount + "§f coins à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "remove", weight = RankWeight.RESP)
    public void removeCoins(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        profile.setCoins(profile.getCoins() - amount);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré §a" + amount + "§f coins à §a" + target.getUsername() + "§a."));
    }
}
