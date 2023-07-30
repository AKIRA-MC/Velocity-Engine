package fr.rhodless.velocity.staff;

import com.velocitypowered.api.proxy.Player;
import fr.rhodless.shared.profile.Profile;
import fr.rhodless.shared.punishment.Punishment;
import fr.rhodless.shared.util.TimeUtil;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.util.CC;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;

public class StaffHandler {
    private final VelocityEngine velocityEngine;

    public StaffHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;
    }

    public void broadcast(Component component) {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (profile == null) continue;

            if (profile.getRanks().isModerator()) {
                allPlayer.sendMessage(CC.prefix(NamedTextColor.DARK_RED)
                        .append(Component.text("Staff ", NamedTextColor.RED, TextDecoration.BOLD))
                        .append(Component.text("» ", NamedTextColor.GRAY))
                        .append(component));
            }
        }
    }

    public Component getBanComponent(Punishment punishment) {
        String executorName = punishment.getExecutor().getLeastSignificantBits() == 0L ? "Console" : velocityEngine.getClientAPI().getProfileHandler().getUsername(punishment.getExecutor());
        return Component.empty()
                .append(Component.newline())
                .append(Component.text("AKIRA NETWORK ", NamedTextColor.GOLD, TextDecoration.BOLD))
                .append(Component.text("» ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Bannissement", NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.text("┃ ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Raison : ", NamedTextColor.GRAY))
                .append(Component.text(punishment.getReason(), NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("┃ ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Durée : ", NamedTextColor.GRAY))
                .append(Component.text(punishment.getDuration() == -1L ? "Permanent" : TimeUtil.getReallyNiceTime3(punishment.getDuration()), NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("┃ ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Exécuté par : ", NamedTextColor.GRAY))
                .append(Component.text(executorName, NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.newline())
                .append(Component.text("┃ ", NamedTextColor.DARK_GRAY))
                .append(Component.text("Expire le : ", NamedTextColor.GRAY))
                .append(Component.text(punishment.getExpirationDate() == -1L ? "Jamais" : TimeUtil.formatDate(punishment.getExpirationDate()), NamedTextColor.RED))
                .append(Component.newline())
                .append(Component.text("┃ ", NamedTextColor.DARK_GRAY))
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
        String executorName = punishment.getExecutor().getLeastSignificantBits() == 0L ? "Console" : velocityEngine.getClientAPI().getProfileHandler().getUsername(punishment.getExecutor());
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
