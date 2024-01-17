package fr.akiramc.velocity.protocol.staff;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.staff.StaffBroadcastPacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;

@RequiredArgsConstructor
public class StaffBroadcastListener implements PacketListener {
    private final VelocityEngine velocityEngine;

    @IncomingPacketHandler
    public void onReceive(StaffBroadcastPacket packet) {
        String message = packet.getMessage();
        int power = packet.getWeight();

        Component component = CC.fromLegacy(message);

        if (packet.getCommand() != null) {
            String command = packet.getCommand();

            if (!command.startsWith("/")) {
                command = "/" + command;
            }

            component = component
                    .clickEvent(ClickEvent.runCommand(command))
                    .hoverEvent(HoverEvent.hoverEvent(
                            HoverEvent.Action.SHOW_TEXT, CC.fromLegacy(packet.getHoverMessage())
                    ));
        }

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());

            if (profile.getRanks().hasPermission(power)) {
                allPlayer.sendMessage(component);
            }
        }
    }
}
