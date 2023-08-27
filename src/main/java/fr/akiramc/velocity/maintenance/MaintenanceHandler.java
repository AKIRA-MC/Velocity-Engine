package fr.akiramc.velocity.maintenance;

import fr.akiramc.shared.API;
import fr.akiramc.shared.rank.Rank;
import fr.akiramc.velocity.VelocityEngine;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MaintenanceHandler {
    private final VelocityEngine velocityEngine;

    private MaintenantType maintenantType;
    private Rank rank;

    public MaintenanceHandler(VelocityEngine velocityEngine) {
        this.velocityEngine = velocityEngine;

        this.rank = API.getRankHandler().getDefaultGrant().getRank();
    }

    public void updateOnlinePlayers() {

    }
}
