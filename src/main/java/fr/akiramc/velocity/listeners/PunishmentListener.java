package fr.akiramc.velocity.listeners;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.shared.util.TimeUtil;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.player.VelocityPlayer;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
public class PunishmentListener {
    private final VelocityEngine velocityEngine;

    @Subscribe(order = PostOrder.LATE)
    public void checkJoinBan(LoginEvent event) {
        Punishment punishment = velocityEngine.getClientAPI().getPunishmentHandler().getActivePunishment(event.getPlayer().getUniqueId(), PunishmentType.BAN);
        if (punishment != null) {
            event.setResult(ResultedEvent.ComponentResult.denied(velocityEngine.getStaffHandler().getBanComponent(event.getPlayer().getUniqueId(), punishment)));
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
                velocityPlayer.setReason(null);
                velocityPlayer.setExpirationDate(-1L);
                return;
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
