package fr.akiramc.velocity.protocol.staff;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.PacketListener;
import fr.akiramc.shared.protocol.impl.staff.StaffBroadcastPacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class StaffBroadcastListener implements PacketListener {
    private final VelocityEngine velocityEngine;

    @IncomingPacketHandler
    public void onReceive(StaffBroadcastPacket packet) {
        String message = packet.getMessage();
        int power = packet.getWeight();

        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());

            if (profile.getRanks().hasPermission(power)) {
                allPlayer.sendMessage(CC.fromLegacy(message));
            }
        }
    }
}
