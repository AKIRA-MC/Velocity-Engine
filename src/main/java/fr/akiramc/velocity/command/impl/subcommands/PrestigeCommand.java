package fr.akiramc.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.prestige.ProfilePrestige;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@MainCommand(displayName = "Prestige", names = "prestige", helpCommand = "help", weight = RankWeight.RESP)
public class PrestigeCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "addlevel", weight = RankWeight.RESP)
    public void addlevel(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.setLevel(prestige.getLevel() + amount);
        int experienceNeeded = prestige.getExperienceNeeded();
        if (prestige.getExperience() >= experienceNeeded) {
            prestige.setLevel(prestige.getLevel() + 1);
            prestige.setExperience(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté §a" + amount + "§f level de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "setlevel", weight = RankWeight.RESP)
    public void setLevel(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();

        prestige.setLevel(amount);
        prestige.setExperience(0);

        if (prestige.getLevel() < 1) {
            prestige.setLevel(1);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini §a" + amount + "§f level de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "removelevel", weight = RankWeight.RESP)
    public void removelevel(CommandSource commandSource, @Param(name = "player") String target, @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.setLevel(prestige.getLevel() - amount);
        if (prestige.getLevel() < 1) {
            prestige.setLevel(1);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré §a" + amount + "§f level de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "addexperience", weight = RankWeight.RESP)
    public void addExperience(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target,
                              @Param(name = "amount") int amount, @Param(name = "multiplier", baseValue = "false") boolean multiplier) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.addExperience(amount, multiplier);
        int experienceNeeded = prestige.getExperienceNeeded();
        if (prestige.getExperience() >= experienceNeeded) {
            prestige.setLevel(prestige.getLevel() + 1);
            prestige.setExperience(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté §a" + amount + "§f experience de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "setexperience", weight = RankWeight.RESP)
    public void setexperience(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target,
                              @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        int experienceNeeded = prestige.getExperienceNeeded();
        prestige.setExperience(amount);
        if (prestige.getExperience() < 0) {
            prestige.setExperience(0);
        } else if (prestige.getExperience() >= experienceNeeded) {
            prestige.setLevel(prestige.getLevel() + 1);
            prestige.setExperience(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini §a" + amount + "§f experience de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "removeexperience", weight = RankWeight.RESP)
    public void removeexperience(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target,
                                 @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.setExperience(prestige.getExperience() - amount);
        if (prestige.getExperience() < 0) {
            prestige.setExperience(0);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré §a" + amount + "§f experience de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "addmultiplier", weight = RankWeight.RESP)
    public void addmultiplier(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target,
                              @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.setMultiplier(prestige.getMultiplier() + amount);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez ajouté §a" + amount + "§f multiplicateur de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "setmultiplier", weight = RankWeight.RESP)
    public void setmultiplier(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target,
                              @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.setMultiplier(amount);
        if (prestige.getMultiplier() < 1) {
            prestige.setMultiplier(1);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez défini §a" + amount + "§f multiplicateur de prestige à §a" + target + "§a."));
    }

    @SubCommand(names = "removemultiplier", weight = RankWeight.RESP)
    public void removemultiplier(CommandSource commandSource, @Param(name = "player", completePlayers = true) String target,
                                 @Param(name = "amount") int amount) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(target);

        if (profile == null) {
            commandSource.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        ProfilePrestige prestige = profile.getPrestige();
        prestige.setMultiplier(prestige.getMultiplier() - amount);
        if (prestige.getMultiplier() < 1) {
            prestige.setMultiplier(1);
        }
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);

        commandSource.sendMessage(CC.fromLegacyPrefix("Vous avez retiré §a" + amount + "§f multiplicateur de prestige à §a" + target + "§a."));
    }
}
