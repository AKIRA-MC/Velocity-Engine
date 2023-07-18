package fr.rhodless.velocity.command.impl;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.guild.ClientGuild;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@MainCommand(names = {"guild", "g"}, helpCommand = "help", displayName = "Guildes")
public class GuildCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "create", description = "Créer une guilde")
    public void createGuild(Player sender, @Param(name = "nom") String name, @Param(name = "tag") String tag) {
        if (tag.length() != 3) {
            sender.sendMessage(CC.error("Le tag doit faire 3 caractères."));
            return;
        }

        if (name.length() > 10) {
            sender.sendMessage(CC.error("Le nom de la guilde ne doit pas dépasser 10 caractères."));
            return;
        }

        Profile profile = velocityEngine.getClient().getProfileHandler().getProfile(sender.getUniqueId());
        if (profile.getGuildId() != null) {
            sender.sendMessage(CC.error("Vous êtes déjà dans une guilde."));
            return;
        }

        if (profile.getCoins() < 5_000) {
            sender.sendMessage(CC.error("Vous n'avez pas assez de coins pour créer une guilde."));
            return;
        }

        profile.setCoins(profile.getCoins() - 5_000);
        ClientGuild guild = new ClientGuild(name, tag);
        profile.setGuildId(guild.getId());

        velocityEngine.getClient().getGuildHandler().saveGuild(guild);
        velocityEngine.getClient().getProfileHandler().saveProfile(profile);
    }
}
