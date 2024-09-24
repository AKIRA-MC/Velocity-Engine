package fr.akiramc.velocity.server.staff.commands.punishment.list;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.ServerInfo;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.server.staff.commands.punishment.PunishmentCommands;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;

import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class WarnCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = "warn", weight = RankWeight.MOD_TEST)
    public void warnPlayer(CommandSource source, @Param(name = "joueur") Player target, @Param(name = "raison", wildcard = true) String reason) {
        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                source.sendMessage(CC.prefix("§cVous n'avez pas accès à cette commande.", CC.AKIRA_PREFIX));
                return;
            }
        }

        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        Profile profile = API.getProfileHandler().loadProfile(target.getUniqueId());
        if (profile == null) {
            source.sendMessage(CC.prefix("§cLe joueur §4" + target.getUsername() + " §cn'existe pas.", CC.AKIRA_PREFIX));
            return;
        }

        if (profile.isDisguiseProfile()) {
            source.sendMessage(CC.prefix("§cCe joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)", CC.AKIRA_PREFIX));
            return;
        }

        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            int targetWeight = profile.getRanks().getActiveGrant().getRank().getWeight();

            if (!playerProfile.getRanks().hasPermission(targetWeight + 1)) {
                source.sendMessage(CC.prefix("§cVous ne pouvez pas warn ce joueur.", CC.AKIRA_PREFIX));
                return;
            }
        }

        UUID executor = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        Punishment punishment = punishmentHandler.createPunishment(PunishmentType.WARN, profile.getUniqueId(), executor, reason);
        punishmentHandler.addPunishment(punishment);

        Component title = Component.text("» ", NamedTextColor.GRAY)
                .append(Component.text("WARN", NamedTextColor.DARK_RED, TextDecoration.BOLD))
                .append(Component.text(" «", NamedTextColor.GRAY));
        Component subtitle = Component.text("Regardez votre chat", NamedTextColor.RED);

        String punisherDisplay = source instanceof Player player
                ? API.getProfileHandler().getProfile(player.getUniqueId()).getRanks().getColor() + player.getUsername()
                : "§cConsole";
        String punishedDisplay = profile.getRanks().getColor() + profile.getName();
        Component message = CC.parseText(" §8» " + punishedDisplay + "§f a été §bwarn §fpar " + punisherDisplay + "§f pour §b" + reason + "§f.");
        velocityEngine.getServer().getPlayer(profile.getUniqueId()).ifPresent(player -> {
            player.showTitle(Title.title(title, subtitle));
            // todo redo
            player.sendMessage(Component.empty()
                    .append(Component.text("Vous avez été ", NamedTextColor.WHITE))
                    .append(Component.text("warn ", NamedTextColor.RED))
                    .append(Component.text("par ", NamedTextColor.WHITE))
                    .append(Component.text(source instanceof Player player1 ? player1.getUsername() : "Console", NamedTextColor.RED))
                    .append(Component.text(" pour ", NamedTextColor.WHITE))
                    .append(Component.text(reason, NamedTextColor.RED))
                    .append(Component.text(".", NamedTextColor.WHITE)));
        });

        Optional<Player> optPlayer = velocityEngine.getServer().getPlayer(profile.getUniqueId());
        ServerConnection connection = optPlayer.flatMap(Player::getCurrentServer).orElse(null);
        ServerInfo server = connection != null ? connection.getServerInfo() : null;
        PunishmentCommands.broadcastToServer(message, server, velocityEngine);
    }
}
