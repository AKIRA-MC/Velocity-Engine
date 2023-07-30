package fr.rhodless.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.rank.RankWeight;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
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
