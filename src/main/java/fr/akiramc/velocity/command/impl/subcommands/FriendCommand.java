package fr.akiramc.velocity.command.impl.subcommands;

import com.velocitypowered.api.proxy.Player;
import fr.akiramc.shared.API;
import fr.akiramc.shared.profile.Profile;
import fr.akiramc.shared.protocol.impl.FriendListMenuPacket;
import fr.akiramc.velocity.VelocityEngine;
import fr.akiramc.velocity.command.annotations.MainCommand;
import fr.akiramc.velocity.command.annotations.Param;
import fr.akiramc.velocity.command.annotations.SubCommand;
import fr.akiramc.velocity.util.CC;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;

import java.util.UUID;

@RequiredArgsConstructor
@MainCommand(names = {"a", "ami", "amis", "friend", "f", "friends"}, displayName = "Amis", helpCommand = "help", helpElements = {
        "add",
        "list",
        "requests",
        "remove",
        "accept",
        "deny"
})
public class FriendCommand {
    private final VelocityEngine velocityEngine;

    @SubCommand(names = "list", description = "Liste d'amis")
    public void friendList(Player player) {
        API.getProtocolHandler().sendPacket(new FriendListMenuPacket(player.getUniqueId(), false));
    }

    @SubCommand(names = "requests", description = "Requêtes d'amis")
    public void requestsList(Player player) {
        API.getProtocolHandler().sendPacket(new FriendListMenuPacket(player.getUniqueId(), true));
    }

    @SubCommand(names = "add", description = "Ajouter un ami")
    public void addFriend(Player player, @Param(name = "joueur") Player target) {
        Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        Profile targetProfile = API.getProfileHandler().getProfile(target.getUniqueId());
        if (targetProfile == null || playerProfile == null) {
            player.sendMessage(CC.error("Ce joueur n'est pas connecté."));
            return;
        }

        if (!targetProfile.getSettings().isFriendRequests()) {
            player.sendMessage(CC.error("Ce joueur n'accepte pas les requêtes d'amis."));
            return;
        }

        if (targetProfile.getFriends().hasFriendRequest(player.getUniqueId())) {
            player.sendMessage(CC.error("Vous avez déjà envoyé une requête d'ami à ce joueur."));
            return;
        }

        if (playerProfile.getFriends().isFriend(targetProfile.getUniqueId())) {
            player.sendMessage(CC.error("Vous êtes déjà amis avec ce joueur."));
            return;
        }

        int maxFriends = playerProfile.getRanks().getActiveGrant().getRank().getWeight() > 0 ? 30 : 15;
        if (playerProfile.getFriends().getFriends().size() >= maxFriends) {
            player.sendMessage(CC.error("Vous ne pouvez pas avoir plus de " + maxFriends + " amis."));
            return;
        }

        if (!targetProfile.getSettings().isFriendRequests()) {
            player.sendMessage(CC.error("Ce joueur n'accepte pas les requêtes d'amis."));
            return;
        }

        targetProfile.getFriends().addFriendRequest(player.getUniqueId());
        API.getProfileHandler().saveProfile(targetProfile);

        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez envoyé une requête d'ami à ", NamedTextColor.WHITE))
                .append(Component.text(target.getUsername(), NamedTextColor.GREEN))
                .append(Component.text(".", NamedTextColor.WHITE)));

