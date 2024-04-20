package fr.akiramc.velocity.command.impl.commands.punishment.list;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.punishment.ClientPunishmentModification;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.rank.RankWeight;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.Command;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.UUID;

@RequiredArgsConstructor
public class BanCommand {
    private final VelocityEngine velocityEngine;

    @Command(names = {"ban", "tempban"}, weight = RankWeight.MOD)
    public void banPlayer(CommandSource source,
                          @Param(name = "joueur", completePlayers = true) String playerName,
                          @Param(name = "duration") String durationString,
                          @Param(name = "raison", wildcard = true) String reason) {
        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                source.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
                return;
            }
        }

        long duration = TimeUtil.getDuration(durationString);
        PunishmentHandler punishmentHandler = API.getPunishmentHandler();

        if (duration == 0) {
            source.sendMessage(CC.error("Veuillez rentrer une durée valide."));
            return;
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (profile.isDisguiseProfile()) {
            source.sendMessage(CC.error("Ce joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)"));
            return;
        }

        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            int targetWeight = profile.getRanks().getActiveGrant().getRank().getWeight();

            if (!playerProfile.getRanks().hasPermission(targetWeight + 1)) {
                source.sendMessage(CC.error("Vous ne pouvez pas ban ce joueur."));
                return;
            }
        }

        if (punishmentHandler.getActivePunishment(profile.getUniqueId(), PunishmentType.BAN) != null) {
            source.sendMessage(CC.error("Ce joueur a déjà un bannissement en cours."));
            return;
        }

        UUID executor = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        Punishment punishment = punishmentHandler.createPunishment(PunishmentType.BAN, profile.getUniqueId(), executor, reason, duration);
        punishmentHandler.addPunishment(punishment);

        velocityEngine.getServer().getPlayer(profile.getUniqueId()).ifPresent(player ->
                player.disconnect(velocityEngine.getStaffHandler().getBanComponent(player.getUniqueId(), punishment)));

        HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, Component.empty()
                .append(Component.text("(", NamedTextColor.WHITE))
                .append(Component.text("!", NamedTextColor.RED))
                .append(Component.text(") ", NamedTextColor.WHITE))
                .append(Component.text("Cette sanction a une durée ", NamedTextColor.WHITE))
                .append(Component.text(duration == -1L ? "" : "de ", NamedTextColor.WHITE))
                .append(Component.text(duration == -1L ? "permanente" :
                        TimeUtil.compactedDuration(punishment.getDuration()), NamedTextColor.RED))
                .append(Component.text(" (", NamedTextColor.GRAY))
                .append(Component.text(punishment.getReason(), NamedTextColor.RED))
                .append(Component.text(")", NamedTextColor.GRAY)));

        velocityEngine.getServer().sendMessage(CC.prefix()
                .append(Component.text("Le joueur ", NamedTextColor.WHITE))
                .append(Component.text(profile.getName(), NamedTextColor.RED))
                .append(Component.text(" a été ", NamedTextColor.WHITE))
                .append(Component.text("banni ", NamedTextColor.RED))
                .append(Component.text("par ", NamedTextColor.WHITE))
                .append(Component.text(source instanceof Player player ? player.getUsername() : "Console", NamedTextColor.RED))
                .append(Component.text(". ", NamedTextColor.WHITE))
                .append(Component.text("(", NamedTextColor.WHITE).hoverEvent(hoverEvent))
                .append(Component.text("!", NamedTextColor.RED, TextDecoration.BOLD).hoverEvent(hoverEvent))
                .append(Component.text(")", NamedTextColor.WHITE).hoverEvent(hoverEvent)));
    }

    @Command(names = "unban", weight = RankWeight.MOD)
    public void unbanPlayer(CommandSource source, @Param(name = "joueur", completePlayers = true) String playerName,
                            @Param(name = "raison") String reason) {
        if (source instanceof Player player) {
            Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
            if (!playerProfile.getRanks().isModerator()) {
                source.sendMessage(CC.error("Vous n'avez pas accès à cette commande."));
                return;
            }
        }

        Profile profile = API.getProfileHandler().loadProfile(playerName);
        if (profile == null) {
            source.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (profile.isDisguiseProfile()) {
            source.sendMessage(CC.error("Ce joueur est un disguise §7(§4/§cwhois " + profile.getName() + "§7 §cpour plus d'informations§7)"));
            return;
        }

        PunishmentHandler punishmentHandler = API.getPunishmentHandler();
        Punishment punishment = punishmentHandler.getActivePunishment(profile.getUniqueId(), PunishmentType.BAN);
        if (punishment == null) {
            source.sendMessage(CC.error("Ce joueur n'a pas de bannissement en cours."));
            return;
        }

        UUID modifier = source instanceof Player player ? player.getUniqueId() : new UUID(0, 0);
        punishment.addModification(new ClientPunishmentModification(modifier, reason, 1000, punishment.getDuration()));
        punishmentHandler.updatePunishment(punishment);

        velocityEngine.getServer().sendMessage(CC.prefix()
                .append(Component.text("Le joueur ", NamedTextColor.WHITE))
                .append(Component.text(profile.getName(), NamedTextColor.RED))
                .append(Component.text(" a été ", NamedTextColor.WHITE))
                .append(Component.text("débanni ", NamedTextColor.RED))
                .append(Component.text("par ", NamedTextColor.WHITE))
                .append(Component.text(source instanceof Player player ? player.getUsername() : "Console", NamedTextColor.RED))
                .append(Component.text(".", NamedTextColor.WHITE)));
    }
}
