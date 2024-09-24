package fr.akiramc.velocity.player.listeners;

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
            player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
            player.sendMessage(Component.empty());
            player.sendMessage(CC.parseText(" §6§lAKIRA §7▎ §cTu as été réduit au silence."));
            player.sendMessage(Component.empty());
            player.sendMessage(CC.parseText("  §7■ §cRaison: §7" + reason + "."));
            player.sendMessage(CC.parseText("  §7■ §cDurée: §7" + TimeUtil.compactedDuration(muteExpirationDate - System.currentTimeMillis())));
            player.sendMessage(Component.empty());
            player.sendMessage(CC.parseText(" §f[§c?§f] §cIl s'agit d'une erreur ?"));
            player.sendMessage(CC.parseText(" §f[§4☰§f] §cFais une réclamation sur notre §4Discord§c."));
            player.sendMessage(Component.empty());
            player.sendMessage(CC.parseText("§7§m+-------§c§m-------§4§m--------------§c§m-------§7§m-------+"));
        }
    }
}