        TextComponent accept = Component.text()
                .append(Component.text(" [").color(NamedTextColor.DARK_GRAY))
                .append(Component.text("✔").color(NamedTextColor.GREEN))
                .append(Component.text("]").color(NamedTextColor.DARK_GRAY))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/friend accept " + playerProfile.getDisplayName()))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.prefix()
                        .append(Component.text("Accepter ", NamedTextColor.GREEN))
                        .append(Component.text("la demande d'amis.", NamedTextColor.WHITE))
                        .build()))
                .build();

        TextComponent deny = Component.text()
                .append(Component.text(" [").color(NamedTextColor.DARK_GRAY))
                .append(Component.text("✖").color(NamedTextColor.RED))
                .append(Component.text("]").color(NamedTextColor.DARK_GRAY))
                .clickEvent(ClickEvent.clickEvent(ClickEvent.Action.RUN_COMMAND, "/friend deny " + playerProfile.getDisplayName()))
                .hoverEvent(HoverEvent.hoverEvent(HoverEvent.Action.SHOW_TEXT, CC.prefix()
                        .append(Component.text("Refuser ", NamedTextColor.RED))
                        .append(Component.text("la demande d'amis.", NamedTextColor.WHITE))
                        .build()))
                .build();

        TextComponent message = CC.prefix()
                .append(Component.text("Vous avez reçu une demande d'ami de ", NamedTextColor.WHITE))
                .append(Component.text(playerProfile.getDisplayName(), NamedTextColor.GREEN))
                .append(Component.text(".", NamedTextColor.WHITE))
                .append(accept)
                .append(deny)
                .build();

        target.sendMessage(message);
    }

    @SubCommand(names = "remove", description = "Supprimer un ami")
    public void removeFriend(Player player, @Param(name = "joueur") String pseudo) {
        Profile profile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (profile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            player.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (!profile.getFriends().isFriend(uuid)) {
            player.sendMessage(CC.error("Vous n'êtes pas amis avec ce joueur."));
            return;
        }

        profile.getFriends().removeFriend(uuid);
        API.getProfileHandler().saveProfile(profile);

        profile.getFriends().removeFriend(uuid);
        API.getProfileHandler().saveProfile(profile);

        API.getProfileHandler().loadProfile(uuid, profile1 -> {
            profile1.getFriends().removeFriend(player.getUniqueId());
            API.getProfileHandler().saveProfile(profile1);
        });

        player.sendMessage(CC.prefix()
                .append(Component.text("Vous avez supprimé ", NamedTextColor.WHITE))
                .append(Component.text(pseudo, NamedTextColor.GREEN))
                .append(Component.text(" de votre liste d'amis.", NamedTextColor.WHITE)));
    }

    @SubCommand(names = "accept", description = "Accepter une demande")
    public void acceptRequest(Player player, @Param(name = "joueur") String pseudo) {
        Profile playerProfile = API.getProfileHandler().getProfile(player.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            player.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (playerProfile.getFriends().isFriend(uuid)) {
            player.sendMessage(CC.error("Vous êtes déjà amis avec ce joueur."));
            return;
        }

        if (!playerProfile.getFriends().hasFriendRequest(uuid)) {
            player.sendMessage(CC.error("Vous n'avez pas reçu de requête d'ami de ce joueur."));
            return;
        }

        int maxFriends = playerProfile.getRanks().getActiveGrant().getRank().getWeight() > 0 ? 30 : 15;
        if (playerProfile.getFriends().getFriends().size() >= maxFriends) {
            player.sendMessage(CC.error("Vous ne pouvez pas avoir plus de " + maxFriends + " amis."));
            return;
        }

        API.getProfileHandler().loadProfile(uuid, profile -> {
            if (profile == null) {
                player.sendMessage(CC.error("Impossible de charger le profil de ce joueur."));
                return;
            }

            playerProfile.getFriends().removeFriendRequest(uuid);
            playerProfile.getFriends().addFriend(uuid);
            API.getProfileHandler().saveProfile(playerProfile);

            profile.getFriends().addFriend(player.getUniqueId());
            API.getProfileHandler().saveProfile(profile);

            player.sendMessage(CC.prefix()
                    .append(Component.text("Vous êtes désormais ami avec ", NamedTextColor.WHITE))
                    .append(Component.text(profile.getDisplayName(), NamedTextColor.GREEN))
                    .append(Component.text(".", NamedTextColor.WHITE)));

            velocityEngine.getServer().getPlayer(profile.getUniqueId()).ifPresent(targetPlayer -> {
                targetPlayer.sendMessage(CC.prefix()
                        .append(Component.text("Vous êtes désormais ami avec ", NamedTextColor.WHITE))
                        .append(Component.text(playerProfile.getDisplayName(), NamedTextColor.GREEN))
                        .append(Component.text(".", NamedTextColor.WHITE)));
            });
        });
    }

    @SubCommand(names = "deny", description = "Refuser une demande")
    public void denyRequest(Player sender, @Param(name = "joueur") String pseudo) {
        Profile playerProfile = API.getProfileHandler().getProfile(sender.getUniqueId());
        if (playerProfile == null) {
            return;
        }

        UUID uuid = velocityEngine.getClientAPI().getProfileHandler().getNameToUUIDCache().get(pseudo.toLowerCase());
        if (uuid == null) {
            sender.sendMessage(CC.error("Ce joueur n'existe pas."));
            return;
        }

        if (!playerProfile.getFriends().hasFriendRequest(uuid)) {
            sender.sendMessage(CC.error("Vous n'avez pas reçu de requête d'ami de ce joueur."));
            return;
        }

        sender.sendMessage(CC.prefix()
                .append(Component.text("Vous avez refusé la demande d'ami de ", NamedTextColor.WHITE))
                .append(Component.text(pseudo, NamedTextColor.RED))
                .append(Component.text(".", NamedTextColor.WHITE)));
        playerProfile.getFriends().removeFriendRequest(uuid);
        API.getProfileHandler().saveProfile(playerProfile);
    }
}
