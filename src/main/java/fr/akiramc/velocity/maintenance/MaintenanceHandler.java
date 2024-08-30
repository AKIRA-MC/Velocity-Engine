package fr.akiramc.velocity.maintenance;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.util.CC;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class MaintenanceHandler {
    private final VelocityEngine velocityEngine;

    private MaintenanceType maintenanceType = MaintenanceType.RANK;
    private Rank rank;

    private final List<String> whitelist = new ArrayList<>();

    private int maxPlayers = 150;

    public MaintenanceHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.rank = velocityEngine.getClientAPI().getRankHandler().getRank("bypass");
    }

    public void updateOnlinePlayers() {
        for (Player allPlayer : velocityEngine.getServer().getAllPlayers()) {
            Profile profile = velocityEngine.getClientAPI().getProfileHandler().getProfile(allPlayer.getUniqueId());
            if (profile == null) {
                allPlayer.disconnect(CC.prefix().append(Component.text("Votre connexion n'a pas pu être validée.", NamedTextColor.RED)).build());
                continue;
            }

            if (maintenanceType == MaintenanceType.SECURITY && !profile.getRanks().hasPermission(999)) {
                allPlayer.disconnect(CC.prefix().append(Component.text("Le serveur est en maintenance.", NamedTextColor.RED)).build());
                return;
            }

            if (whitelist.contains(allPlayer.getUsername().toLowerCase())) {
                continue;
            }

            if (!profile.getRanks().hasPermission(rank.getWeight())) {
                allPlayer.disconnect(CC.prefix().append(Component.text("Vous n'avez pas la permission de vous connecter au serveur.",
                        NamedTextColor.RED)).build());
            }
        }
    }
}
