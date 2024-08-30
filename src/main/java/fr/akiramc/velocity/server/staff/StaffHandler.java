package fr.akiramc.velocity.server.staff;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.profile.modules.staff.ProfileStaff;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.UUID;

public class StaffHandler {
    private final VelocityEngine velocityEngine;

    public StaffHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }

    public void chat(Player player, String message) {
        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        Rank rank = profile.getRanks().getActiveGrant().getRank();

        if (player.getCurrentServer().isEmpty()) {
            return;
        }

        ClickEvent clickEvent = ClickEvent.clickEvent(ClickEvent.Action.SUGGEST_COMMAND, "@");
        HoverEvent<Component> hoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT,
                Component.text("Envoyer un nouveau message dans la modération.", NamedTextColor.YELLOW));
        HoverEvent<Component> userHoverEvent = HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, Component.text("Grade : ", NamedTextColor.GRAY)
                .append(CC.fromLegacy(rank.getPrefix()))
                .append(Component.newline())
                .append(Component.text("Serveur : ", NamedTextColor.GRAY))
                .append(Component.text(player.getCurrentServer().get().getServerInfo().getName(), NamedTextColor.YELLOW)));
        Component preMessage = Component.text("┃ ", NamedTextColor.GOLD, TextDecoration.BOLD).hoverEvent(hoverEvent).clickEvent(clickEvent)
                .append(Component.text("Mod", NamedTextColor.YELLOW, TextDecoration.BOLD).hoverEvent(hoverEvent).clickEvent(clickEvent))
                .append(Component.text(" » ", NamedTextColor.GRAY).hoverEvent(hoverEvent).clickEvent(clickEvent));

        Component userInfo = CC.fromLegacy(rank.getPrefix().substring(0, 2) +
                player.getUsername()).hoverEvent(userHoverEvent).clickEvent(clickEvent);

        TextComponent.Builder endMessage1 = Component.text().append(Component.text(" » ",
                NamedTextColor.DARK_GRAY).hoverEvent(hoverEvent).clickEvent(clickEvent));
        TextComponent.Builder endMessage2 = Component.text().append(Component.text(message.trim(),
                NamedTextColor.AQUA).hoverEvent(hoverEvent).clickEvent(clickEvent));
        Component component = Component.empty()
                .append(preMessage)
                .append(userInfo)
                .append(endMessage1)
                .append(endMessage2);

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile target = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (target == null) {
                continue;
            }

            if (target.getRanks().isModerator() && target.getStaff().isStaffChat()) {
                allPlayer.sendMessage(component);
            }
        }
    }

    public void broadcast(Component component) {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (profile == null) {
                continue;
            }

            if (profile.getRanks().isModerator()) {
                allPlayer.sendMessage(CC.prefix(NamedTextColor.DARK_RED)
                        .append(Component.text("Staff ", NamedTextColor.RED, TextDecoration.BOLD))
                        .append(Component.text("» ", NamedTextColor.GRAY))
                        .append(component));
            }
        }
    }

    public void sendSocialSpyMessage(Rank playerRank, String playerPrefix, Profile playerProfile, Rank targetRank, String targetPrefix,
                                     Profile targetProfile, String message) {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (profile == null) {
                continue;
            }

            ProfileStaff staff = profile.getStaff();
            if (!staff.isSocialSpy()) {
                continue;
            }

            Rank rank = profile.getRanks().getActiveGrant().getRank();

            if (rank.getWeight() < playerRank.getWeight() || rank.getWeight() < targetRank.getWeight() ||
                rank.getWeight() == playerRank.getWeight() || rank.getWeight() == targetRank.getWeight() ||
                allPlayer.getUniqueId().equals(playerProfile.getUniqueId()) || allPlayer.getUniqueId().equals(targetProfile.getUniqueId())) {
                continue;
            }

            allPlayer.sendMessage(CC.prefix()
                    .append(Component.text("SocialSpy ", NamedTextColor.YELLOW))
                    .append(CC.fromLegacy(playerPrefix + playerProfile.getName()))
                    .append(Component.text(" à ", NamedTextColor.YELLOW))
                    .append(CC.fromLegacy(targetPrefix + targetProfile.getName()))
                    .append(Component.text(" » ", NamedTextColor.DARK_GRAY))
                    .append(Component.text(message, NamedTextColor.WHITE)));
        }
    }

    public Component getBanComponent(UUID playerId, Punishment punishment) {
        String reason = !punishment.getPlayer().equals(playerId) ? "Account Grid Ban (" + punishment.getReason() + ")" : punishment.getReason();

        String executorName = punishment.getExecutor().getLeastSignificantBits() == 0L ? "Console" :
                velocityEngine.getClientAPI().getProfileHandler().getUsername(punishment.getExecutor());
        return Component.empty()
                .append(Component.newline())
                .append(Component.text("AKIRA NETWORK ", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Bannissement", NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Raison : ", NamedTextColor.GRAY))
                .append(Component.text(reason, NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Durée : ", NamedTextColor.GRAY))
                .append(Component.text(punishment.getDuration() == -1L ? "Permanent" :
                        TimeUtil.compactedDuration(punishment.getDuration()), NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Exécuté par : ", NamedTextColor.GRAY))
                .append(Component.text(executorName, NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Expire le : ", NamedTextColor.GRAY))
                .append(Component.text(punishment.getExpirationDate() == -1L ? "Jamais" :
                        TimeUtil.formatDate(punishment.getExpirationDate()), NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Éxécuté le : ", NamedTextColor.GRAY))
                .append(Component.text(TimeUtil.formatDate(punishment.getCreationTime()), NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.text("Si vous pensez qu'il s'agit d'une ", NamedTextColor.WHITE))
                .append(Component.text("erreur", NamedTextColor.RED))
                .append(Component.text(",", NamedTextColor.WHITE))
                .append(Component.newline())
                .append(Component.text("veuillez contacter le support sur ", NamedTextColor.WHITE))
                .append(Component.text("Discord", NamedTextColor.RED))
                .append(Component.text(".", NamedTextColor.WHITE));
    }

    public Component getKickComponent(Punishment punishment) {
        String executorName = punishment.getExecutor().getLeastSignificantBits() == 0L ? "Console" :
                velocityEngine.getClientAPI().getProfileHandler().getUsername(punishment.getExecutor());
        return Component.empty()
                .append(Component.newline())
                .append(Component.text("AKIRA NETWORK ", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Kick", NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.text("Vous avez été ", NamedTextColor.WHITE))
                .append(Component.text("kick", NamedTextColor.RED))
                .append(Component.text(" du serveur par ", NamedTextColor.WHITE))
                .append(Component.text(executorName, NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("pour la raison ", NamedTextColor.WHITE))
                .append(Component.text(punishment.getReason(), NamedTextColor.RED))
                .append(Component.text(".", NamedTextColor.WHITE));
    }
}
