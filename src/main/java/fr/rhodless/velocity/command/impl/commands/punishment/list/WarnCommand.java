package fr.rhodless.velocity.command.impl.commands.punishment.list;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.API;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.punishment.Punishment;
import fr.rhodless.shared.punishment.PunishmentHandler;
import fr.rhodless.shared.punishment.PunishmentType;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.command.annotations.Command;
import fr.rhodless.velocity.command.annotations.Param;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;

import java.util.UUID;

@RequiredArgsConstructor
public class WarnCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = "warn")
    public void warnPlayer(CommandSource source, @Param(name = "joueur") Player target, @Param(name = "raison", wildcard = true, baseValue = "Aucune Raison") String reason) {
        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                source.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
                return;
            }
        }

        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        Profile profile = API.getProfileHandler().loadProfile(target.getUniqueId());
        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            int targetWeight = profile.getRanks().getActiveGrant().getRank().getWeight();

            if (!playerProfile.getRanks().hasPermission(targetWeight + 1)) {
                source.sendMessage(CC.error("Vous ne pouvez pas warn ce joueur."));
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
        velocityEngine.getServer().getPlayer(profile.getUniqueId()).ifPresent(player -> {
            player.showTitle(Title.title(title, subtitle));

            player.sendMessage(CC.prefix()
                    .append(Component.text("Vous avez été ", NamedTextColor.WHITE))
                    .append(Component.text("warn ", NamedTextColor.RED))
                    .append(Component.text("par ", NamedTextColor.WHITE))
                    .append(Component.text(source instanceof Player player1 ? player1.getUsername() : "Console", NamedTextColor.RED))
                    .append(Component.text(" pour ", NamedTextColor.WHITE))
                    .append(Component.text(reason, NamedTextColor.RED))
                    .append(Component.text(".", NamedTextColor.WHITE)));
        });

        HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, Component.empty()
                .append(Component.text("(", NamedTextColor.WHITE))
                .append(Component.text("!", NamedTextColor.GREEN))
                .append(Component.text(") ", NamedTextColor.WHITE))
                .append(Component.text("Raison : ", NamedTextColor.WHITE))
                .append(Component.text(punishment.getReason(), NamedTextColor.GREEN)));

        velocityEngine.getStaffHandler().broadcast(Component.empty()
                .append(Component.text("Le joueur ", NamedTextColor.WHITE))
                .append(Component.text(profile.getName(), NamedTextColor.GREEN))
                .append(Component.text(" a été ", NamedTextColor.WHITE))
                .append(Component.text("warn ", NamedTextColor.GREEN))
                .append(Component.text("par ", NamedTextColor.WHITE))
                .append(Component.text(source instanceof Player player ? player.getUsername() : "Console", NamedTextColor.GREEN))
                .append(Component.text(". ", NamedTextColor.WHITE))
                .append(Component.text("(", NamedTextColor.WHITE).hoverEvent(hoverEvent))
                .append(Component.text("!", NamedTextColor.GREEN, TextDecoration.BOLD).hoverEvent(hoverEvent))
                .append(Component.text(")", NamedTextColor.WHITE).hoverEvent(hoverEvent)));


    }
}
