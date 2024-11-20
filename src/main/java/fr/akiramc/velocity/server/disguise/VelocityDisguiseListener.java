package fr.akiramc.velocity.server.disguise;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;
import fr.akiramc.shared.profile.ClientProfileHandler;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.IncomingPacketHandler;
import fr.akiramc.shared.protocol.impl.disguise.DefaultPlayerDisguiseListener;
import fr.akiramc.shared.protocol.impl.disguise.PlayerDisguisePacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.ReflectionUtils;
import lombok.SneakyThrows;

public class VelocityDisguiseListener extends DefaultPlayerDisguiseListener {
    private final VelocityEngine velocityEngine;

    public VelocityDisguiseListener(VelocityEngine velocityEngine, ClientProfileHandler profileHandler) {
        super(profileHandler);
        this.velocityEngine = velocityEngine;
    }

    @SneakyThrows
    @IncomingPacketHandler
    public void onReceive(PlayerDisguisePacket packet) {
        super.onReceive(packet);

        Player player = velocityEngine.getServer().getPlayer(packet.getPlayerId()).orElse(null);
        if (player == null) {
            return;
        }

        Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(player.getUniqueId());
        GameProfile gameProfile = player.getGameProfile();
        String name = packet.getProfileDisguise().isDisguised() ? packet.getName() : profile.getName();
        ReflectionUtils.setValue(gameProfile, true, "name", name);
    }
}
