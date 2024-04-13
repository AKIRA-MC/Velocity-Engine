package fr.akiramc.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.coins.ProfileCoins;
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
    public void addCoins(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount,
                         @Param(name = "multiplier", baseValue = "false") boolean multiplier) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        ProfileCoins coins = profile.getCoins();
        coins.addCoins(amount, multiplier);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté §a" + amount + "§f coins à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "set", weight = RankWeight.RESP)
    public void setCoins(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        ProfileCoins coins = profile.getCoins();
        coins.setCoins(amount);
        if (coins.getCoins() < 0) {
            coins.setCoins(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini §a" + amount + "§f coins à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "remove", weight = RankWeight.RESP)
    public void removeCoins(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        ProfileCoins coins = profile.getCoins();
        coins.setCoins(coins.getCoins() - amount);
        if (coins.getCoins() < 0) {
            coins.setCoins(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré §a" + amount + "§f coins à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "addmultiplier", weight = RankWeight.RESP)
    public void addMultiplier(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "multiplier") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        ProfileCoins coins = profile.getCoins();
        coins.setMultiplier(coins.getMultiplier() + amount);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté un multiplicateur de §a" + amount + "§f à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "setmultiplier", weight = RankWeight.RESP)
    public void setMultiplier(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "multiplier") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        ProfileCoins coins = profile.getCoins();
        coins.setMultiplier(amount);
        if (coins.getMultiplier() < 1) {
            coins.setMultiplier(1);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini un multiplicateur de §a" + amount + "§f à §a" + target.getUsername() + "§a."));
    }

    @SubCommand(names = "removemultiplier", weight = RankWeight.RESP)
    public void removeMultiplier(CommandSource commandSource, @Param(name = "player") Player target, @Param(name = "multiplier") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(target.getUniqueId());

        if (profile == null) {
            return;
        }

        ProfileCoins coins = profile.getCoins();
        coins.setMultiplier(coins.getMultiplier() - amount);
        if (coins.getMultiplier() < 1) {
            coins.setMultiplier(1);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré un multiplicateur de §a" + amount + "§f à §a" + target.getUsername() + "§a."));
    }
}
