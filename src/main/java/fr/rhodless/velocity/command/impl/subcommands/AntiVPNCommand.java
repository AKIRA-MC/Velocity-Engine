package fr.rhodless.velocity.command.impl.subcommands;

import com.velocitypowered.api.command.CommandSource;
import fr.rhodless.shared.antivpn.AntiVPNHandler;
import fr.rhodless.shared.rank.RankWeight;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.MainCommand;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.command.annotations.SubCommand;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
@MainCommand(names = "antivpn", helpCommand = "help", displayName = "AntiVPN")
public class AntiVPNCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "add", weight = RankWeight.ADMIN)
    public void addWhitelist(CommandSource source, @Param(name = "ip") String ip) {
        AntiVPNHandler vpnHandler = velocityEngine.getClientAPI().getAntiVPNHandler();

        if (vpnHandler.isWhitelisted(ip)) {
            source.sendMessage(CC.error("Cette adresse IP est déjà whitelist."));
            return;
        }

        vpnHandler.addWhitelist(ip);
        source.sendMessage(CC.prefix()
                .append(Component.text("L'adresse IP ", NamedTextColor.WHITE))
                .append(Component.text(ip, NamedTextColor.GOLD))
                .append(Component.text(" a été ajoutée à la whitelist.", NamedTextColor.WHITE)));
    }

    @SubCommand(names = "remove", weight = RankWeight.ADMIN)
    public void removeWhitelist(CommandSource source, @Param(name = "ip") String ip) {
        AntiVPNHandler vpnHandler = velocityEngine.getClientAPI().getAntiVPNHandler();

        if (!vpnHandler.isWhitelisted(ip)) {
            source.sendMessage(CC.error("Cette adresse IP n'est pas whitelist."));
            return;
        }

        vpnHandler.removeWhitelist(ip);
        source.sendMessage(CC.prefix()
                .append(Component.text("L'adresse IP ", NamedTextColor.WHITE))
                .append(Component.text(ip, NamedTextColor.GOLD))
                .append(Component.text(" a été retirée de la whitelist.", NamedTextColor.WHITE)));
    }
}
