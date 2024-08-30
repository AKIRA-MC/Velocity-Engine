package fr.akiramc.velocity.listeners;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentHandler;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.server.staff.StaffHandler;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
public class PunishmentListener {
    private final VelocityEngine velocityEngine;

    @Subscribe(order = PostOrder.LATE)
    public void checkJoinBan(LoginEvent event) {
        Player player = event.getPlayer();

        PunishmentHandler punishmentHandler = velocityEngine.getClientAPI().getPunishmentHandler();
        Punishment punishment = punishmentHandler.getActivePunishmentWithAlts(player.getUniqueId(), PunishmentType.BAN);
        StaffHandler staffHandler = velocityEngine.getStaffHandler();
        if (punishment != null) {
            event.setResult(ResultedEvent.ComponentResult.denied(staffHandler.getBanComponent(player.getUniqueId(), punishment)));
        }
    }

    @Subscribe
    public void onChatCheckMute(PlayerChatEvent event) {
        Player player = event.getPlayer();
        VelocityPlayer velocityPlayer = velocityEngine.getPlayerHandler().getPlayer(player);

        long muteExpirationDate = velocityPlayer.getExpirationDate();
        String reason = velocityPlayer.getReason();
        if (reason != null && muteExpirationDate != -1L) {
            if (System.currentTimeMillis() >= muteExpirationDate) {
                velocityPlayer.removeMute();
                return;
            }

            if (!velocityPlayer.getPunisherId().equals(player.getUniqueId())) {
                reason = "Account Grid Mute (" + reason + ")";
            }

            event.setResult(PlayerChatEvent.ChatResult.denied());
            player.sendMessage(CC.prefix()
                    .append(Component.text("Vous êtes actuellement mute pour ", NamedTextColor.WHITE))
                    .append(Component.text(reason, NamedTextColor.RED))
                    .append(Component.text(" pendant ", NamedTextColor.WHITE))
                    .append(Component.text(TimeUtil.compactedDuration(muteExpirationDate - System.currentTimeMillis()), NamedTextColor.RED))
                    .append(Component.text(".", NamedTextColor.WHITE))
                    .build());
        }
    }
}
