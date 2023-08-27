package fr.akiramc.velocity.listeners;

import com.google.common.base.Preconditions;
import com.velocitypowered.api.event.Continuation;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.permission.PermissionsSetupEvent;
import com.velocitypowered.api.permission.PermissionFunction;
import com.velocitypowered.api.permission.PermissionProvider;
import com.velocitypowered.api.permission.PermissionSubject;
import com.velocitypowered.api.permission.Tristate;
import com.velocitypowered.api.proxy.Player;
import fr.akiramc.velocity.VelocityEngine;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class PermissionListener {
    private final VelocityEngine velocityEngine;

    @Subscribe
    public void adminPermissions(PermissionsSetupEvent event, Continuation continuation) {
        if (!(event.getSubject() instanceof Player player)) {
            continuation.resume();
            return;
        }

        velocityEngine.getClientAPI().getProfileHandler().loadProfile(player.getUniqueId(), profile -> {
            if (profile == null) {
                continuation.resume();
                return;
            }

            if (profile.getRanks().getActiveGrant().getRank().isAdministrator()) {
                event.setProvider(new AdminPermissionProvider());
            }

            continuation.resume();
        });
    }

    private static class AdminPermissionProvider implements PermissionProvider, PermissionFunction {
        @Override
        public Tristate getPermissionValue(String s) {
            return Tristate.TRUE;
        }

        @Override
        public PermissionFunction createFunction(PermissionSubject permissionSubject) {
            Preconditions.checkArgument(permissionSubject instanceof Player, "permissionSubject");
            return this;
        }
    }
}
