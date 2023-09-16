package fr.akiramc.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.ClientProfile;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.alts.Alt;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.maintenance.MaintenanceType;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
@MainCommand(names = "alts", helpCommand = "help", displayName = "Alts", weight = RankWeight.ADMIN)
public class AltsCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", weight = RankWeight.ADMIN, async = true)
    public void list(CommandSource source, @Param(name = "joueur", shouldTabCompletePlayers = true) String player) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(player);

        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        source.sendMessage(CC.prefix()
                .append(Component.text("Alts de ", NamedTextColor.WHITE))
                .append(Component.text(profile.getName(), NamedTextColor.GOLD))
                .append(Component.text(" : ", NamedTextColor.WHITE)));

        for (Alt alt : profile.getAlts().getAlts()) {
            String name = velocityEngine.getClientAPI().getProfileHandler().getUsername(alt.getUniqueId());
            source.sendMessage(Component.empty()
                    .append(Component.text(" - ", NamedTextColor.WHITE))
                    .append(Component.text(name, NamedTextColor.GOLD)));
        }
    }

    @SubCommand(names = "remove", weight = RankWeight.ADMIN, async = true)
    public void removeWhitelist(CommandSource source, @Param(name = "joueur", shouldTabCompletePlayers = true) String player, @Param(name = "alt", shouldTabCompletePlayers = true) String altName) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(player);

        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        Profile altProfile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(altName);

        if (altProfile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (!profile.getAlts().isAlt(altProfile.getUniqueId())) {
            source.sendMessage(CC.error("Ce joueur n'est pas un alt de " + profile.getName() + "."));
            return;
        }

        profile.getAlts().removeAlt(altProfile.getUniqueId());
        altProfile.getAlts().removeAlt(profile.getUniqueId());
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(profile);
        velocityEngine.getClientAPI().getProfileHandler().saveProfile(altProfile);
        source.sendMessage(CC.prefix().append(Component.text("L'alt a bien été supprimé.", NamedTextColor.GREEN)));
    }

    @SubCommand(names = "refresh", weight = RankWeight.ADMIN, async = true)
    public void refresh(CommandSource source) {
        if (!(velocityEngine.getMaintenanceHandler().getMaintenanceType() == MaintenanceType.SECURITY)) {
            source.sendMessage(CC.error("La maintenance doit être en mode sécurité pour faire cette commande."));
        }

        if (source instanceof Player) {
            source.sendMessage(CC.error("Seulement la console peut éxecuter cette commande."));
        }

        if (!velocityEngine.getPlayerHandler().getPlayers().isEmpty()) {
            source.sendMessage(CC.error("Des joueurs sont encore en ligne."));
        }

        velocityEngine.getClientAPI().getMongoHandler().getProfileCollection()
                .findAll(ClientProfile.class)
                .subscribe(it -> {
                    it.getAlts().refresh();
                    velocityEngine.getClientAPI().getProfileHandler().saveProfile(it);
                }, null, () -> source.sendMessage(CC.prefix().append(Component.text("Vous avez refresh les alts des joueurs."))));
    }
}
