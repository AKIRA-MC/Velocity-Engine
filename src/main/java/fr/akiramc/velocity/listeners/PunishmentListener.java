package fr.akiramc.velocity.listeners;

import com.velocitypowered.api.event.PostOrder;
import com.velocitypowered.api.event.ResultedEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import fr.akiramc.shared.punishment.Punishment;
import fr.akiramc.shared.punishment.PunishmentType;
import fr.akiramc.velocity.VelocityEngine;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PunishmentListener {
    private final VelocityEngine velocityEngine;

    @Subscribe(order = PostOrder.EARLY)
    public void checkJoinBan(LoginEvent event) {
        Punishment punishment = velocityEngine.getClientAPI().getPunishmentHandler().getActivePunishment(event.getPlayer().getUniqueId(), PunishmentType.BAN);
        if (punishment != null) {
            event.setResult(ResultedEvent.ComponentResult.denied(velocityEngine.getStaffHandler().getBanComponent(punishment)));
        }
    }
}
