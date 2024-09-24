package fr.akiramc.velocity.server.commands;

import com.velocitypowered.api.command.CommandSource;
import fr.akiramc.shared.connection.ConnectionHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
@MainCommand(names = "antivpn", helpCommand = "help", displayName = "AntiVPN")
public class AntiVPNCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "addip", weight = RankWeight.ADMIN)
    public void addWhitelist(CommandSource source, @Param(name = "ip") String ip) {
        ConnectionHandler vpnHandler = velocityEngine.getClientAPI().getConnectionHandler();

        if (vpnHandler.isWhitelisted(ip)) {
            source.sendMessage(CC.parseText("§cCette adresse IP est déjà whitelist."));
            return;
        }

        vpnHandler.addWhitelist(ip);
        source.sendMessage(Component.empty()
                .append(Component.text("L'adresse IP ", NamedTextColor.WHITE))
                .append(Component.text(ip, NamedTextColor.GOLD))
                .append(Component.text(" a été ajoutée à la whitelist.", NamedTextColor.WHITE)));
    }

    @SubCommand(names = "removeip", weight = RankWeight.ADMIN)
    public void removeWhitelist(CommandSource source, @Param(name = "ip") String ip) {
        ConnectionHandler vpnHandler = velocityEngine.getClientAPI().getConnectionHandler();

        if (!vpnHandler.isWhitelisted(ip)) {
            source.sendMessage(CC.parseText("§cCette adresse IP n'est pas whitelist."));
            return;
        }

        vpnHandler.removeWhitelist(ip);
        source.sendMessage(Component.empty()
                .append(Component.text("L'adresse IP ", NamedTextColor.WHITE))
                .append(Component.text(ip, NamedTextColor.GOLD))
                .append(Component.text(" a été retirée de la whitelist.", NamedTextColor.WHITE)));
    }

    @SubCommand(names = "addplayer", weight = RankWeight.ADMIN, async = true)
    public void addWhitelistPlayer(CommandSource source, @Param(name = "player") String player) {
        ConnectionHandler vpnHandler = velocityEngine.getClientAPI().getConnectionHandler();

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(player);

        if (profile == null) {
            source.sendMessage(CC.parseText("§cCe joueur n'existe pas."));
            return;
        }

        if (vpnHandler.isWhitelistedPlayer(profile.getUniqueId())) {
            source.sendMessage(CC.parseText("§cCe joueur est déjà whitelist."));
            return;
        }

        vpnHandler.addWhitelistPlayer(profile.getUniqueId());
        source.sendMessage(Component.empty()
                .append(Component.text("Le joueur ", NamedTextColor.WHITE))
                .append(Component.text(profile.getName(), NamedTextColor.GOLD))
                .append(Component.text(" a été ajouté à la whitelist.", NamedTextColor.WHITE)));
    }

    @SubCommand(names = "removeplayer", weight = RankWeight.ADMIN, async = true)
    public void removeWhitelistPlayer(CommandSource source, @Param(name = "player") String player) {
        ConnectionHandler vpnHandler = velocityEngine.getClientAPI().getConnectionHandler();

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().loadProfile(player);

        if (profile == null) {
            source.sendMessage(CC.parseText("§cCe joueur n'existe pas."));
            return;
        }

        if (!vpnHandler.isWhitelistedPlayer(profile.getUniqueId())) {
            source.sendMessage(CC.parseText("§cCe joueur n'est pas whitelist."));
            return;
        }

        vpnHandler.removeWhitelistPlayer(profile.getUniqueId());
        source.sendMessage(Component.empty()
                .append(Component.text("Le joueur ", NamedTextColor.WHITE))
                .append(Component.text(profile.getName(), NamedTextColor.GOLD))
                .append(Component.text(" a été retiré de la whitelist.", NamedTextColor.WHITE)));
    }
}
