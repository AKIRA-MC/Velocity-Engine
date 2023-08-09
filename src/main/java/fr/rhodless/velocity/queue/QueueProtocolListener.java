package fr.rhodless.velocity.queue;

import fr.rhodless.shared.mongo.MongoCollection;
import fr.rhodless.shared.protocol.IncomingPacketHandler;
import fr.rhodless.shared.protocol.PacketListener;
import fr.rhodless.shared.server.bukkit.queue.ClientQueueHandler;
import fr.rhodless.shared.server.bukkit.queue.ServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.ClientUHCServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.GameServerQueue;
import fr.rhodless.shared.server.bukkit.queue.impl.UHCServerQueue;
import fr.rhodless.shared.server.protocol.queue.AddPlayerGameQueuePacket;
import fr.rhodless.shared.server.protocol.queue.AddPlayerUHCQueuePacket;
import fr.rhodless.shared.server.protocol.queue.QueueCreatePacket;
import fr.rhodless.velocity.VelocityEngine;
import fr.rhodless.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

@RequiredArgsConstructor
public class QueueProtocolListener implements PacketListener {

    private final ClientQueueHandler queueHandler;

    @IncomingPacketHandler
    public void onAddPlayerGameQueue(AddPlayerGameQueuePacket packet) {
        if (queueHandler.getGameQueue(packet.getUniqueId()) != null) {
            GameServerQueue queue = queueHandler.getGameQueue(packet.getUniqueId());
            VelocityEngine.getInstance().getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> {
                        player.sendMessage(CC.error("Vous faites déja parti d'une queue de Mini-Jeu (" + queue.getId() + ")"));
                        player.sendMessage(CC.prefix().append(Component.text("Utilisez ", NamedTextColor.WHITE))
                                .append(Component.text("/", NamedTextColor.GOLD))
                                .append(Component.text("leaveuhcqueue", NamedTextColor.YELLOW))
                                .append(Component.text("pour quitter la queue.", NamedTextColor.WHITE)));
                    });
            return;
        }
        queueHandler.getQueue(packet.getGroup()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onAddPlayerUHCQueue(AddPlayerUHCQueuePacket packet) {
        if (queueHandler.getUHCQueue(packet.getUniqueId()) != null) {
            UHCServerQueue queue = queueHandler.getUHCQueue(packet.getUniqueId());
            VelocityEngine.getInstance().getServer().getPlayer(packet.getUniqueId())
                    .ifPresent(player -> {
                        player.sendMessage(CC.error("Vous faites déja parti d'une queue UHC (" + queue.getId() + ")"));
                        player.sendMessage(CC.prefix().append(Component.text("Utilisez ", NamedTextColor.WHITE))
                                .append(Component.text("/", NamedTextColor.GOLD))
                                .append(Component.text("leavegamequeue", NamedTextColor.YELLOW))
                                .append(Component.text("pour inviter un joueur.", NamedTextColor.WHITE)));
                    });
            return;
        }


        queueHandler.getQueue(packet.getServerId()).addPlayer(packet.getUniqueId());
    }

    @IncomingPacketHandler
    public void onQueueCreate(QueueCreatePacket packet) {
        queueHandler.addQueue(new ClientUHCServerQueue(packet.getServerId()));
    }


}
